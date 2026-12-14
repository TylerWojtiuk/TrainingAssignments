package com.banking;

import java.math.BigDecimal;
import java.util.List;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.model.TransactionSummary;

public interface BankOperations {

	// Customer management
	Customer createCustomer(String name, String email, String phone);

	Customer getCustomer(int customerId) throws InvalidAccountException;

	// Account management
	Account createAccount(int customerId, String accountType) throws InvalidAccountException;

	Account getAccount(long accountNumber) throws InvalidAccountException;

	// Money operations
	void deposit(long accountNumber, BigDecimal amount) throws InvalidAccountException;

	void withdraw(long accountNumber, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException;

	BigDecimal getBalance(long accountNumber) throws InvalidAccountException;

	void transfer(long fromAccount, long toAccount, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException;

	// Transaction history (overloaded: all records, or filtered by type)
	List<Transaction> getTransactionHistory(long accountNumber) throws InvalidAccountException;

	List<Transaction> getTransactionHistory(long accountNumber, String transactionType)
			throws InvalidAccountException;

	// Transaction summary: built from the history, so every implementation shares the same logic
	default TransactionSummary getTransactionSummary(long accountNumber) throws InvalidAccountException {
		return TransactionSummary.from(getTransactionHistory(accountNumber));
	}
}