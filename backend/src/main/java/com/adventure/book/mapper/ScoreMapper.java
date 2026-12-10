package com.adventure.book.mapper;

import com.adventure.book.dto.responses.ScoreResponseDto;
import com.adventure.book.model.ScoreEntity;
import org.springframework.stereotype.Component;

/**
 * Maps ScoreEntity statistics to ScoreResponseDto payloads.
 */
@Component
public class ScoreMapper {

	/**
	 * Converts a ScoreEntity into a ScoreResponseDto.
	 */
	public ScoreResponseDto toResponseDto(ScoreEntity entity) {
		return new ScoreResponseDto(
			entity.getId(),
			entity.getUser() != null ? entity.getUser().getId() : null,
			entity.getBooksPlayed(),
			entity.getVictories(),
			entity.getDeaths()
		);
	}
}
