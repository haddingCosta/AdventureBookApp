package com.adventure.book.dto.responses;

import java.util.UUID;

/**
 * Cumulative playthrough statistics returned for a user.
 */
public record ScoreResponseDto(
	UUID id,
	UUID userId,
	Integer booksPlayed,
	Integer victories,
	Integer deaths
) {
}
