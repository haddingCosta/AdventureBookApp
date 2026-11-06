package com.adventure.book.dto;

import java.util.List;

public record CreateSectionRequestDto(
	Integer sectionNumber,
	String type, // "BEGIN", "NODE", "END"
	String content,
	List<CreateChoiceRequestDto> options
) {}