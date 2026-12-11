package com.adventure.book.service;

import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.mapper.UserProgressMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.UserEntity;
import com.adventure.book.model.UserProgressEntity;
import com.adventure.book.repository.UserProgressRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages player playthrough state per user and book, including starting runs
 * and advancing between sections within the same book.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserProgressService {

	private static final int DEFAULT_INITIAL_HEALTH = 100;

	private final UserProgressRepository progressRepository;
	private final UserProgressMapper progressMapper;
	private final BookResourceLookup resourceLookup;

	/**
	 * Retrieves existing progress for a user in a specific book.
	 */
	public UserProgressDto findByUserAndBook(UUID userId, UUID bookId) {
		UserProgressEntity progress = resourceLookup.getProgressOrThrow(userId, bookId);
		return progressMapper.toDto(progress);
	}

	/**
	 * Starts or resets a playthrough using the book's initial health and opening section.
	 */
	@Transactional
	public UserProgressDto startOrReset(UUID userId, UUID bookId) {
		UserEntity user = resourceLookup.getUserOrThrow(userId);
		BookEntity book = resourceLookup.getPublishedBookOrThrow(bookId, false);
		BookSectionEntity startingSection = resourceLookup.getStartingSectionOrThrow(book);

		int initialHealth = book.getInitialHealth() != null ? book.getInitialHealth() : DEFAULT_INITIAL_HEALTH;

		UserProgressEntity progress = progressRepository.findByUserIdAndBookId(userId, bookId)
			.orElseGet(UserProgressEntity::new);
		progress.setUser(user);
		progress.setBook(book);
		progress.setSection(startingSection);
		progress.setHealth(initialHealth);

		return progressMapper.toDto(progressRepository.save(progress));
	}

	/**
	 * Advances an active playthrough to a valid section in the same book with updated health.
	 */
	@Transactional
	public UserProgressDto advanceSection(UUID progressId, UUID nextSectionId, int updatedHealth) {
		UserProgressEntity progress = resourceLookup.getProgressByIdOrThrow(progressId);
		BookEntity book = progress.getBook();
		UUID bookId = book != null ? book.getId() : null;
		// Delegate ownership check and null handling for terminal options to lookup.
		BookSectionEntity targetSection = resourceLookup.resolveTargetSection(bookId, nextSectionId);

		progress.setSection(targetSection);
		progress.setHealth(updatedHealth);
		return progressMapper.toDto(progressRepository.save(progress));
	}
}