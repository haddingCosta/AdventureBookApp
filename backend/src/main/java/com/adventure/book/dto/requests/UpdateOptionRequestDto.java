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
	String description
) {
}
