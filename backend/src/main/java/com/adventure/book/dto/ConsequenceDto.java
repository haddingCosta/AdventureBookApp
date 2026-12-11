package com.adventure.book.dto;

import com.adventure.book.model.ConsequenceType;

import java.util.UUID;

public record ConsequenceDto(
	UUID id,
	String text,
	String value,
	ConsequenceType type
) {
}
