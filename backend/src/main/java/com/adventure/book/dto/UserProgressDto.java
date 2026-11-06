package com.adventure.book.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object record representing user reading progress and health.
 */
public record UserProgressDto(
	Long id,
	Long userId,
	Long bookId,
	Long currentSectionId,
	Integer healthPoints,
	LocalDateTime updatedAt
) {}