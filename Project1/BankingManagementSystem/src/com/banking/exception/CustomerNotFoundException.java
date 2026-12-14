package com.banking.exception;

// Thrown when a customer ID does not exist.
// It extends InvalidAccountException, so existing method signatures, catch blocks, and tests keep working.
public class CustomerNotFoundException extends InvalidAccountException {

	private static final long serialVersionUID = 1L;

	public CustomerNotFoundException(int customerId) {
		super("Customer not found: " + customerId);
	}
}