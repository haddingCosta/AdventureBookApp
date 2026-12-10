package com.adventure.book.dto.responses;

import com.adventure.book.dto.SectionOptionDto;

import java.util.UUID;

public record PlaySectionResponseDto(
	UUID bookId,
	UUID sectionId,
	Integer sectionNumber,
	String text,
	String sectionType,
	Integer health,
	java.util.List<SectionOptionDto> options
) {
}
