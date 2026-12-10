package com.adventure.book.dto;

import java.util.List;
import java.util.UUID;

public record BookSectionDto(
	UUID id,
	UUID bookId,
	Integer number,
	String text,
	String type,
	List<SectionOptionDto> options
) {
}
