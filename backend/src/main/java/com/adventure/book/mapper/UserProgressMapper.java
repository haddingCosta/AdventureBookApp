package com.adventure.book.mapper;

import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.model.UserProgressEntity;
import org.springframework.stereotype.Component;

/**
 * Maps UserProgressEntity records to UserProgressDto representations.
 */
@Component
public class UserProgressMapper {

	/**
	 * Converts a UserProgressEntity into its DTO representation.
	 */
	public UserProgressDto toDto(UserProgressEntity entity) {
		return new UserProgressDto(
			entity.getId(),
			entity.getUser() != null ? entity.getUser().getId() : null,
			entity.getBook() != null ? entity.getBook().getId() : null,
			entity.getSection() != null ? entity.getSection().getId() : null,
			entity.getHealth()
		);
	}
}
