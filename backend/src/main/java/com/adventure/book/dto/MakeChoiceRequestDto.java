package com.adventure.book.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Payload sent by the player when selecting a choice during an active playthrough.
 */
public record MakeChoiceRequestDto(
	@NotNull(message = "Choice ID is required")
	Long choiceId
) {}