package com.adventure.book.dto.responses;

import com.adventure.book.dto.SectionOptionDto;
import com.adventure.book.model.SectionType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.UUID;

public record PlaySectionResponseDto(
	UUID bookId,
	UUID sectionId,
	Integer sectionNumber,
	String text,
	@Enumerated(EnumType.STRING)
	SectionType sectionType,
	Integer health,
	java.util.List<SectionOptionDto> options
) {
}
