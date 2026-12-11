package com.adventure.book.mapper;

import com.adventure.book.dto.responses.PlaySectionResponseDto;
import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.UserProgressEntity;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GameplayMapper {

	private final BookMapper bookMapper;
	private final SectionMapper sectionMapper;

	public UserProgressDto toProgressDto(UserProgressEntity entity) {
		return new UserProgressDto(
			entity.getId(),
			entity.getUser() != null ? entity.getUser().getId() : null,
			entity.getBook() != null ? entity.getBook().getId() : null,
			entity.getSection() != null ? entity.getSection().getId() : null,
			entity.getHealth()
		);
	}

	public PlaySectionResponseDto toPlaySectionDto(UserProgressEntity progress, BookSectionEntity section) {
		var options = section.getOptions() == null
			? List.<com.adventure.book.dto.SectionOptionDto>of()
			: section.getOptions().stream().map(sectionMapper::toOptionDto).toList();

		return new PlaySectionResponseDto(
			progress.getBook().getId(),
			section.getId(),
			section.getNumber(),
			section.getText(),
			section.getType().name(),
			progress.getHealth(),
			options
		);
	}
}