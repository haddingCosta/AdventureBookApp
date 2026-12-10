package com.adventure.book.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateSectionRequestDto(
	@NotNull(message = "Section number must not be null")
	Integer number,

	@NotBlank(message = "Section text must not be blank")
	String text,

	@NotBlank(message = "Section type must not be blank")
	String type
) {
}