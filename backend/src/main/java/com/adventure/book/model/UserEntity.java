package com.adventure.book.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing a system user.
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

	private static final String DEFAULT_PASSWORD_HASH = "NO_LOCAL_PASSWORD";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String username;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(name = "password_hash", nullable = false)
	private String passwordHash = DEFAULT_PASSWORD_HASH;

	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	/**
	 * Constructs a user entity with username, email, and a default non-null password hash.
	 *
	 * @param username the username
	 * @param email the email address
	 */
	public UserEntity(String username, String email) {
		this.username = username;
		this.email = email;
		this.passwordHash = DEFAULT_PASSWORD_HASH;
	}
}