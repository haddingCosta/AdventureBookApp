package com.adventure.book.dto;

import java.util.List;

public record SectionResponseDto(
	Long id,
	Integer sectionNumber,
	String type,
	String content,
	List<ChoiceResponseDto> options
) {}