package com.adventure.book.dto;

import java.util.List;

/**
 * Represents the current gameplay state for a given section in an active adventure run.
 */
public record PlaySectionResponseDto(
	Long progressId,
	Long bookId,
	String bookTitle,
	Integer currentSectionNumber,
	String sectionType,
	String content,
	List<SectionChoiceDto> choices,
	boolean completed,
	Integer healthPoints
) {}