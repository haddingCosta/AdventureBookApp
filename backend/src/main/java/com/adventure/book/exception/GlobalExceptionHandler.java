package com.adventure.book.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Handles illegal argument exceptions, such as empty or invalid file uploads.
	 *
	 * @param ex The intercepted IllegalArgumentException
	 * @return ResponseEntity with structured ErrorResponseDto and corresponding HTTP status
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponseDto> handleIllegalArgumentException(IllegalArgumentException ex) {
		log.warn("Validation error encountered: {}", ex.getMessage());

		ErrorResponseDto errorResponse = ErrorResponseDto.builder()
			.errorCode(ErrorCode.INVALID_FILE_UPLOAD.getCode())
			.message(ex.getMessage() != null ? ex.getMessage() : ErrorCode.INVALID_FILE_UPLOAD.getDefaultMessage())
			.timestamp(LocalDateTime.now())
			.build();

		return ResponseEntity
			.status(ErrorCode.INVALID_FILE_UPLOAD.getStatus())
			.body(errorResponse);
	}

	/**
	 * Handles runtime exceptions during JSON parsing, file processing, or database persistence.
	 *
	 * @param ex The intercepted RuntimeException
	 * @return ResponseEntity with structured ErrorResponseDto and corresponding HTTP status
	 */
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<ErrorResponseDto> handleRuntimeException(RuntimeException ex) {
		log.error("Internal processing error encountered: {}", ex.getMessage(), ex);

		ErrorResponseDto errorResponse = ErrorResponseDto.builder()
			.errorCode(ErrorCode.DATABASE_PERSISTENCE_ERROR.getCode())
			.message(ex.getMessage() != null ? ex.getMessage() : ErrorCode.DATABASE_PERSISTENCE_ERROR.getDefaultMessage())
			.timestamp(LocalDateTime.now())
			.build();

		return ResponseEntity
			.status(ErrorCode.DATABASE_PERSISTENCE_ERROR.getStatus())
			.body(errorResponse);
	}

	/**
	 * Handles invalid adventure structure exceptions when a referenced target section cannot be found.
	 *
	 * @param ex The intercepted InvalidAdventureStructureException
	 * @return ResponseEntity with structured ErrorResponseDto and HTTP status 417 (Expectation Failed)
	 */
	@ExceptionHandler(InvalidAdventureStructureException.class)
	public ResponseEntity<ErrorResponseDto> handleInvalidAdventureStructureException(InvalidAdventureStructureException ex) {
		log.error("Invalid adventure structure encountered: {}", ex.getMessage(), ex);

		ErrorResponseDto errorResponse = ErrorResponseDto.builder()
			.errorCode("INVALID_ADVENTURE_STRUCTURE")
			.message(ex.getMessage() != null ? ex.getMessage() : "Target section was not found")
			.timestamp(LocalDateTime.now())
			.build();

		return ResponseEntity
			.status(HttpStatus.EXPECTATION_FAILED)
			.body(errorResponse);
	}

	/**
	 * Handles the object when it cannot be found.
	 *
	 * @param ex The intercepted InvalidAdventureStructureException
	 * @return ResponseEntity with structured ErrorResponseDto and HTTP status 417 (Expectation Failed)
	 */
	@ExceptionHandler(GenericNotFoundException.class)
	public ResponseEntity<ErrorResponseDto> handleGenericNotFoundException(GenericNotFoundException ex) {
		log.error("Not found: {}", ex.getMessage(), ex);

		ErrorResponseDto errorResponse = ErrorResponseDto.builder()
			.errorCode("NOT_FOUND")
			.message(ex.getMessage() != null ? ex.getMessage() : "Not found")
			.timestamp(LocalDateTime.now())
			.build();

		return ResponseEntity
			.status(HttpStatus.NOT_FOUND)
			.body(errorResponse);
	}
}