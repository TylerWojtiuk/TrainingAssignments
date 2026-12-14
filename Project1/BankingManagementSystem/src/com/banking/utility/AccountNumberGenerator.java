package com.banking.utility;

import java.util.concurrent.atomic.AtomicLong;

public class AccountNumberGenerator {

	// The first account number handed out will be 1000000001
	private static final long STARTING_NUMBER = 1000000000L;

	private static final AtomicLong counter = new AtomicLong(STARTING_NUMBER);

	private AccountNumberGenerator() {
	}

	// Returns the next unique account number
	public static long next() {
		return counter.incrementAndGet();
	}

	// Moves the counter forward so numbers already in use are never repeated
	public static void setLastUsed(long lastUsedNumber) {
		counter.accumulateAndGet(lastUsedNumber, Math::max);
	}
}