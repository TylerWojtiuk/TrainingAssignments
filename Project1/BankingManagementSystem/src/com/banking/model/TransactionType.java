package com.banking.model;

import com.banking.exception.ValidationException;

// Every kind of transaction the bank records. The compiler now rejects any other value.
public enum TransactionType {

	DEPOSIT,
	WITHDRAWAL,
	TRANSFER_DEBIT,
	TRANSFER_CREDIT;

	// Converts text such as "deposit" or " WITHDRAWAL " into the matching type.
	// Used for the history filter, which still receives text from callers and tests.
	public static TransactionType fromString(String text) {
		if (text != null) {
			String cleaned = text.trim();
			for (TransactionType type : values()) {
				if (type.name().equalsIgnoreCase(cleaned)) {
					return type;
				}
			}
		}
		throw new ValidationException("Unknown transaction type: " + text);
	}
}