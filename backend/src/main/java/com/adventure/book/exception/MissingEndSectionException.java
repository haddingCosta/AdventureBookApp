package com.adventure.book.exception;

public class MissingEndSectionException extends InvalidAdventureStructureException {
	public MissingEndSectionException() {
		super("The adventure must contain at least one END section.");
	}
}
