package com.adventure.book.dto.responses;

import com.adventure.book.model.UserType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.UUID;

/**
 * Public representation of a user without sensitive credential fields.
 */
public record UserResponseDto(
	UUID id,
	String name,
	String username,
	String email,
	@Enumerated(EnumType.STRING)
	UserType type
) {
}
