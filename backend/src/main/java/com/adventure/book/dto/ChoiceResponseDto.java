package com.adventure.book.dto;

public record ChoiceResponseDto(
	Long id,
	String description,
	Integer gotoId
) {}