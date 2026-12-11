package com.adventure.book.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

	/**
	 * Centralizzes the error processing to create the http response based on the errorCode
	 *
	 * @param exception The intercepted exception
	 * @param errorCode code of the error deet3ecteds
	 * @return ErrorResponseDto and corresponding HTTP status
	 */
	private ErrorResponseDto makeErrorResponse(final Throwable exception, final ErrorCode errorCode) {
		return ErrorResponseDto.builder()
			.errorCode(errorCode.getCode())
			.message(exception.getMessage() != null ? exception.getMessage() : errorCode.getDefaultMessage())
			.timestamp(LocalDateTime.now())
			.build();
	}

	private ErrorResponseDto makeErrorResponse(final String message, final ErrorCode errorCode) {
		return ErrorResponseDto.builder()
			.errorCode(errorCode.getCode())
			.message(message != null && !message.isBlank() ? message : errorCode.getDefaultMessage())
			.timestamp(LocalDateTime.now())
			.build();
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponseDto handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
		String paramName = ex.getName();
		String invalidValue = ex.getValue() != null ? ex.getValue().toString() : "null";
		String requiredType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "value";
		String message = String.format(
			"Invalid %s for parameter '%s': '%s'",
			requiredType,
			paramName,
			invalidValue
		);

		log.warn("Invalid parameter type: {}", message);
		return makeErrorResponse(message, ErrorCode.INVALID_PARAMETER);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponseDto handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
		String message = ex.getBindingResult().getFieldErrors().stream()
			.map(error -> error.getField() + ": " + error.getDefaultMessage())
			.collect(Collectors.joining("; "));

		log.warn("Request body validation failed: {}", message);
		return makeErrorResponse(message, ErrorCode.INVALID_PARAMETER);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponseDto handleConstraintViolation(ConstraintViolationException ex) {
		String message = ex.getConstraintViolations().stream()
			.map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
			.collect(Collectors.joining("; "));

		log.warn("Constraint violation encountered: {}", message);
		return makeErrorResponse(message, ErrorCode.INVALID_PARAMETER);
	}

	/**
	 * Handles illegal argument exceptions, such as empty or invalid file uploads.
	 *
	 * @param ex The intercepted IllegalArgumentException
	 * @return ResponseEntity with structured ErrorResponseDto and corresponding HTTP status
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponseDto handleIllegalArgumentException(IllegalArgumentException ex) {
		log.warn("Validation error encountered: {}", ex.getMessage());

		return makeErrorResponse(ex, ErrorCode.INVALID_FILE_UPLOAD);
	}

	/**
	 * Handles runtime exceptions during database persistence.
	 *
	 * @param ex The intercepted RuntimeException
	 * @return ResponseEntity with structured ErrorResponseDto and corresponding HTTP status
	 */
	@ExceptionHandler(DataAccessException.class)
	@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
	public ErrorResponseDto handleDatabaseException(DataAccessException ex) {
		log.error("Internal processing error encountered: {}", ex.getMessage(), ex);

		return makeErrorResponse(ex, ErrorCode.DATABASE_PERSISTENCE_ERROR);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponseDto handleJsonException(HttpMessageNotReadableException ex) {
		log.error("Invslid JSON found {}", ex.getMessage(), ex);

		return makeErrorResponse(ex, ErrorCode.INVALID_JSON_FORMAT);
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	@ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
	public ErrorResponseDto handleMaxUploadException(MaxUploadSizeExceededException ex) {
		log.error("Max upload size exceeded {}", ex.getMessage(), ex);

		return makeErrorResponse(ex, ErrorCode.MAX_UPLOAD_SIZE_ERROR);
	}

	@ExceptionHandler(MultipartException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponseDto handleMultipartException(MultipartException ex) {
		log.error("Multipart invalid {}", ex.getMessage(), ex);

		return makeErrorResponse(ex, ErrorCode.MULTI_PART_ERROR);
	}

	@ExceptionHandler({IOException.class, UncheckedIOException.class})
	@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
	public ErrorResponseDto handleIoException(Exception ex) {
		log.error("Fail to process file {}", ex.getMessage(), ex);

		return makeErrorResponse(ex, ErrorCode.INVALID_FILE_UPLOAD);
	}

	/**
	 * Handles invalid adventure structure exceptions when a referenced target section cannot be found.
	 *
	 * @param ex The intercepted InvalidAdventureStructureException
	 * @return ResponseEntity with structured ErrorResponseDto and HTTP status 417 (Expectation Failed)
	 */
	@ExceptionHandler(InvalidAdventureStructureException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponseDto handleInvalidAdventureStructureException(InvalidAdventureStructureException ex) {
		log.error("Invalid adventure structure encountered: {}", ex.getMessage(), ex);

		return makeErrorResponse(ex,  ErrorCode.INVALID_ADVENTURE_STRUCTURE);
	}

	/**
	 * Handles the object when it cannot be found.
	 *
	 * @param ex The intercepted InvalidAdventureStructureException
	 * @return ResponseEntity with structured ErrorResponseDto and HTTP status 417 (Expectation Failed)
	 */
	@ExceptionHandler(NoSuchElementException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ErrorResponseDto handleGenericNotFoundException(NoSuchElementException ex) {
		log.error("Not found: {}", ex.getMessage(), ex);

		return makeErrorResponse(ex,  ErrorCode.NOT_FOUND);
	}




	/**
	 * Handles runtime exceptions.
	 *
	 * @param ex The intercepted RuntimeException
	 * @return ResponseEntity with structured ErrorResponseDto and corresponding HTTP status
	 */
	@ExceptionHandler(RuntimeException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public ErrorResponseDto handleRuntimeException(RuntimeException ex) {
		log.error("Internal processing error encountered: {}", ex.getMessage(), ex);

		return makeErrorResponse(ex, ErrorCode.GENERIC_ERROR);
	}


	@ExceptionHandler(UnauthenticatedUserException.class)
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public ErrorResponseDto handleRuntimeException(UnauthenticatedUserException ex) {
		log.error("Internal processing error encountered: {}", ex.getMessage(), ex);

		return makeErrorResponse(ex, ErrorCode.GENERIC_ERROR);
	}

	@ExceptionHandler(IllegalStateException.class)
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public ErrorResponseDto handleIllegalStateException(IllegalStateException ex) {
		log.error("Invalid state discovered: {}", ex.getMessage(), ex);

		return makeErrorResponse(ex, ErrorCode.INVALID_STATE);
	}
}