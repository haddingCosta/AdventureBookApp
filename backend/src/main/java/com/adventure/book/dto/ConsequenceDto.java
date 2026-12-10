package com.adventure.book.dto;

import java.util.UUID;

public record ConsequenceDto(
	UUID id,
	String text,
	String value,
	String type
) {
}
