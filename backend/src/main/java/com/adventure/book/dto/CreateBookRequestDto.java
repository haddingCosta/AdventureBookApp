package com.adventure.book.dto;

import com.adventure.book.model.BookLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateBookRequestDto(
	@NotBlank(message = "Book title must not be blank")
	String title,

	@NotNull(message = "Book level must not be empty")
	BookLevel level,

	@NotBlank(message = "Book author must not be blank")
	String author,

	@NotNull(message = "Initial health must not be null")
	@Positive(message = "Initial health must be greater than zero")
	Integer initialHealth
) {
}