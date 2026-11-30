package com.adventure.book.mapper;

import com.adventure.book.dto.BookResponseDto;
import com.adventure.book.dto.ChoiceResponseDto;
import com.adventure.book.dto.CreateBookRequestDto;
import com.adventure.book.dto.SectionResponseDto;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionChoiceEntity;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper component for converting between BookEntity and Book DTOs.
 */
@Component
public class BookMapper {

	/**
	 * Converts a BookEntity to a BookResponseDto, including its sections and choices.
	 *
	 * @param entity the book entity
	 * @return the book response DTO
	 */
	public BookResponseDto toDto(BookEntity entity) {
		if (entity == null) {
			return null;
		}

		List<SectionResponseDto> sectionDtos = entity.getSections() != null ?
			entity.getSections().stream()
				.map(this::toSectionDto)
				.collect(Collectors.toList()) : Collections.emptyList();

		return new BookResponseDto(
			entity.getId(),
			entity.getTitle(),
			entity.getDescription(),
			entity.getAuthor(),
			entity.getIsPublished(),
			entity.getCreatedAt(),
			sectionDtos
		);
	}

	/**
	 * Converts a BookSectionEntity to a SectionResponseDto.
	 */
	private SectionResponseDto toSectionDto(BookSectionEntity section) {
		if (section == null) {
			return null;
		}

		List<ChoiceResponseDto> optionDtos = section.getChoices() != null ?
			section.getChoices().stream()
				.map(this::toChoiceDto)
				.collect(Collectors.toList()) : Collections.emptyList();

		return new SectionResponseDto(
			section.getId(),
			section.getSectionNumber(),
			section.getType(),
			section.getContent(),
			optionDtos
		);
	}

	/**
	 * Converts a SectionChoiceEntity to a ChoiceResponseDto.
	 */
	private ChoiceResponseDto toChoiceDto(SectionChoiceEntity choice) {
		if (choice == null) {
			return null;
		}

		return new ChoiceResponseDto(
			choice.getId(),
			choice.getChoiceText(), // Ajusta para choice.getDescription() se aplicável na tua entidade
			choice.getNextSectionNumber() // Ajusta para choice.getGotoId() se aplicável na tua entidade
		);
	}

	/**
	 * Converts a CreateBookRequestDto to a BookEntity.
	 *
	 * @param requestDto the create book request DTO
	 * @return the book entity
	 */
	public BookEntity toEntity(CreateBookRequestDto requestDto) {
		if (requestDto == null) {
			return null;
		}

		BookEntity book = new BookEntity(
			requestDto.title(),
			requestDto.description(),
			requestDto.author(),
			requestDto.isPublished() != null ? requestDto.isPublished() : false
		);

		if (requestDto.sections() != null) {
			requestDto.sections().forEach(secDto -> {
				BookSectionEntity section = new BookSectionEntity();
				section.setSectionNumber(secDto.sectionNumber());
				section.setType(secDto.type());
				section.setContent(secDto.content());

				if (secDto.options() != null) {
					secDto.options().forEach(optDto -> {
						SectionChoiceEntity choice = new SectionChoiceEntity();
						choice.setChoiceText(optDto.text());
						choice.setNextSectionNumber(optDto.gotoId());
						choice.setConsequenceType(optDto.consequenceType());
						choice.setConsequenceValue(optDto.consequenceValue());
						section.getChoices().add(choice);
					});
				}
				book.addSection(section);
			});
		}

		return book;
	}
}