package com.adventure.book.dto;

import jakarta.validation.constraints.NotEmpty;

public record CreateChoiceRequestDto(
	@NotEmpty(message = "Missing the description text field")
	String text,
	Integer gotoId,
	String consequenceType,
	String consequenceValue
) {}