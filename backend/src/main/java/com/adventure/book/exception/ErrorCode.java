package com.adventure.book.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

	INVALID_FILE_UPLOAD("ERR_ADV_001", "The uploaded file is invalid or empty."),
	INVALID_JSON_FORMAT("ERR_ADV_002", "Failed to parse the adventure JSON structure."),
	DATABASE_PERSISTENCE_ERROR("ERR_ADV_003", "An error occurred while saving the adventure to the database."),
	GENERIC_ERROR("ERR_ADV_004", "An error occurred."),
	MAX_UPLOAD_SIZE_ERROR("ERR_ADV_005", "Max upload size exceeded."),
	MULTI_PART_ERROR("ERR_ADV_006", "Multipart request invalid or missing file."),
	NOT_FOUND("ERR_ADV_007", "Object not found."),
	INVALID_ADVENTURE_STRUCTURE("ERR_ADV_008", "Invalidd adventure structure."),
	UNAUTHORIZED("ERR_ADV_009", "Unauthorized access."),
	INVALID_STATE("ERR_ADV_010", "Invalid state."),
	INVALID_PARAMETER("ERR_ADV_011", "Invalid request parameter.")
	;


	private final String code;
	private final String defaultMessage;

	ErrorCode(String code, String defaultMessage) {
		this.code = code;
		this.defaultMessage = defaultMessage;
	}
}