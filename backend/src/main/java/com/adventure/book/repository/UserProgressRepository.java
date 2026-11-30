package com.adventure.book.repository;

import com.adventure.book.model.UserProgressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for UserProgressEntity data access.
 */
@Repository
public interface UserProgressRepository extends JpaRepository<UserProgressEntity, Long> {

	/**
	 * Finds user progress for a specific user and book.
	 *
	 * @param userId the user ID
	 * @param bookId the book ID
	 * @return an optional containing the user progress entity
	 */
	Optional<UserProgressEntity> findByUserIdAndBookId(Long userId, Long bookId);
}
