package com.adventure.book.exception;

public class UnauthenticatedUserException extends IllegalStateException {
	public UnauthenticatedUserException() {
		super("Utilizador não autenticado.");
	}

	public UnauthenticatedUserException(String message) {
		super(message);
	}
}
