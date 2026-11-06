package com.adventure.book.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing a user's reading and adventure progress, including health points.
 */
@Entity
@Table(name = "user_progress")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProgressEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "book_id", nullable = false)
	private Long bookId;

	@Column(name = "current_section_id")
	private Long currentSectionId;

	@Column(name = "health_points", nullable = false)
	private Integer healthPoints = 10;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt = LocalDateTime.now();

	/**
	 * Constructs user progress entity with default health points (10).
	 *
	 * @param userId the user ID
	 * @param bookId the book ID
	 * @param currentSectionId the current section ID
	 */
	public UserProgressEntity(Long userId, Long bookId, Long currentSectionId) {
		this.userId = userId;
		this.bookId = bookId;
		this.currentSectionId = currentSectionId;
		this.healthPoints = 10;
	}
}