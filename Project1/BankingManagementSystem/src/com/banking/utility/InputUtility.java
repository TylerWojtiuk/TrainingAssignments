package com.banking.utility;

import java.math.BigDecimal;
import java.util.Scanner;

public class InputUtility {

	private static final Scanner scanner = new Scanner(System.in);

	private InputUtility() {
	}

	// Reads a full line of text, re-asking if it is empty
	public static String readString(String prompt) {
		while (true) {
			System.out.print(prompt);
			String input = scanner.nextLine().trim();
			if (!input.isEmpty()) {
				return input;
			}
			System.out.println("Input cannot be empty. Please try again.");
		}
	}

	// Reads a whole number, re-asking if it is not valid
	public static int readInt(String prompt) {
		while (true) {
			System.out.print(prompt);
			try {
				return Integer.parseInt(scanner.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Invalid number. Please enter a whole number.");
			}
		}
	}

	// Reads a long, used for account numbers
	public static long readLong(String prompt) {
		while (true) {
			System.out.print(prompt);
			try {
				return Long.parseLong(scanner.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Invalid number. Please enter a whole number.");
			}
		}
	}

	// Reads a money amount, re-asking if it is not valid or has more than 2 decimal places
	public static BigDecimal readAmount(String prompt) {
		while (true) {
			System.out.print(prompt);
			try {
				BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
				if (amount.scale() > 2) {
					System.out.println("Amount can have at most 2 decimal places.");
					continue;
				}
				return amount;
			} catch (NumberFormatException e) {
				System.out.println("Invalid amount. Please enter a number such as 250 or 99.50.");
			}
		}
	}
}