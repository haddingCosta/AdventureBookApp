package com.adventure.book.dto.requests;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record CreateChoiceRequestDto(
	UUID nextSectionId,

	@NotBlank(message = "Choice description must not be blank")
	String description,

	@NotBlank(message = "Choice type must not be blank")
	String type
) {
}