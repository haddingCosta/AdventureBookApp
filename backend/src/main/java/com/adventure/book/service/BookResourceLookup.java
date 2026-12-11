package com.adventure.book.service;

import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.model.UserEntity;
import com.adventure.book.model.UserProgressEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.SectionOptionRepository;
import com.adventure.book.repository.UserProgressRepository;
import com.adventure.book.repository.UserRepository;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Centralizes entity retrieval and ownership validation across domain services
 * to avoid duplicating lookup and boundary checks.
 */
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookResourceLookup {

	private final BookRepository bookRepository;
	private final BookSectionRepository sectionRepository;
	private final SectionOptionRepository optionRepository;
	private final UserRepository userRepository;
	private final UserProgressRepository progressRepository;

	/**
	 * Fetches a book by ID or throws when no matching record exists.
	 */
	public BookEntity getBookOrThrow(UUID bookId) {
		return bookRepository.findById(bookId)
			.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));
	}

	/**
	 * Fetches a book by ID and verifies it is currently published.
	 */
	public BookEntity getPublishedBookOrThrow(UUID bookId, boolean useIllegalArgument) {
		BookEntity book = getBookOrThrow(bookId);
		// Preserve caller-specific exception types when an unpublished book is accessed.
		if (!Boolean.TRUE.equals(book.getPublished())) {
			if (useIllegalArgument) {
				throw new IllegalArgumentException("Book is not published: " + bookId);
			}
			throw new IllegalStateException("Book is not published: " + bookId);
		}
		return book;
	}

	/**
	 * Fetches a section with its options and ensures it belongs to the target book.
	 */
	public BookSectionEntity getSectionInBookOrThrow(UUID bookId, UUID sectionId) {
		BookSectionEntity section = sectionRepository.findWithOptionsById(sectionId)
			.orElseThrow(() -> new NoSuchElementException("Section not found: " + sectionId));

		UUID ownerBookId = section.getBook() != null ? section.getBook().getId() : null;
		if (!bookId.equals(ownerBookId)) {
			throw new IllegalArgumentException("Section does not belong to the specified book.");
		}
		return section;
	}

	/**
	 * Fetches a section by its sequence number within a specific book.
	 */
	public BookSectionEntity getSectionByNumberInBookOrThrow(UUID bookId, int sectionNumber) {
		return sectionRepository.findByBookIdAndNumber(bookId, sectionNumber)
			.orElseThrow(() -> new NoSuchElementException(
				"Section (" + sectionNumber + ") not found for book: " + bookId
			));
	}

	/**
	 * Resolves the opening section of a book ordered by section number.
	 */
	public BookSectionEntity getStartingSectionOrThrow(BookEntity book) {
		return sectionRepository.findFirstByBookOrderByNumberAsc(book)
			.orElseThrow(() -> new IllegalStateException("Book has no sections: " + book.getId()));
	}

	/**
	 * Resolves a target section within the same book, allowing null for terminal options.
	 */
	public BookSectionEntity resolveTargetSection(UUID bookId, UUID nextSectionId) {
		if (nextSectionId == null) {
			return null;
		}
		return sectionRepository.findById(nextSectionId)
			.filter(target -> target.getBook() != null && bookId.equals(target.getBook().getId()))
			.orElseThrow(() -> new IllegalArgumentException("Invalid nextSectionId: " + nextSectionId));
	}

	/**
	 * Fetches a section option by ID or throws if not found.
	 */
	public SectionOptionEntity getOptionOrThrow(UUID optionId) {
		return optionRepository.findById(optionId)
			.orElseThrow(() -> new NoSuchElementException("Section option not found: " + optionId));
	}

	/**
	 * Verifies that a section option exists without loading the full entity.
	 */
	public void ensureOptionExists(UUID optionId) {
		if (!optionRepository.existsById(optionId)) {
			throw new NoSuchElementException("Section option not found: " + optionId);
		}
	}

	/**
	 * Fetches a section option and verifies it belongs to a section of the given book.
	 */
	public SectionOptionEntity getOptionInBookOrThrow(UUID bookId, UUID optionId) {
		SectionOptionEntity option = getOptionOrThrow(optionId);

		UUID ownerBookId = option.getSection() != null && option.getSection().getBook() != null
			? option.getSection().getBook().getId()
			: null;
		if (!bookId.equals(ownerBookId)) {
			throw new IllegalArgumentException("Section option does not belong to the specified book.");
		}
		return option;
	}

	/**
	 * Fetches a user by ID or throws when not found.
	 */
	public UserEntity getUserOrThrow(UUID userId) {
		return userRepository.findById(userId)
			.orElseThrow(() -> new NoSuchElementException("User not found: " + userId));
	}

	/**
	 * Fetches persisted progress for a user and book pair.
	 */
	public UserProgressEntity getProgressOrThrow(UUID userId, UUID bookId) {
		return progressRepository.findByUserIdAndBookId(userId, bookId)
			.orElseThrow(() -> new NoSuchElementException(
				"Progress not found for user " + userId + " and book " + bookId
			));
	}

	/**
	 * Fetches a progress record by its own ID.
	 */
	public UserProgressEntity getProgressByIdOrThrow(UUID progressId) {
		return progressRepository.findById(progressId)
			.orElseThrow(() -> new NoSuchElementException("Progress not found: " + progressId));
	}
}