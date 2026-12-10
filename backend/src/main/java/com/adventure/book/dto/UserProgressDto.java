package com.adventure.book.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;

public record UserProgressDto(
	UUID id,

	@NotNull(message = "User ID must not be null")
	UUID userId,

	@NotNull(message = "Book ID must not be null")
	UUID bookId,

	@NotNull(message = "Section ID must not be null")
	UUID sectionId,

	@NotNull(message = "Health must not be null")
	@PositiveOrZero(message = "Health must be zero or greater")
	Integer health
) {
}