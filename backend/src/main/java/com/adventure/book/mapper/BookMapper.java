package com.adventure.book.mapper;

import com.adventure.book.dto.requests.UpdateBookRequestDto;
import com.adventure.book.dto.responses.BookResponseDto;
import com.adventure.book.dto.requests.CreateBookRequestDto;
import com.adventure.book.model.BookEntity;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

	public BookEntity toEntity(UpdateBookRequestDto dto) {
		BookEntity entity = new BookEntity();
		updateEntity(entity, dto);
		return entity;
	}

	public BookEntity toEntity(CreateBookRequestDto dto) {
		BookEntity entity = new BookEntity();
		updateEntity(entity, dto);
		return entity;
	}

	public void updateEntity(BookEntity entity, UpdateBookRequestDto dto) {
		updateEntity(entity,(CreateBookRequestDto) dto);
	}

	public void updateEntity(BookEntity entity, CreateBookRequestDto dto) {
		entity.setTitle(dto.getTitle());
		entity.setLevel(dto.getLevel());
		entity.setAuthor(dto.getAuthor());
		if (dto.getInitialHealth() != null) {
			entity.setInitialHealth(dto.getInitialHealth());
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

	private <T, R> List<R> mapList(Collection<T> items, Function<T, R> mapper) {
		return items == null || items.isEmpty() ? List.of() : items.stream().map(mapper).toList();
	}
}