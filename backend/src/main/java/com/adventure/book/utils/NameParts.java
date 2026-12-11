package com.adventure.book.utils;

public record NameParts(String firstName, String lastName) {

	public static NameParts splitFullName(String fullName) {
		if (fullName == null) {
			return new NameParts(null, null);
		}
		String normalized = fullName.trim().replaceAll("\\s+", " ");
		if (normalized.isEmpty()) {
			return new NameParts(null, null);
		}
		String[] parts = normalized.split(" ", 2);
		String firstName = parts[0];
		String lastName = parts.length > 1 ? parts[1] : null;
		return new NameParts(firstName, lastName);
	}
}