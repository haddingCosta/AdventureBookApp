package com.adventure.book.exception;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ErrorResponseDto {
	private final String errorCode;
	private final String message;
	private final LocalDateTime timestamp;
}