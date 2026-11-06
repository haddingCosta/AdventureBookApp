package com.adventure.book.dto;

import java.util.List;

/**
 * Data Transfer Object record for creating a new book.
 */
public record CreateBookRequestDto(
	String title,
	String description,
	String author,
	Boolean isPublished,
	List<CreateSectionRequestDto> sections
) {}