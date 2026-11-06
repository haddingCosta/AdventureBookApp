package com.adventure.book.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

	INVALID_FILE_UPLOAD("ERR_ADV_001", HttpStatus.BAD_REQUEST, "The uploaded file is null or empty."),
	INVALID_JSON_FORMAT("ERR_ADV_002", HttpStatus.BAD_REQUEST, "Failed to parse the adventure JSON structure."),
	DATABASE_PERSISTENCE_ERROR("ERR_ADV_003", HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred while saving the adventure to the database.");

	private final String code;
	private final HttpStatus status;
	private final String defaultMessage;

	ErrorCode(String code, HttpStatus status, String defaultMessage) {
		this.code = code;
		this.status = status;
		this.defaultMessage = defaultMessage;
	}
}