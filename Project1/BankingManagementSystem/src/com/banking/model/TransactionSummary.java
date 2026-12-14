package com.banking.model;

import java.math.BigDecimal;
import java.util.List;

public final class TransactionSummary {

	private final int transactionCount;
	private final BigDecimal totalDeposits;
	private final BigDecimal totalWithdrawals;
	private final BigDecimal totalTransfersIn;
	private final BigDecimal totalTransfersOut;

	private TransactionSummary(int transactionCount, BigDecimal totalDeposits, BigDecimal totalWithdrawals,
			BigDecimal totalTransfersIn, BigDecimal totalTransfersOut) {
		this.transactionCount = transactionCount;
		this.totalDeposits = totalDeposits;
		this.totalWithdrawals = totalWithdrawals;
		this.totalTransfersIn = totalTransfersIn;
		this.totalTransfersOut = totalTransfersOut;
	}

	// Builds a summary from a list of transactions using streams and lambdas
	public static TransactionSummary from(List<Transaction> transactions) {
		return new TransactionSummary(
				transactions.size(),
				totalOf(transactions, TransactionType.DEPOSIT),
				totalOf(transactions, TransactionType.WITHDRAWAL),
				totalOf(transactions, TransactionType.TRANSFER_CREDIT),
				totalOf(transactions, TransactionType.TRANSFER_DEBIT));
	}

	// Adds up the amounts of every transaction of one type
	private static BigDecimal totalOf(List<Transaction> transactions, TransactionType type) {
		return transactions.stream()
				.filter(t -> t.getType() == type)
				.map(Transaction::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public int getTransactionCount() {
		return transactionCount;
	}

	public BigDecimal getTotalDeposits() {
		return totalDeposits;
	}

	public BigDecimal getTotalWithdrawals() {
		return totalWithdrawals;
	}

	public BigDecimal getTotalTransfersIn() {
		return totalTransfersIn;
	}

	public BigDecimal getTotalTransfersOut() {
		return totalTransfersOut;
	}

	// Money in minus money out
	public BigDecimal getNetChange() {
		return totalDeposits.add(totalTransfersIn).subtract(totalWithdrawals).subtract(totalTransfersOut);
	}
}