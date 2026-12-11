package com.adventure.book.dto.requests;

import com.adventure.book.model.SectionType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

	@NotNull(message = "Section type must not be empty")
	@Enumerated(EnumType.STRING)
	private SectionType type;
}