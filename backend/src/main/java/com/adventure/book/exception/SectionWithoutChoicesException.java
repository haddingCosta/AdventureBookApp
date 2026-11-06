package com.adventure.book.exception;

public class SectionWithoutChoicesException extends InvalidAdventureStructureException {
	public SectionWithoutChoicesException(Integer sectionNumber) {
		super("Non-ending section number " + sectionNumber + " has no choices.");
	}
}