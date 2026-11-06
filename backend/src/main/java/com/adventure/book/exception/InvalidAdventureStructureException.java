package com.adventure.book.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when an adventure JSON structure fails validation rules.
 */
@ResponseStatus(HttpStatus.EXPECTATION_FAILED)
public class InvalidAdventureStructureException extends RuntimeException {
	public InvalidAdventureStructureException(String message) {
		super(message);
	}
}