package com.adventure.book.controller;

import com.adventure.book.dto.requests.CreateUserRequestDto;
import com.adventure.book.dto.responses.UserResponseDto;
import com.adventure.book.service.UserService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes endpoints for user registration and lookup operations.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	/**
	 * Returns a paginated list of users.
	 */
	@GetMapping
	public Page<UserResponseDto> findAll(Pageable pageable) {
		return userService.findAll(pageable);
	}

	/**
	 * Retrieves a single user by identifier.
	 */
	@GetMapping("/{userId}")
	public UserResponseDto findById(@PathVariable UUID userId) {
		return userService.findById(userId);
	}

	/**
	 * Registers a new user account.
	 */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponseDto create(@Valid @RequestBody CreateUserRequestDto request) {
		return userService.create(request);
	}
}
