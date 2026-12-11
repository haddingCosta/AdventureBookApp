package com.adventure.book.dto;

import com.adventure.book.dto.requests.CreateSectionRequestDto;
import com.adventure.book.model.BookLevel;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record AdventureImportDto(
	@NotBlank(message = "Book title must not be blank")
	String title,

	@NotNull(message = "Book level must not be empty")
	@Enumerated(EnumType.STRING)
	BookLevel level,

	@NotBlank(message = "Book author must not be blank")
	String author,

	@NotNull(message = "Initial health must not be null")
	@Positive(message = "Initial health must be greater than zero")
	Integer initialHealth,

	@NotNull(message = "Sections must not be null")
	@NotEmpty(message = "Sections must not be empty")
	@Valid
	List<CreateSectionRequestDto> sections
) {
}