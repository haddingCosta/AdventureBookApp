package com.adventure.book.model;

import java.util.Locale;

public enum UserType {
	ADMIN,
	GAMER;

	public static UserType fromValue(String rawValue) {
		if (rawValue == null || rawValue.isBlank()) {
			throw new IllegalArgumentException("User type is required");
		}

		String normalized = rawValue.trim().toUpperCase(Locale.ROOT);
		try {
			return UserType.valueOf(normalized);
		} catch (IllegalArgumentException ex) {
			throw new IllegalArgumentException("Unsupported user type: " + rawValue, ex);
		}
	}
}