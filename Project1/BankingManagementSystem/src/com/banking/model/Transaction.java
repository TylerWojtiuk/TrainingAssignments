package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

// A transaction record never changes once it exists, so every field is final and there are no setters.
public class Transaction {

	private final int transactionId;
	private final long accountNumber;
	private final TransactionType type;
	private final BigDecimal amount;
	private final String transactionReference;
	private final LocalDateTime transactionDate;

	// New transaction: the ID is not known yet (the database assigns it) and the date is now
	public Transaction(long accountNumber, TransactionType type, BigDecimal amount, String transactionReference) {
		this(0, accountNumber, type, amount, transactionReference, LocalDateTime.now());
	}

	// Full record, for example loaded from the database
	public Transaction(int transactionId, long accountNumber, TransactionType type, BigDecimal amount,
			String transactionReference, LocalDateTime transactionDate) {
		this.transactionId = transactionId;
		this.accountNumber = accountNumber;
		this.type = Objects.requireNonNull(type, "Transaction type is required.");
		this.amount = amount;
		this.transactionReference = transactionReference;
		this.transactionDate = transactionDate;
	}

	public int getTransactionId() {
		return transactionId;
	}

	public long getAccountNumber() {
		return accountNumber;
	}

	public TransactionType getType() {
		return type;
	}

	// Text version of the type, kept so existing callers and tests that expect a String still work
	public String getTransactionType() {
		return type.name();
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public String getTransactionReference() {
		return transactionReference;
	}

	public LocalDateTime getTransactionDate() {
		return transactionDate;
	}

	@Override
	public String toString() {
		return "Transaction [transactionId=" + transactionId + ", accountNumber=" + accountNumber
				+ ", transactionType=" + type + ", amount=" + amount
				+ ", transactionReference=" + transactionReference + ", transactionDate=" + transactionDate + "]";
	}
}