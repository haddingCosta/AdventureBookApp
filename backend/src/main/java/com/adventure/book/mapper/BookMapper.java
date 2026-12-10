package com.adventure.book.mapper;

import com.adventure.book.dto.BookResponseDto;
import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.ConsequenceDto;
import com.adventure.book.dto.CreateBookRequestDto;
import com.adventure.book.dto.SectionOptionDto;
import com.adventure.book.dto.SectionResponseDto;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.ConsequenceEntity;
import com.adventure.book.model.SectionOptionEntity;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

	public BookEntity toEntity(CreateBookRequestDto dto) {
		BookEntity entity = new BookEntity();
		updateEntity(entity, dto);
		return entity;
	}

	public void updateEntity(BookEntity entity, CreateBookRequestDto dto) {
		entity.setTitle(dto.title());
		entity.setLevel(dto.level());
		entity.setAuthor(dto.author());
		if (dto.initialHealth() != null) {
			entity.setInitialHealth(dto.initialHealth());
		} else if (entity.getInitialHealth() == null) {
			entity.setInitialHealth(100);
		}
	}

	public BookResponseDto toResponseDto(BookEntity entity) {
		return new BookResponseDto(
			entity.getId(),
			entity.getTitle(),
			entity.getLevel(),
			entity.getAuthor(),
			entity.getInitialHealth(),
			entity.getPublished()
		);
	}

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

	public SectionResponseDto toSectionResponseDto(BookSectionEntity entity) {
		return new SectionResponseDto(
			entity.getId(),
			entity.getBook() != null ? entity.getBook().getId() : null,
			entity.getNumber(),
			entity.getText(),
			entity.getType(),
			mapList(entity.getOptions(), this::toOptionDto)
		);
	}

	public SectionOptionDto toOptionDto(SectionOptionEntity entity) {
		return new SectionOptionDto(
			entity.getId(),
			entity.getNextSection() != null ? entity.getNextSection().getId() : null,
			entity.getDescription(),
			entity.getType(),
			mapList(entity.getConsequences(), this::toConsequenceDto)
		);
	}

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