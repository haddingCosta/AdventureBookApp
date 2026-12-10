package com.adventure.book.service;

import com.adventure.book.dto.requests.CreateUserRequestDto;
import com.adventure.book.dto.responses.UserResponseDto;
import com.adventure.book.mapper.UserMapper;
import com.adventure.book.model.UserEntity;
import com.adventure.book.repository.UserRepository;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles user registration, lookups, and uniqueness validation without exposing
 * raw credentials in responses.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	/**
	 * Returns a paginated list of users.
	 */
	public Page<UserResponseDto> findAll(Pageable pageable) {
		return userRepository.findAll(pageable).map(userMapper::toResponseDto);
	}

	/**
	 * Retrieves a user by ID or throws when not found.
	 */
	public UserResponseDto findById(UUID userId) {
		return userMapper.toResponseDto(getUserOrThrow(userId));
	}

	/**
	 * Registers a new user after verifying unique username and email constraints.
	 */
	@Transactional
	public UserResponseDto create(CreateUserRequestDto request) {
		validateUniqueCredentials(request.username(), request.email());

		UserEntity user = new UserEntity();
		user.setName(request.name());
		user.setUsername(request.username());
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setType(request.type());

		return userMapper.toResponseDto(userRepository.save(user));
	}

	private void validateUniqueCredentials(String username, String email) {
		if (userRepository.existsByUsername(username)) {
			throw new IllegalArgumentException("Username is already in use: " + username);
		}
		if (userRepository.existsByEmail(email)) {
			throw new IllegalArgumentException("Email is already in use: " + email);
		}
	}

	private UserEntity getUserOrThrow(UUID userId) {
		return userRepository.findById(userId)
			.orElseThrow(() -> new NoSuchElementException("User not found: " + userId));
	}
}
