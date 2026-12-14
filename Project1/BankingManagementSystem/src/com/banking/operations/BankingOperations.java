package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.ValidationException;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.utility.AccountNumberGenerator;
import com.banking.utility.CustomerValidator;

public class BankingOperations implements BankOperations {

	private static final Logger LOGGER = Logger.getLogger(BankingOperations.class.getName());

	// MySQL's error code for "duplicate entry" on a primary key or unique column
	private static final int MYSQL_DUPLICATE_ENTRY = 1062;
	private static final int MAX_ACCOUNT_NUMBER_ATTEMPTS = 5;

	private static final String ACCOUNT_COLUMNS =
			"account_number, customer_id, account_type, balance, created_date";

	private static final String HISTORY_SQL =
			"SELECT t.transaction_id, t.account_number, t.transaction_type, t.amount, "
			+ "t.transaction_reference, t.transaction_date "
			+ "FROM transactions t JOIN accounts a ON t.account_number = a.account_number "
			+ "WHERE a.account_number = ? ORDER BY t.transaction_date, t.transaction_id";

	// On startup, continue account numbers from the highest one already stored
	public BankingOperations() {
		syncAccountNumbers();
	}

	// ---------- Customer management ----------

	@Override
	public Customer createCustomer(String name, String email, String phone) {
		String cleanName = CustomerValidator.requireValidName(name);
		String cleanEmail = CustomerValidator.requireValidEmail(email);
		String cleanPhone = CustomerValidator.requireValidPhone(phone);

		String sql = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, cleanName);
			ps.setString(2, cleanEmail);
			ps.setString(3, cleanPhone);
			ps.executeUpdate();

			try (ResultSet keys = ps.getGeneratedKeys()) {
				keys.next();
				return new Customer(keys.getInt(1), cleanName, cleanEmail, cleanPhone);
			}
		} catch (SQLException e) {
			// Only a duplicate entry means the email is taken. Any other failure is a real database problem.
			if (e.getErrorCode() == MYSQL_DUPLICATE_ENTRY) {
				throw new ValidationException("A customer with this email already exists.");
			}
			throw databaseError(e);
		}
	}

	@Override
	public Customer getCustomer(int customerId) throws InvalidAccountException {
		String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, customerId);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					throw new CustomerNotFoundException(customerId);
				}
				return new Customer(rs.getInt("customer_id"), rs.getString("customer_name"),
						rs.getString("email"), rs.getString("phone"));
			}
		} catch (SQLException e) {
			throw databaseError(e);
		}
	}

	// ---------- Account management ----------

	@Override
	public Account createAccount(int customerId, String accountType) throws InvalidAccountException {
		AccountType type = AccountType.fromString(accountType); // rejects anything but SAVINGS or CURRENT
		getCustomer(customerId); // throws if the customer does not exist

		LocalDate today = LocalDate.now();
		long accountNumber = insertAccount(customerId, type, today);
		return buildAccount(type, accountNumber, customerId, BigDecimal.ZERO, today);
	}

	@Override
	public Account getAccount(long accountNumber) throws InvalidAccountException {
		try (Connection conn = DBConnection.getConnection()) {
			return loadAccount(conn, accountNumber, false);
		} catch (SQLException e) {
			throw databaseError(e);
		}
	}

	// ---------- Money operations ----------
	// Each one runs in a single database transaction. The account row is locked
	// (SELECT ... FOR UPDATE) so two programs cannot change the same balance at once.
	// If anything fails before commit(), Tx rolls everything back automatically.

	@Override
	public void deposit(long accountNumber, BigDecimal amount) throws InvalidAccountException {
		Account.requirePositive(amount);

		try (Tx tx = new Tx()) {
			Connection conn = tx.connection();
			Account account = loadAccount(conn, accountNumber, true);
			account.deposit(amount);
			saveBalance(conn, account);
			recordTransaction(conn, accountNumber, TransactionType.DEPOSIT, amount, null);
			tx.commit();
		} catch (SQLException e) {
			throw databaseError(e);
		}
	}

	@Override
	public void withdraw(long accountNumber, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException {
		Account.requirePositive(amount);

		try (Tx tx = new Tx()) {
			Connection conn = tx.connection();
			Account account = loadAccount(conn, accountNumber, true);
			account.withdraw(amount); // throws if the balance is too low
			saveBalance(conn, account);
			recordTransaction(conn, accountNumber, TransactionType.WITHDRAWAL, amount, null);
			tx.commit();
		} catch (SQLException e) {
			throw databaseError(e);
		}
	}

	@Override
	public BigDecimal getBalance(long accountNumber) throws InvalidAccountException {
		return getAccount(accountNumber).getBalance();
	}

	@Override
	public void transfer(long fromAccount, long toAccount, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException {
		Account.requirePositive(amount);
		if (fromAccount == toAccount) {
			throw new ValidationException("Sender and receiver accounts must be different.");
		}

		try (Tx tx = new Tx()) {
			Connection conn = tx.connection();

			// Lock the lower account number first, so two opposite transfers cannot deadlock
			long low = Math.min(fromAccount, toAccount);
			long high = Math.max(fromAccount, toAccount);
			Account lowAccount = loadAccount(conn, low, true);
			Account highAccount = loadAccount(conn, high, true);
			Account sender = (fromAccount == low) ? lowAccount : highAccount;
			Account receiver = (fromAccount == low) ? highAccount : lowAccount;

			sender.withdraw(amount); // throws if the balance is too low
			receiver.deposit(amount);
			saveBalance(conn, sender);
			saveBalance(conn, receiver);

			String reference = newTransferReference();
			recordTransaction(conn, fromAccount, TransactionType.TRANSFER_DEBIT, amount, reference);
			recordTransaction(conn, toAccount, TransactionType.TRANSFER_CREDIT, amount, reference);

			tx.commit(); // both balances and both records are saved together
		} catch (SQLException e) {
			throw databaseError(e);
		}
	}

	// ---------- Transaction history ----------

	@Override
	public List<Transaction> getTransactionHistory(long accountNumber) throws InvalidAccountException {
		// One connection for both the account check and the history query
		try (Connection conn = DBConnection.getConnection()) {
			loadAccount(conn, accountNumber, false); // throws if the account does not exist
			return queryHistory(conn, accountNumber);
		} catch (SQLException e) {
			throw databaseError(e);
		}
	}

	@Override
	public List<Transaction> getTransactionHistory(long accountNumber, String transactionType)
			throws InvalidAccountException {
		TransactionType wanted = TransactionType.fromString(transactionType);
		return getTransactionHistory(accountNumber).stream()
				.filter(t -> t.getType() == wanted)
				.collect(Collectors.toList());
	}

	// ---------- Database helpers ----------

	// Inserts a new account, retrying with a fresh number if another running copy of the
	// program already used the one we picked (the primary key rejects duplicates).
	private long insertAccount(int customerId, AccountType type, LocalDate created) {
		String sql = "INSERT INTO accounts (" + ACCOUNT_COLUMNS + ") VALUES (?, ?, ?, 0, ?)";
		int attempt = 0;
		while (true) {
			attempt++;
			long accountNumber = AccountNumberGenerator.next();
			try (Connection conn = DBConnection.getConnection();
					PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setLong(1, accountNumber);
				ps.setInt(2, customerId);
				ps.setString(3, type.name());
				ps.setDate(4, java.sql.Date.valueOf(created));
				ps.executeUpdate();
				return accountNumber;
			} catch (SQLException e) {
				if (e.getErrorCode() != MYSQL_DUPLICATE_ENTRY || attempt >= MAX_ACCOUNT_NUMBER_ATTEMPTS) {
					throw databaseError(e);
				}
				syncAccountNumbers(); // someone else took that number, so catch up with the database
			}
		}
	}

	// Moves the generator past the highest account number stored in the database
	private void syncAccountNumbers() {
		try (Connection conn = DBConnection.getConnection();
				Statement statement = conn.createStatement();
				ResultSet rs = statement.executeQuery("SELECT MAX(account_number) FROM accounts")) {
			if (rs.next()) {
				AccountNumberGenerator.setLastUsed(rs.getLong(1)); // NULL (no accounts yet) reads as 0
			}
		} catch (SQLException e) {
			throw databaseError(e);
		}
	}

	// Reads one account on the given connection. With lockRow = true the row stays
	// locked until the transaction commits or rolls back.
	private Account loadAccount(Connection conn, long accountNumber, boolean lockRow)
			throws SQLException, InvalidAccountException {
		String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM accounts WHERE account_number = ?"
				+ (lockRow ? " FOR UPDATE" : "");
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, accountNumber);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					throw new InvalidAccountException("Account not found: " + accountNumber);
				}
				return mapAccount(rs);
			}
		}
	}

	private Account mapAccount(ResultSet rs) throws SQLException {
		return buildAccount(
				AccountType.fromString(rs.getString("account_type")),
				rs.getLong("account_number"),
				rs.getInt("customer_id"),
				rs.getBigDecimal("balance"),
				rs.getDate("created_date").toLocalDate());
	}

	// The one place that decides which Account class goes with which type
	private static Account buildAccount(AccountType type, long accountNumber, int customerId,
			BigDecimal balance, LocalDate created) {
		switch (type) {
		case SAVINGS:
			return new SavingsAccount(accountNumber, customerId, balance, created);
		case CURRENT:
			return new CurrentAccount(accountNumber, customerId, balance, created);
		default:
			throw new IllegalArgumentException("Unsupported account type: " + type);
		}
	}

	private void saveBalance(Connection conn, Account account) throws SQLException {
		String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setBigDecimal(1, account.getBalance());
			ps.setLong(2, account.getAccountNumber());
			ps.executeUpdate();
		}
	}

	private void recordTransaction(Connection conn, long accountNumber, TransactionType type,
			BigDecimal amount, String reference) throws SQLException {
		String sql = "INSERT INTO transactions (account_number, transaction_type, amount, transaction_reference) "
				+ "VALUES (?, ?, ?, ?)";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, accountNumber);
			ps.setString(2, type.name());
			ps.setBigDecimal(3, amount);
			ps.setString(4, reference);
			ps.executeUpdate();
		}
	}

	private List<Transaction> queryHistory(Connection conn, long accountNumber) throws SQLException {
		List<Transaction> history = new ArrayList<>();
		try (PreparedStatement ps = conn.prepareStatement(HISTORY_SQL)) {
			ps.setLong(1, accountNumber);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					history.add(mapTransaction(rs));
				}
			}
		}
		return history;
	}

	private Transaction mapTransaction(ResultSet rs) throws SQLException {
		return new Transaction(
				rs.getInt("transaction_id"),
				rs.getLong("account_number"),
				TransactionType.fromString(rs.getString("transaction_type")),
				rs.getBigDecimal("amount"),
				rs.getString("transaction_reference"),
				rs.getTimestamp("transaction_date").toLocalDateTime());
	}

	private String newTransferReference() {
		return "TRF" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
	}

	private static DatabaseException databaseError(SQLException e) {
		return new DatabaseException("Database error: " + e.getMessage(), e);
	}

	// A database transaction that cleans up after itself. Used in try-with-resources:
	// if commit() was never reached (any error happened), close() rolls everything back.
	private static final class Tx implements AutoCloseable {

		private final Connection conn;
		private boolean committed;

		Tx() throws SQLException {
			conn = DBConnection.getConnection();
			try {
				conn.setAutoCommit(false);
			} catch (SQLException e) {
				conn.close();
				throw e;
			}
		}

		Connection connection() {
			return conn;
		}

		void commit() throws SQLException {
			conn.commit();
			committed = true;
		}

		@Override
		public void close() throws SQLException {
			try {
				if (!committed) {
					try {
						conn.rollback();
					} catch (SQLException e) {
						// A failed rollback means the database may be inconsistent, so it must be reported
						LOGGER.log(Level.SEVERE, "Rollback failed: " + e.getMessage(), e);
					}
				}
			} finally {
				conn.close();
			}
		}
	}
}