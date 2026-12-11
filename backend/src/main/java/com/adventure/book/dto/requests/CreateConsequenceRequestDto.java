package com.adventure.book.dto.requests;

import com.adventure.book.model.ConsequenceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload for creating a consequence attached to a section option.
 */
public record CreateConsequenceRequestDto(
	@NotBlank(message = "Consequence text is required.")
	String text,

	@NotBlank(message = "Consequence value is required.")
	String value,

	@NotNull(message = "Consequence type must not be null")
	ConsequenceType type
) {
}
