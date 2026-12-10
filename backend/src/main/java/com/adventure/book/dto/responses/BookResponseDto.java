package com.adventure.book.dto.responses;

import com.adventure.book.model.BookLevel;

import java.util.UUID;

public record BookResponseDto(
	UUID id,
	String title,
	BookLevel level,
	String author,
	Integer initialHealth,
	Boolean published
) {}
