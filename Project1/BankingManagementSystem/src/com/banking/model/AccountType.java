package com.banking.model;

import com.banking.exception.ValidationException;

// The only two account types the bank offers. The compiler now rejects any other value.
public enum AccountType {

	SAVINGS,
	CURRENT;

	// Converts text such as "savings" or " CURRENT " into the matching type.
	// Anything else is rejected with the same message the app has always shown.
	public static AccountType fromString(String text) {
		if (text != null) {
			String cleaned = text.trim();
			for (AccountType type : values()) {
				if (type.name().equalsIgnoreCase(cleaned)) {
					return type;
				}
			}
		}
		throw new ValidationException("Account type must be SAVINGS or CURRENT.");
	}
}
