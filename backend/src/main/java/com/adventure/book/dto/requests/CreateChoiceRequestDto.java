package com.adventure.book.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateChoiceRequestDto(
	UUID nextSectionId,

	@NotBlank(message = "Choice description must not be blank")
	String description
) {
}