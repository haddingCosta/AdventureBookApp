package com.adventure.book.dto.requests;

import lombok.Data;

@Data
public class UpdateSectionRequestDto extends CreateSectionRequestDto {

	public UpdateSectionRequestDto() {
		super();
	}

	public UpdateSectionRequestDto(Integer number, String text, String type) {
		super(number, text, type);
	}
}