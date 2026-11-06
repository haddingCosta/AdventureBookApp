package com.adventure.book.dto;

import java.util.List;

/**
 * Data Transfer Object record representing a section of a book with its choices.
 */
public record BookSectionDto(
	Long id,
	Long bookId,
	Integer sectionNumber,
	String content,
	String type,
	List<SectionChoiceDto> choices
) {}