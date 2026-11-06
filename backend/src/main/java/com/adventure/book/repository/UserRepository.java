package com.adventure.book.repository;

import com.adventure.book.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for UserEntity data access.
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

	/**
	 * Finds a user by their username.
	 *
	 * @param username the username to search for
	 * @return an optional containing the user entity if found
	 */
	Optional<UserEntity> findByUsername(String username);

	/**
	 * Finds a user by their email.
	 *
	 * @param email the email to search for
	 * @return an optional containing the user entity if found
	 */
	Optional<UserEntity> findByEmail(String email);
}