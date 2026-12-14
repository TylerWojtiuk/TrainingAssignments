package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CurrentAccount extends Account {

	// New current account: zero balance, today's date
	public CurrentAccount(long accountNumber, int customerId) {
		super(accountNumber, customerId, AccountType.CURRENT);
	}

	// Full record, for example loaded from the database
	public CurrentAccount(long accountNumber, int customerId, BigDecimal balance, LocalDate creationDate) {
		super(accountNumber, customerId, AccountType.CURRENT, balance, creationDate);
	}
}