package com.adventure.book.dto;

import java.util.List;
import java.util.UUID;

public record SectionOptionDto(
	UUID id,
	UUID nextSectionId,
	String description,
	String type,
	List<ConsequenceDto> consequences
) {}
