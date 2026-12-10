package com.adventure.book.dto.responses;

import java.util.UUID;

/**
 * Public representation of a user without sensitive credential fields.
 */
public record UserResponseDto(
	UUID id,
	String name,
	String username,
	String email,
	String type
) {
}
