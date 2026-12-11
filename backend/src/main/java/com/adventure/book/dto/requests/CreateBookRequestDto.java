package com.adventure.book.dto.requests;

import com.adventure.book.model.BookLevel;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateBookRequestDto implements Serializable {
	@NotBlank(message = "Book title must not be blank")
	private String title;

	@NotNull(message = "Book level must not be empty")
	@Enumerated(EnumType.STRING)
	private BookLevel level;

	@NotBlank(message = "Book author must not be blank")
	private String author;

	@NotNull(message = "Initial health must not be null")
	@Positive(message = "Initial health must be greater than zero")
	private Integer initialHealth;

}