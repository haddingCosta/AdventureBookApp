package com.adventure.book.dto;

import com.adventure.book.model.SectionType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.List;
import java.util.UUID;

public record BookSectionDto(
	UUID id,
	UUID bookId,
	Integer number,
	String text,
	@Enumerated(EnumType.STRING)
	SectionType type,
	List<SectionOptionDto> options
) {
}
