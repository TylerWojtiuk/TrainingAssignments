package com.banking;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.function.UnaryOperator;
import com.banking.utility.CustomerValidator;

import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.ValidationException;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.model.TransactionSummary;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

public class Main {

	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");
	private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

	// One thing the user can choose from the menu
	@FunctionalInterface
	private interface MenuAction {
		void run() throws InvalidAccountException, InsufficientBalanceException;
	}

	private static final class MenuItem {
		private final int number;
		private final String label;
		private final MenuAction action;

		MenuItem(int number, String label, MenuAction action) {
			this.number = number;
			this.label = label;
			this.action = action;
		}
	}

	// Main depends on the interface. It is created in main() so a database problem at startup can be reported.
	private static BankOperations bank;
	private static boolean running = true;

	// The menu is data: the printed list and the dispatch both come from this one list
	private static final List<MenuItem> MENU = buildMenu();

	public static void main(String[] args) {
		try {
			bank = new BankingOperations();
		} catch (DatabaseException e) {
			System.out.println("Could not connect to the database: " + e.getMessage());
			return;
		} catch (ExceptionInInitializerError e) {
			// DBConnection could not load db.properties
			Throwable cause = e.getCause() != null ? e.getCause() : e;
			System.out.println("Could not load the database settings: " + cause.getMessage());
			return;
		}

		while (running) {
			printMenu();
			int choice = InputUtility.readInt("Enter your choice: ");
			runChoice(choice);
		}
	}

	private static List<MenuItem> buildMenu() {
		List<MenuItem> items = new ArrayList<>();
		items.add(new MenuItem(1, "Create Customer", Main::createCustomer));
		items.add(new MenuItem(2, "Create Bank Account", Main::createAccount));
		items.add(new MenuItem(3, "View Customer Details", Main::viewCustomer));
		items.add(new MenuItem(4, "Deposit Money", Main::deposit));
		items.add(new MenuItem(5, "Withdraw Money", Main::withdraw));
		items.add(new MenuItem(6, "Check Account Balance", Main::checkBalance));
		items.add(new MenuItem(7, "Transfer Money", Main::transfer));
		items.add(new MenuItem(8, "View Transaction History", Main::viewTransactionHistory));
		items.add(new MenuItem(9, "Exit", Main::exit));
		items.add(new MenuItem(10, "View Transaction Summary", Main::viewTransactionSummary));
		return items;
	}

	private static void printMenu() {
		System.out.println();
		System.out.println("====================================");
		System.out.println("       BANKING MANAGEMENT SYSTEM");
		System.out.println("====================================");
		System.out.println();
		for (MenuItem item : MENU) {
			System.out.println(item.number + ". " + item.label);
		}
		System.out.println();
	}

	// Runs the chosen action. One handler here means no error can end the program.
	private static void runChoice(int choice) {
		MenuItem selected = null;
		for (MenuItem item : MENU) {
			if (item.number == choice) {
				selected = item;
			}
		}
		if (selected == null) {
			System.out.println("Invalid choice. Please enter a number from 1 to " + MENU.size() + ".");
			return;
		}

		try {
			selected.action.run();
		} catch (InvalidAccountException | InsufficientBalanceException e) {
			System.out.println("Error: " + e.getMessage());
		} catch (ValidationException e) {
			System.out.println("Invalid input: " + e.getMessage());
		} catch (DatabaseException e) {
			System.out.println("Database problem: " + e.getMessage());
		} catch (RuntimeException e) {
			// A bug. Keep the program running, but record the full details for the developer.
			LOGGER.log(Level.SEVERE, "Unexpected error", e);
			System.out.println("Unexpected error: " + e.getMessage());
		}
	}

	// ---------- Menu actions ----------

	private static void createCustomer() {
		String name = askUntilValid("Enter customer name: ", CustomerValidator::requireValidName);
		String email = askUntilValid("Enter email: ", CustomerValidator::requireValidEmail);
		String phone = askUntilValid("Enter phone number: ", CustomerValidator::requireValidPhone);

		Customer customer = bank.createCustomer(name, email, phone);
		System.out.println("Customer created successfully. Customer ID: " + customer.getCustomerId());
	}

	private static void createAccount() throws InvalidAccountException {
		int customerId = readCustomerId();

		System.out.println("1. Savings");
		System.out.println("2. Current");
		int typeChoice = InputUtility.readInt("Select account type: ");

		AccountType accountType;
		if (typeChoice == 1) {
			accountType = AccountType.SAVINGS;
		} else if (typeChoice == 2) {
			accountType = AccountType.CURRENT;
		} else {
			System.out.println("Invalid account type. Please choose 1 or 2.");
			return;
		}

		Account account = bank.createAccount(customerId, accountType.name());
		System.out.println("Account created successfully. Account number: " + account.getAccountNumber());
	}

	private static void viewCustomer() throws InvalidAccountException {
		Customer customer = bank.getCustomer(readCustomerId());

		System.out.println();
		System.out.println("Customer ID : " + customer.getCustomerId());
		System.out.println("Name        : " + customer.getName());
		System.out.println("Email       : " + customer.getEmail());
		System.out.println("Phone       : " + customer.getPhone());
	}

	private static void deposit() throws InvalidAccountException {
		long accountNumber = readAccountNumber("account number");
		BigDecimal amount = readAmount("deposit");

		bank.deposit(accountNumber, amount);
		System.out.println("Deposit successful. New balance: " + bank.getBalance(accountNumber));
	}

	private static void withdraw() throws InvalidAccountException, InsufficientBalanceException {
		long accountNumber = readAccountNumber("account number");
		BigDecimal amount = readAmount("withdrawal");

		bank.withdraw(accountNumber, amount);
		System.out.println("Withdrawal successful. New balance: " + bank.getBalance(accountNumber));
	}

	private static void checkBalance() throws InvalidAccountException {
		long accountNumber = readAccountNumber("account number");
		System.out.println("Current balance: " + bank.getBalance(accountNumber));
	}

	private static void transfer() throws InvalidAccountException, InsufficientBalanceException {
		long fromAccount = readAccountNumber("sender account number");
		long toAccount = readAccountNumber("receiver account number");
		BigDecimal amount = readAmount("transfer");

		bank.transfer(fromAccount, toAccount, amount);
		System.out.println("Transfer successful. Sender balance: " + bank.getBalance(fromAccount));
	}

	private static void viewTransactionHistory() throws InvalidAccountException {
		List<Transaction> history = bank.getTransactionHistory(readAccountNumber("account number"));

		if (history.isEmpty()) {
			System.out.println("No transactions found for this account.");
			return;
		}

		System.out.println();
		System.out.printf("%-22s %-16s %-12s %s%n", "Date", "Type", "Amount", "Reference");
		for (Transaction t : history) {
			String reference = t.getTransactionReference() == null ? "N/A" : t.getTransactionReference();
			System.out.printf("%-22s %-16s %-12s %s%n",
					t.getTransactionDate().format(DATE_FORMAT),
					t.getTransactionType(),
					t.getAmount(),
					reference);
		}
	}

	private static void viewTransactionSummary() throws InvalidAccountException {
		long accountNumber = readAccountNumber("account number");
		TransactionSummary summary = bank.getTransactionSummary(accountNumber);

		System.out.println();
		System.out.println("Transaction summary for account " + accountNumber);
		System.out.println("Transactions        : " + summary.getTransactionCount());
		System.out.println("Total deposits      : " + summary.getTotalDeposits());
		System.out.println("Total withdrawals   : " + summary.getTotalWithdrawals());
		System.out.println("Transfers received  : " + summary.getTotalTransfersIn());
		System.out.println("Transfers sent      : " + summary.getTotalTransfersOut());
		System.out.println("Net change          : " + summary.getNetChange());
	}

	private static void exit() {
		System.out.println("Thank you for using the Banking Management System.");
		running = false;
	}

	// ---------- Input helpers: each prompt is written once ----------

	private static int readCustomerId() {
		return InputUtility.readInt("Enter customer ID: ");
	}
	
	private static String askUntilValid(String prompt, UnaryOperator<String> validator) {
		while (true) {
			String input = InputUtility.readString(prompt);
			try {
				return validator.apply(input);
			} catch (ValidationException e) {
				System.out.println("Invalid input: " + e.getMessage());
			}
		}
	}

	private static long readAccountNumber(String label) {
		return InputUtility.readLong("Enter " + label + ": ");
	}

	private static BigDecimal readAmount(String kind) {
		return InputUtility.readAmount("Enter " + kind + " amount: ");
	}
}