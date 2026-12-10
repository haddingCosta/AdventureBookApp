package com.adventure.book.service;

import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.mapper.UserProgressMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.UserEntity;
import com.adventure.book.model.UserProgressEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.UserProgressRepository;
import com.adventure.book.repository.UserRepository;
import java.util.NoSuchElementException;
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
	private final UserRepository userRepository;
	private final BookRepository bookRepository;
	private final BookSectionRepository sectionRepository;
	private final UserProgressMapper progressMapper;

	/**
	 * Retrieves existing progress for a user in a specific book.
	 */
	public UserProgressDto findByUserAndBook(UUID userId, UUID bookId) {
		UserProgressEntity progress = progressRepository.findByUserIdAndBookId(userId, bookId)
			.orElseThrow(() -> new NoSuchElementException(
				"Progress not found for user " + userId + " and book " + bookId
			));
		return progressMapper.toDto(progress);
	}

	/**
	 * Starts or resets a playthrough using the book's initial health and opening section.
	 */
	@Transactional
	public UserProgressDto startOrReset(UUID userId, UUID bookId) {
		UserEntity user = getUserOrThrow(userId);
		BookEntity book = getPublishedBookOrThrow(bookId);
		BookSectionEntity startingSection = getStartingSectionOrThrow(book);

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
		UserProgressEntity progress = progressRepository.findById(progressId)
			.orElseThrow(() -> new NoSuchElementException("Progress not found: " + progressId));

		UUID bookId = progress.getBook() != null ? progress.getBook().getId() : null;
		BookSectionEntity targetSection = sectionRepository.findById(nextSectionId)
			.filter(section -> section.getBook() != null && section.getBook().getId().equals(bookId))
			.orElseThrow(() -> new IllegalArgumentException("Invalid target section for book: " + nextSectionId));

		progress.setSection(targetSection);
		progress.setHealth(updatedHealth);
		return progressMapper.toDto(progressRepository.save(progress));
	}

	private UserEntity getUserOrThrow(UUID userId) {
		return userRepository.findById(userId)
			.orElseThrow(() -> new NoSuchElementException("User not found: " + userId));
	}

	private BookEntity getPublishedBookOrThrow(UUID bookId) {
		BookEntity book = bookRepository.findById(bookId)
			.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));
		if (!Boolean.TRUE.equals(book.getPublished())) {
			throw new IllegalStateException("Book is not published: " + bookId);
		}
		return book;
	}

	private BookSectionEntity getStartingSectionOrThrow(BookEntity book) {
		return sectionRepository.findFirstByBookOrderByNumberAsc(book)
			.orElseThrow(() -> new IllegalStateException("Book has no sections: " + book.getId()));
	}
}