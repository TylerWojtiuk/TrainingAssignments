package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.ValidationException;

public abstract class Account {

	// Identity fields never change after the account exists, so they are final with no setters
	private final long accountNumber;
	private final int customerId;
	private final AccountType type;
	private final LocalDate creationDate;

	// The balance is the only field that changes, and only through deposit and withdraw
	private BigDecimal balance;

	// New account: zero balance, today's date
	protected Account(long accountNumber, int customerId, AccountType type) {
		this(accountNumber, customerId, type, BigDecimal.ZERO, LocalDate.now());
	}

	// Full record, for example loaded from the database
	protected Account(long accountNumber, int customerId, AccountType type,
			BigDecimal balance, LocalDate creationDate) {
		this.accountNumber = accountNumber;
		this.customerId = customerId;
		this.type = type;
		this.balance = balance;
		this.creationDate = creationDate;
	}

	// The withdrawal rule lives once, here. A subclass can override it if a type ever needs its own rule.
	public boolean canWithdraw(BigDecimal amount) {
		return balance.compareTo(amount) >= 0;
	}

	public void deposit(BigDecimal amount) {
		requirePositive(amount);
		balance = balance.add(amount);
	}

	public void withdraw(BigDecimal amount) throws InsufficientBalanceException {
		requirePositive(amount);
		if (!canWithdraw(amount)) {
			throw new InsufficientBalanceException("Insufficient balance. Available: " + balance);
		}
		balance = balance.subtract(amount);
	}

	public static void requirePositive(BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new ValidationException("Amount must be greater than zero.");
		}
	}

	public long getAccountNumber() {
		return accountNumber;
	}

	public int getCustomerId() {
		return customerId;
	}

	public AccountType getType() {
		return type;
	}

	// Text version of the type, kept so existing callers and tests that expect a String still work
	public String getAccountType() {
		return type.name();
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public LocalDate getCreationDate() {
		return creationDate;
	}

	@Override
	public String toString() {
		return "Account [accountNumber=" + accountNumber + ", customerId=" + customerId + ", accountType="
				+ type + ", balance=" + balance + ", creationDate=" + creationDate + "]";
	}
}