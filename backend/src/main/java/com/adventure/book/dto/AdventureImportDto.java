package com.adventure.book.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AdventureImportDto(
	String title,
	String description,
	String author,
	String difficulty,
	String type,
	List<SectionImportDto> sections
) {
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record SectionImportDto(
		@JsonAlias({"id", "number", "sectionNumber"})
		Object rawId,
		@JsonAlias({"text", "content"})
		String content,
		String type,
		@JsonAlias({"choices", "options"}) List<ChoiceImportDto> choices
	) {
		/**
		 * Normalizes and returns the section number as an Integer,
		 * supporting both numeric and string representations in the JSON.
		 */
		public Integer sectionNumber() {
			if (rawId == null) {
				return null;
			}
			if (rawId instanceof Integer) {
				return (Integer) rawId;
			}
			if (rawId instanceof String) {
				try {
					return Integer.valueOf((String) rawId);
				} catch (NumberFormatException e) {
					throw new IllegalArgumentException("Invalid section ID format: " + rawId);
				}
			}
			return Integer.valueOf(rawId.toString());
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record ChoiceImportDto(
		@JsonAlias({"text", "description"}) String text,
		@JsonAlias({"nextSectionNumber", "gotoId", "next"}) Integer nextSectionNumber,

		// Suporta o objeto aninhado 'consequence' do JSON
		@JsonAlias("consequence") ConsequenceDto consequence,

		// Mantém retrocompatibilidade caso venha plano
		String consequenceType,
		String consequenceValue,
		String consequenceText
	) {
		// Métodos auxiliares para ir buscar os valores quer venham do objeto aninhado quer planos
		public String getEffectiveType() {
			return consequence != null ? consequence.type() : consequenceType;
		}

		public String getEffectiveValue() {
			return consequence != null ? consequence.value() : consequenceValue;
		}

		public String getEffectiveText() {
			return consequence != null ? consequence.text() : consequenceText;
		}
	}

	public record ConsequenceDto(
		String type,
		String value,
		String text
	) {}
}