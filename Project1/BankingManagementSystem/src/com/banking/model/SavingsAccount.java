package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SavingsAccount extends Account {

	// New savings account: zero balance, today's date
	public SavingsAccount(long accountNumber, int customerId) {
		super(accountNumber, customerId, AccountType.SAVINGS);
	}

	// Full record, for example loaded from the database
	public SavingsAccount(long accountNumber, int customerId, BigDecimal balance, LocalDate creationDate) {
		super(accountNumber, customerId, AccountType.SAVINGS, balance, creationDate);
	}
}