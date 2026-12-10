package com.adventure.book.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/**
 * Payload for updating an existing section option.
 */
public record UpdateOptionRequestDto(
	UUID nextSectionId,

	@NotBlank(message = "Option description is required.")
	@Size(max = 500, message = "Option description must not exceed 500 characters.")
	String description,

	@NotBlank(message = "Option type is required.")
	@Size(max = 100, message = "Option type must not exceed 100 characters.")
	String type
) {
}
