package com.banking.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

	private static final String PROPERTIES_FILE = "db.properties";

	private static final String URL;
	private static final String USERNAME;
	private static final String PASSWORD;

	// Runs once, the first time this class is used: loads the settings from db.properties
	static {
		Properties properties = new Properties();
		try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
			if (input == null) {
				throw new IllegalStateException(PROPERTIES_FILE + " was not found on the classpath.");
			}
			properties.load(input);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + PROPERTIES_FILE, e);
		}
		URL = properties.getProperty("db.url");
		USERNAME = properties.getProperty("db.username");
		PASSWORD = properties.getProperty("db.password");
	}

	private DBConnection() {
		// Utility class: no objects needed
	}

	// Returns a NEW connection every call. The caller must close it (try-with-resources).
	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL, USERNAME, PASSWORD);
	}
}