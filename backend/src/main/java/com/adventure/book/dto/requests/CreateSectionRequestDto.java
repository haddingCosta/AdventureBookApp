package com.adventure.book.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSectionRequestDto  {
	@NotNull(message = "Section number must not be null")
	private Integer number;

	@NotBlank(message = "Section text must not be blank")
	private String text;

	@NotBlank(message = "Section type must not be blank")
	private String type;
}