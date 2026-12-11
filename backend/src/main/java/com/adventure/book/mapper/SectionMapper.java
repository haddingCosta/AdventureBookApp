package com.adventure.book.mapper;

import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.ConsequenceDto;
import com.adventure.book.dto.SectionOptionDto;
import com.adventure.book.dto.requests.CreateChoiceRequestDto;
import com.adventure.book.dto.requests.CreateSectionRequestDto;
import com.adventure.book.dto.requests.UpdateSectionRequestDto;
import com.adventure.book.dto.responses.SectionResponseDto;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.ConsequenceEntity;
import com.adventure.book.model.SectionOptionEntity;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import org.springframework.stereotype.Component;

/**
 * Maps section entities and nested options/consequences to and from DTOs.
 */
@Component
public class SectionMapper {

	/**
	 * Creates a new {@link BookSectionEntity} from a creation request and parent book.
	 */
	public BookSectionEntity toSectionEntity(CreateSectionRequestDto request, BookEntity book) {
		BookSectionEntity section = new BookSectionEntity();
		section.setBook(book);
		section.setNumber(request.getNumber());
		section.setText(request.getText());
		section.setType(request.getType());
		return section;
	}

	/**
	 * Updates an existing {@link BookSectionEntity} from an update request.
	 */
	public BookSectionEntity toSectionEntity(UpdateSectionRequestDto request, BookSectionEntity section) {
		section.setNumber(request.getNumber());
		section.setText(request.getText());
		section.setType(request.getType());
		return section;
	}

	/**
	 * Creates a new {@link SectionOptionEntity} linking source and target sections.
	 */
	public SectionOptionEntity toOptionEntity(
		CreateChoiceRequestDto request,
		BookSectionEntity section,
		BookSectionEntity nextSection
	) {
		SectionOptionEntity option = new SectionOptionEntity();
		option.setSection(section);
		option.setNextSection(nextSection);
		option.setDescription(request.description());
		return option;
	}

	/**
	 * Maps a {@link BookSectionEntity} to a {@link BookSectionDto}.
	 */
	public BookSectionDto toSectionDto(BookSectionEntity entity) {
		return new BookSectionDto(
			entity.getId(),
			entity.getBook() != null ? entity.getBook().getId() : null,
			entity.getNumber(),
			entity.getText(),
			entity.getType(),
			mapList(entity.getOptions(), this::toOptionDto)
		);
	}

	/**
	 * Maps a {@link BookSectionEntity} to a {@link SectionResponseDto}.
	 */
	public SectionResponseDto toSectionResponseDto(BookSectionEntity entity) {
		return new SectionResponseDto(
			entity.getBook() != null ? entity.getBook().getId() : null,
			entity.getId(),
			entity.getNumber(),
			entity.getText(),
			entity.getType(),
			mapList(entity.getOptions(), this::toOptionDto)
		);
	}

	/**
	 * Maps a {@link SectionOptionEntity} to a {@link SectionOptionDto}.
	 */
	public SectionOptionDto toOptionDto(SectionOptionEntity entity) {
		return new SectionOptionDto(
			entity.getId(),
			entity.getNextSection() != null ? entity.getNextSection().getId() : null,
			entity.getDescription(),
			mapList(entity.getConsequences(), this::toConsequenceDto)
		);
	}

	/**
	 * Maps a {@link ConsequenceEntity} to a {@link ConsequenceDto}.
	 */
	public ConsequenceDto toConsequenceDto(ConsequenceEntity entity) {
		return new ConsequenceDto(
			entity.getId(),
			entity.getText(),
			entity.getValue(),
			entity.getType()
		);
	}

	private <T, R> List<R> mapList(Collection<T> items, Function<T, R> mapper) {
		return items == null || items.isEmpty() ? List.of() : items.stream().map(mapper).toList();
	}
}