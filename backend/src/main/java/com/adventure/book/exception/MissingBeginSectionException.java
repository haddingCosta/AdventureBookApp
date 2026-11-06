package com.adventure.book.exception;

public class MissingBeginSectionException extends InvalidAdventureStructureException {
	public MissingBeginSectionException() {
		super("The adventure must contain exactly one BEGIN section.");
	}
}
