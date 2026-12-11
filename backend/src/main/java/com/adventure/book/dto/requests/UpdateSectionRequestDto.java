package com.adventure.book.dto.requests;

import com.adventure.book.model.SectionType;
import lombok.Data;

@Data
public class UpdateSectionRequestDto extends CreateSectionRequestDto {

	public UpdateSectionRequestDto() {
		super();
	}

	public UpdateSectionRequestDto(Integer number, String text, SectionType type) {
		super(number, text, type);
	}
}