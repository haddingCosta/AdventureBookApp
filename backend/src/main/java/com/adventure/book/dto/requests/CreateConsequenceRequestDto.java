package com.adventure.book.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload for creating a consequence attached to a section option.
 */
public record CreateConsequenceRequestDto(
	@NotBlank(message = "Consequence text is required.")
	@Size(max = 500, message = "Consequence text must not exceed 500 characters.")
	String text,

	@NotBlank(message = "Consequence value is required.")
	@Size(max = 255, message = "Consequence value must not exceed 255 characters.")
	String value,

	@NotBlank(message = "Consequence type is required.")
	@Size(max = 100, message = "Consequence type must not exceed 100 characters.")
	String type
) {
}
