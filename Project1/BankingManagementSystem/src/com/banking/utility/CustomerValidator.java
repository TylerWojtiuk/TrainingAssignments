package com.banking.utility;

import java.util.regex.Pattern;

import com.banking.exception.ValidationException;

// Checks that a customer's name, email, and phone look real before they are saved.
public final class CustomerValidator {

	private static final int MIN_NAME_LENGTH = 2;
	private static final int MAX_NAME_LENGTH = 100;
	private static final int MAX_EMAIL_LENGTH = 100;
	private static final int MAX_PHONE_LENGTH = 15; // matches VARCHAR(15) in the database
	private static final int MIN_PHONE_DIGITS = 7;

	// Starts with a letter (any language), then letters, spaces, periods, apostrophes, or hyphens
	private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} .'\\-]*$");

	// name@domain.tld: no spaces, no double dots, and a real ending such as .com
	private static final Pattern EMAIL = Pattern.compile(
			"^[A-Za-z0-9_%+\\-]+(?:\\.[A-Za-z0-9_%+\\-]+)*"
			+ "@(?:[A-Za-z0-9](?:[A-Za-z0-9\\-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$");

	// Optional leading plus, then digits, spaces, parentheses, and hyphens only
	private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ()\\-]+$");

	private CustomerValidator() {
		// Utility class: no objects needed
	}

	// Returns the cleaned name (trimmed, single spaces) or throws if it is not a valid name
	public static String requireValidName(String name) {
		if (name == null || name.trim().isEmpty()) {
			throw new ValidationException("Customer name cannot be empty.");
		}
		String cleaned = name.trim().replaceAll("\\s+", " ");
		if (cleaned.length() < MIN_NAME_LENGTH || cleaned.length() > MAX_NAME_LENGTH
				|| !NAME.matcher(cleaned).matches()) {
			throw new ValidationException("Name must be 2 to 100 characters and use only letters, "
					+ "spaces, hyphens, apostrophes, and periods.");
		}
		return cleaned;
	}

	// Returns the cleaned email (trimmed) or throws if it is not a valid email format
	public static String requireValidEmail(String email) {
		if (email == null || email.trim().isEmpty()) {
			throw new ValidationException("Email cannot be empty.");
		}
		String cleaned = email.trim();
		if (cleaned.length() > MAX_EMAIL_LENGTH || !EMAIL.matcher(cleaned).matches()) {
			throw new ValidationException("Please enter a valid email address, such as name@example.com.");
		}
		return cleaned;
	}

	// Returns the cleaned phone number (trimmed, single spaces) or throws if it is not valid
	public static String requireValidPhone(String phone) {
		if (phone == null || phone.trim().isEmpty()) {
			throw new ValidationException("Phone number cannot be empty.");
		}
		String cleaned = phone.trim().replaceAll("\\s+", " ");
		int digits = cleaned.replaceAll("\\D", "").length();
		if (cleaned.length() > MAX_PHONE_LENGTH || digits < MIN_PHONE_DIGITS
				|| !PHONE.matcher(cleaned).matches()) {
			throw new ValidationException("Phone number must have at least 7 digits and at most 15 characters, "
					+ "using only digits, spaces, parentheses, hyphens, and an optional leading plus.");
		}
		return cleaned;
	}
}