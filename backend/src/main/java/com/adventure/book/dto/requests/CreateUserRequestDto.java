package com.adventure.book.dto.requests;

import com.adventure.book.model.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload for registering a new user account.
 */
public record CreateUserRequestDto(
	@NotBlank(message = "Name is required.")
	@Size(max = 150, message = "Name must not exceed 150 characters.")
	String name,

	@NotBlank(message = "Username is required.")
	@Size(min = 3, max = 60, message = "Username must be between 3 and 60 characters.")
	String username,

	@NotBlank(message = "Email is required.")
	@Email(message = "Email must be valid.")
	@Size(max = 150, message = "Email must not exceed 150 characters.")
	String email,

	@NotBlank(message = "Password is required.")
	@Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters.")
	String password,

	@NotNull(message = "User type is required.")
	UserType type
) {
}
