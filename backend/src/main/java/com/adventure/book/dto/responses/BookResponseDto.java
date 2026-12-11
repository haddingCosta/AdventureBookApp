package com.adventure.book.dto.responses;

import com.adventure.book.model.BookLevel;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.UUID;

public record BookResponseDto(
	UUID id,
	String title,
	@Enumerated(EnumType.STRING)
	BookLevel level,
	String author,
	Integer initialHealth,
	Boolean published
) {}
