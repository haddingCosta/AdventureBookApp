package com.adventure.book.dto;

import java.util.UUID;

public record SectionResponseDto(
	UUID bookId,
	UUID sectionId,
	Integer sectionNumber,
	String text,
	String sectionType,
	java.util.List<SectionOptionDto> options
) {
}
