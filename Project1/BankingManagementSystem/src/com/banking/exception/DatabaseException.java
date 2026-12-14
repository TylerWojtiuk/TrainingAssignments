package com.banking.exception;

import java.sql.SQLException;

// Thrown when something goes wrong while talking to MySQL (connection lost, bad SQL, and so on).
// It extends IllegalStateException, so Main's existing catch block keeps working.
public class DatabaseException extends IllegalStateException {

	private static final long serialVersionUID = 1L;

	public DatabaseException(String message, SQLException cause) {
		super(message, cause);
	}
}