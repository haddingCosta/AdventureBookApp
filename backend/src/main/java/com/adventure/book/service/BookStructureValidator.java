package com.adventure.book.service;

import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Validates the structural integrity of an adventure book against the domain rules:
 * 1. Exactly one beginning section (zero or more than one is invalid).
 * 2. At least one ending section (zero is invalid; multiple are allowed).
 * 3. Every non-ending section must define at least one option.
 * 4. Every option targeting another section must reference a valid section within the same book.
 */
@Component
public class BookStructureValidator {

	private static final Set<String> BEGINNING_TYPES = Set.of("BEGINNING", "START", "INITIAL");
	private static final Set<String> ENDING_TYPES = Set.of("ENDING", "END", "VICTORY", "DEATH");

	/**
	 * Validates a book and its complete section/option graph.
	 *
	 * @param book the book entity being validated
	 * @param sections all sections belonging to the book
	 * @param allOptions all options belonging to the book's sections
	 * @throws IllegalArgumentException if any structural rule is violated
	 */
	public void validate(
		BookEntity book,
		List<BookSectionEntity> sections,
		List<SectionOptionEntity> allOptions
	) {
		if (book == null) {
			throw new IllegalArgumentException("Book must not be null.");
		}
		if (sections == null || sections.isEmpty()) {
			throw new IllegalArgumentException("Invalid book: book must contain at least one section.");
		}

		// Collect all valid section IDs that belong to this book.
		Set<UUID> validSectionIds = sections.stream()
			.filter(section -> section != null && section.getId() != null)
			.filter(section -> section.getBook() == null
				|| section.getBook().getId() == null
				|| book.getId() == null
				|| section.getBook().getId().equals(book.getId()))
			.map(BookSectionEntity::getId)
			.collect(Collectors.toSet());

		// Rule 1: A book must have exactly one beginning section.
		long beginningCount = sections.stream()
			.filter(this::isBeginningSection)
			.count();
		if (beginningCount != 1) {
			throw new IllegalArgumentException(
				"Invalid book: expected exactly one beginning section, found " + beginningCount + "."
			);
		}

		// Rule 2: A book must have at least one ending section.
		long endingCount = sections.stream()
			.filter(this::isEndingSection)
			.count();
		if (endingCount < 1) {
			throw new IllegalArgumentException(
				"Invalid book: book must have at least one ending section."
			);
		}

		// Rule 3 & Rule 4: Non-ending sections must have options, and option targets must be valid.
		for (BookSectionEntity section : sections) {
			if (section == null) {
				continue;
			}
			List<SectionOptionEntity> sectionOptions = section.getOptions();
			boolean hasOptions = sectionOptions != null && !sectionOptions.isEmpty();

			if (!isEndingSection(section) && !hasOptions) {
				throw new IllegalArgumentException(
					"Invalid book: non-ending section " + section.getId() + " has no options."
				);
			}

			if (hasOptions) {
				for (SectionOptionEntity option : sectionOptions) {
					validateOptionTarget(option, validSectionIds);
				}
			}
		}

		// Validate any additional options passed explicitly in allOptions.
		if (allOptions != null) {
			for (SectionOptionEntity option : allOptions) {
				validateOptionTarget(option, validSectionIds);
			}
		}
	}

	/**
	 * Validates that an option's nextSection reference (when present) points to a valid section ID.
	 */
	private void validateOptionTarget(SectionOptionEntity option, Set<UUID> validSectionIds) {
		if (option == null) {
			return;
		}
		BookSectionEntity nextSection = option.getNextSection();
		if (nextSection != null) {
			UUID nextSectionId = nextSection.getId();
			if (nextSectionId == null || !validSectionIds.contains(nextSectionId)) {
				throw new IllegalArgumentException(
					"Invalid book: option " + option.getId() + " references an invalid nextSectionId (" + nextSectionId + ")."
				);
			}
		}
	}

	/**
	 * Checks whether a section represents the beginning of the adventure.
	 */
	public boolean isBeginningSection(BookSectionEntity section) {
		if (section == null || section.getType() == null) {
			return false;
		}
		return BEGINNING_TYPES.contains(section.getType().trim().toUpperCase());
	}

	/**
	 * Checks whether a section represents an ending of the adventure.
	 */
	public boolean isEndingSection(BookSectionEntity section) {
		if (section == null || section.getType() == null) {
			return false;
		}
		return ENDING_TYPES.contains(section.getType().trim().toUpperCase());
	}
}