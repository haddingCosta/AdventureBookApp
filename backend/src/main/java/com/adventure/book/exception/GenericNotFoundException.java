package com.adventure.book.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class GenericNotFoundException extends RuntimeException {
	public GenericNotFoundException(final String name, final String id) {
		super(name + " with id " + id + " not found.");
	}
}
