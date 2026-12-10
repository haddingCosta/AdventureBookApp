package com.adventure.book.dto.requests;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MakeChoiceRequestDto(
	@NotNull(message = "Option ID must not be null")
	UUID optionId
) {
}