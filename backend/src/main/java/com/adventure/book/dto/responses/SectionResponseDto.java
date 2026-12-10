package com.adventure.book.dto.responses;

import com.adventure.book.dto.SectionOptionDto;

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
