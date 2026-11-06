package com.adventure.book.dto;

/**
 * Data Transfer Object record representing an option/choice in a book section.
 */
public record SectionChoiceDto(
	Long id,
	String choiceText,
	Integer nextSectionNumber,
	String consequenceType,
	String consequenceValue
) {}