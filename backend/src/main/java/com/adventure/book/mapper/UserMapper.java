package com.adventure.book.mapper;

import com.adventure.book.dto.requests.CreateUserRequestDto;
import com.adventure.book.dto.responses.UserResponseDto;
import com.adventure.book.model.UserEntity;
import org.springframework.stereotype.Component;

/**
 * Maps between UserEntity persistence models and user DTOs.
 */
@Component
public class UserMapper {

	/**
	 * Converts a user registration request into a new UserEntity without encoding credentials.
	 */
	public UserEntity toEntity(CreateUserRequestDto request) {
		UserEntity entity = new UserEntity();
		entity.setName(request.name());
		entity.setUsername(request.username());
		entity.setEmail(request.email());
		entity.setType(request.type());
		return entity;
	}

	/**
	 * Maps a persisted UserEntity to a public UserResponseDto excluding password data.
	 */
	public UserResponseDto toResponseDto(UserEntity entity) {
		return new UserResponseDto(
			entity.getId(),
			entity.getName(),
			entity.getUsername(),
			entity.getEmail(),
			entity.getType()
		);
	}
}
