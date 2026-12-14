package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;

class BankingOperationsTest {

	private BankingOperations bank;
	private Customer customer;
	private String email;

	@BeforeEach
	void setUp() {
		bank = new BankingOperations();
		// A new email every time, because MySQL remembers customers between runs
		email = "tyler-" + UUID.randomUUID() + "@example.com";
		customer = bank.createCustomer("Tyler", email, "5551234567");
	}

	// Helpers

	private long newAccount(String type) throws InvalidAccountException {
		return bank.createAccount(customer.getCustomerId(), type).getAccountNumber();
	}

	private long newFundedAccount(String type, String amount) throws InvalidAccountException {
		long accountNumber = newAccount(type);
		bank.deposit(accountNumber, new BigDecimal(amount));
		return accountNumber;
	}

	// BigDecimal values such as 50.0 and 50.00 are not equal under equals, so compare with compareTo
	private void assertBalance(String expected, long accountNumber) throws InvalidAccountException {
		assertEquals(0, new BigDecimal(expected).compareTo(bank.getBalance(accountNumber)),
				"Unexpected balance: " + bank.getBalance(accountNumber));
	}

	// Customer tests

	@Test
	void createCustomer_assignsId() {
		assertTrue(customer.getCustomerId() > 0);
		assertEquals("Tyler", customer.getName());
	}

	@Test
	void createCustomer_rejectsDuplicateEmail() {
		assertThrows(IllegalArgumentException.class,
				() -> bank.createCustomer("Other", email, "5551234567"));
	}

	@Test
	void createCustomer_duplicateEmailIgnoresCase() {
		assertThrows(IllegalArgumentException.class,
				() -> bank.createCustomer("Other", email.toUpperCase(), "5551234567"));
	}

	@Test
	void createCustomer_rejectsEmptyName() {
		assertThrows(IllegalArgumentException.class,
				() -> bank.createCustomer("  ", "new@example.com", "5551234567"));
	}

	@Test
	void getCustomer_unknownIdThrows() {
		assertThrows(InvalidAccountException.class, () -> bank.getCustomer(Integer.MAX_VALUE));
	}

	// Account tests

	@Test
	void createAccount_startsWithZeroBalance() throws Exception {
		Account account = bank.createAccount(customer.getCustomerId(), "SAVINGS");
		assertNotNull(account);
		assertBalance("0", account.getAccountNumber());
	}

	@Test
	void createAccount_unknownCustomerThrows() {
		assertThrows(InvalidAccountException.class,
				() -> bank.createAccount(Integer.MAX_VALUE, "SAVINGS"));
	}

	@Test
	void createAccount_invalidTypeThrows() {
		assertThrows(IllegalArgumentException.class,
				() -> bank.createAccount(customer.getCustomerId(), "PREMIUM"));
	}

	@Test
	void createAccount_numbersAreUnique() throws Exception {
		assertTrue(newAccount("SAVINGS") != newAccount("CURRENT"));
	}

	@Test
	void createAccount_setsAccountType() throws Exception {
		assertEquals("SAVINGS", bank.getAccount(newAccount("SAVINGS")).getAccountType());
		assertEquals("CURRENT", bank.getAccount(newAccount("CURRENT")).getAccountType());
	}

	// Deposit tests

	@Test
	void deposit_increasesBalance() throws Exception {
		long account = newFundedAccount("SAVINGS", "100.00");
		bank.deposit(account, new BigDecimal("25.50"));
		assertBalance("125.50", account);
	}

	@Test
	void deposit_rejectsZeroAndNegative() throws Exception {
		long account = newAccount("SAVINGS");
		assertThrows(IllegalArgumentException.class, () -> bank.deposit(account, BigDecimal.ZERO));
		assertThrows(IllegalArgumentException.class, () -> bank.deposit(account, new BigDecimal("-5")));
		assertBalance("0", account);
	}

	@Test
	void deposit_unknownAccountThrows() {
		assertThrows(InvalidAccountException.class,
				() -> bank.deposit(123L, new BigDecimal("10")));
	}

	@Test
	void deposit_recordsTransaction() throws Exception {
		long account = newFundedAccount("SAVINGS", "40.00");
		List<Transaction> history = bank.getTransactionHistory(account);
		assertEquals(1, history.size());
		assertEquals("DEPOSIT", history.get(0).getTransactionType());
	}

	// Withdrawal tests

	@Test
	void withdraw_decreasesBalance() throws Exception {
		long account = newFundedAccount("CURRENT", "100.00");
		bank.withdraw(account, new BigDecimal("30.00"));
		assertBalance("70.00", account);
	}

	@Test
	void withdraw_exactBalanceIsAllowed() throws Exception {
		long account = newFundedAccount("SAVINGS", "50.00");
		bank.withdraw(account, new BigDecimal("50.00"));
		assertBalance("0", account);
	}

	@Test
	void withdraw_moreThanBalanceThrowsAndKeepsBalance() throws Exception {
		long account = newFundedAccount("SAVINGS", "50.00");
		assertThrows(InsufficientBalanceException.class,
				() -> bank.withdraw(account, new BigDecimal("50.01")));
		assertBalance("50.00", account);
	}

	@Test
	void withdraw_rejectsZeroAmount() throws Exception {
		long account = newFundedAccount("SAVINGS", "50.00");
		assertThrows(IllegalArgumentException.class, () -> bank.withdraw(account, BigDecimal.ZERO));
	}

	@Test
	void withdraw_failedAttemptIsNotRecorded() throws Exception {
		long account = newFundedAccount("SAVINGS", "50.00");
		assertThrows(InsufficientBalanceException.class,
				() -> bank.withdraw(account, new BigDecimal("500")));
		assertEquals(1, bank.getTransactionHistory(account).size());
	}

	@Test
	void withdraw_concurrentWithdrawalsNeverOverdraw() throws Exception {
		long account = newFundedAccount("SAVINGS", "100.00");
		int threads = 100;

		ExecutorService pool = Executors.newFixedThreadPool(threads);
		try {
			CountDownLatch ready = new CountDownLatch(threads);
			CountDownLatch start = new CountDownLatch(1);
			List<Future<Boolean>> futures = new ArrayList<>();

			for (int i = 0; i < threads; i++) {
				futures.add(pool.submit(() -> {
					ready.countDown();
					start.await(); // every thread waits here so they all fire together
					try {
						bank.withdraw(account, new BigDecimal("10.00"));
						return true;
					} catch (InsufficientBalanceException e) {
						return false;
					}
				}));
			}

			ready.await();
			start.countDown();

			int successes = 0;
			for (Future<Boolean> future : futures) {
				if (future.get(30, TimeUnit.SECONDS)) {
					successes++;
				}
			}

			// 100.00 balance and 10.00 per withdrawal: exactly 10 can succeed
			assertEquals(10, successes);
		} finally {
			pool.shutdownNow();
		}

		assertBalance("0", account);
		// 1 deposit plus 10 successful withdrawals
		assertEquals(11, bank.getTransactionHistory(account).size());
	}

	// Transfer tests

	@Test
	void transfer_movesMoneyBetweenAccounts() throws Exception {
		long from = newFundedAccount("SAVINGS", "200.00");
		long to = newAccount("CURRENT");
		bank.transfer(from, to, new BigDecimal("75.00"));
		assertBalance("125.00", from);
		assertBalance("75.00", to);
	}

	@Test
	void transfer_recordsBothSidesWithSameReference() throws Exception {
		long from = newFundedAccount("SAVINGS", "200.00");
		long to = newAccount("CURRENT");
		bank.transfer(from, to, new BigDecimal("75.00"));

		Transaction debit = bank.getTransactionHistory(from, "TRANSFER_DEBIT").get(0);
		Transaction credit = bank.getTransactionHistory(to, "TRANSFER_CREDIT").get(0);
		assertNotNull(debit.getTransactionReference());
		assertEquals(debit.getTransactionReference(), credit.getTransactionReference());
	}

	@Test
	void transfer_sameAccountThrows() throws Exception {
		long account = newFundedAccount("SAVINGS", "100.00");
		assertThrows(IllegalArgumentException.class,
				() -> bank.transfer(account, account, new BigDecimal("10")));
	}

	@Test
	void transfer_insufficientBalanceChangesNothing() throws Exception {
		long from = newFundedAccount("SAVINGS", "20.00");
		long to = newAccount("CURRENT");
		assertThrows(InsufficientBalanceException.class,
				() -> bank.transfer(from, to, new BigDecimal("50.00")));
		assertBalance("20.00", from);
		assertBalance("0", to);
		assertTrue(bank.getTransactionHistory(to).isEmpty());
	}

	@Test
	void transfer_unknownReceiverChangesNothing() throws Exception {
		long from = newFundedAccount("SAVINGS", "100.00");
		assertThrows(InvalidAccountException.class,
				() -> bank.transfer(from, 123L, new BigDecimal("10")));
		assertBalance("100.00", from);
	}

	// History tests

	@Test
	void history_unknownAccountThrows() {
		assertThrows(InvalidAccountException.class, () -> bank.getTransactionHistory(123L));
	}

	@Test
	void history_filtersByType() throws Exception {
		long account = newFundedAccount("SAVINGS", "100.00");
		bank.withdraw(account, new BigDecimal("10.00"));
		assertEquals(1, bank.getTransactionHistory(account, "WITHDRAWAL").size());
		assertEquals(1, bank.getTransactionHistory(account, "DEPOSIT").size());
		assertEquals(2, bank.getTransactionHistory(account).size());
	}
	
	
	@Test
	void createCustomer_rejectsInvalidNames() {
		String[] badNames = { "$*", "Tyler123", "Ty@ler", "!!!", "T", "-Tyler" };
		for (String bad : badNames) {
			assertThrows(IllegalArgumentException.class,
					() -> bank.createCustomer(bad, "tyler-" + UUID.randomUUID() + "@example.com", "5551234567"),
					"Name should be rejected: " + bad);
		}
	}

	@Test
	void createCustomer_acceptsRealLookingNames() {
		String[] goodNames = { "Tyler Wojtiuk", "Mary-Jane O'Neil Jr.", "José Pérez" };
		for (String good : goodNames) {
			Customer saved = bank.createCustomer(good, "tyler-" + UUID.randomUUID() + "@example.com", "5551234567");
			assertTrue(saved.getCustomerId() > 0);
		}
	}

	@Test
	void createCustomer_rejectsInvalidEmails() {
		String[] badEmails = { "fake", "fake@", "@example.com", "fake@fake", "a b@example.com",
				"fake@@example.com", "fake..name@example.com" };
		for (String bad : badEmails) {
			assertThrows(IllegalArgumentException.class,
					() -> bank.createCustomer("Tyler", bad, "5551234567"),
					"Email should be rejected: " + bad);
		}
	}
	
	@Test
	void createCustomer_rejectsInvalidPhones() {
		String[] badPhones = { "abc", "12345", "555-ABC-1234", "++5551234567", "5551234567890123", "(((())))", "+" };
		for (String bad : badPhones) {
			assertThrows(IllegalArgumentException.class,
					() -> bank.createCustomer("Tyler", "tyler-" + UUID.randomUUID() + "@example.com", bad),
					"Phone should be rejected: " + bad);
		}
	}

	@Test
	void createCustomer_acceptsCommonPhoneFormats() {
		String[] goodPhones = { "5551234567", "262-893-8981", "(262) 893-8981", "+1 262 893 8981" };
		for (String good : goodPhones) {
			Customer saved = bank.createCustomer("Tyler", "tyler-" + UUID.randomUUID() + "@example.com", good);
			assertTrue(saved.getCustomerId() > 0);
		}
	}
}

