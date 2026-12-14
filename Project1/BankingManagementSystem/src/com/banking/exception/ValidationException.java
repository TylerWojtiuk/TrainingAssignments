package com.banking.exception;

// Thrown when the caller's input breaks a business rule (empty name, duplicate email, bad amount).
// It extends IllegalArgumentException, so existing catch blocks and tests keep working.
public class ValidationException extends IllegalArgumentException {

	private static final long serialVersionUID = 1L;

	public ValidationException(String message) {
		super(message);
	}
}