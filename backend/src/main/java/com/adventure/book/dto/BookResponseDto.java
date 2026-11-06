package com.adventure.book.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object record for returning book details.
 */
public record BookResponseDto(
	Long id,
	String title,
	String description,
	String author,
	Boolean isPublished,
	LocalDateTime createdAt,
	List<SectionResponseDto> sections
	) {}