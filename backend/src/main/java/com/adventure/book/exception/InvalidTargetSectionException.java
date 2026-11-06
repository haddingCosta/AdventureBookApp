package com.adventure.book.exception;

public class InvalidTargetSectionException extends InvalidAdventureStructureException {
	public InvalidTargetSectionException(Integer targetSectionNumber) {
		super("Target section " + targetSectionNumber + " was not found.");
	}
}
