package com.adventure.book.service;

import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.requests.CreateChoiceRequestDto;
import com.adventure.book.dto.requests.CreateSectionRequestDto;
import com.adventure.book.dto.requests.UpdateSectionRequestDto;
import com.adventure.book.dto.responses.SectionResponseDto;
import com.adventure.book.exception.DuplicateResourceException;
import com.adventure.book.mapper.SectionMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.SectionOptionRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages book sections, option creation, and publication invalidation
 * whenever narrative structure changes.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SectionService {

	private final BookSectionRepository sectionRepository;
	private final SectionOptionRepository optionRepository;
	private final SectionMapper sectionMapper;
	private final BookPublicationPolicy publicationPolicy;
	private final BookResourceLookup resourceLookup;

	/**
	 * Returns a paginated list of sections belonging to a book ordered by section number.
	 */
	public Page<BookSectionDto> findSections(UUID bookId, Pageable pageable) {
		resourceLookup.getBookOrThrow(bookId);
		return sectionRepository.findByBookIdOrderByNumberAsc(bookId, pageable).map(sectionMapper::toSectionDto);
	}

	/**
	 * Retrieves a specific section by ID ensuring it belongs to the specified book.
	 */
	public BookSectionDto getSectionInsideBook(final UUID bookId, final UUID sectionId) {
		return sectionMapper.toSectionDto(resourceLookup.getSectionInBookOrThrow(bookId, sectionId));
	}

	/**
	 * Retrieves a specific section by number within the specified book.
	 */
	public BookSectionDto getSectionInsideBook(final UUID bookId, final int sectionNumber) {
		return sectionMapper.toSectionDto(resourceLookup.getSectionByNumberInBookOrThrow(bookId, sectionNumber));
	}

	/**
	 * Adds a new section to a book and unpublishes the book if it was published.
	 */
	@Transactional
	public SectionResponseDto addSection(UUID bookId, CreateSectionRequestDto request) {
		BookEntity book = resourceLookup.getBookOrThrow(bookId);
		BookSectionEntity savedSection = sectionRepository.save(sectionMapper.toSectionEntity(request, book));
		publicationPolicy.unpublishOnContentChange(book);
		return sectionMapper.toSectionResponseDto(savedSection);
	}

	/**
	 * Updates an existing section while preventing duplicate section numbers within the same book.
	 */
	@Transactional
	public SectionResponseDto updateSection(final UUID bookId, final UUID sectionId, final UpdateSectionRequestDto request) {
		BookEntity book = resourceLookup.getBookOrThrow(bookId);
		BookSectionEntity section = resourceLookup.getSectionInBookOrThrow(bookId, sectionId);
		boolean numberChanged = !section.getNumber().equals(request.getNumber());

		// Only check for duplicate section numbers when the number itself is modified.
		if (numberChanged && sectionRepository.existsByBookIdAndNumberAndIdNot(bookId, request.getNumber(), sectionId)) {
			throw new DuplicateResourceException(
				"Section number " + request.getNumber() + " already exists in book: " + bookId
			);
		}

		section = sectionRepository.save(sectionMapper.toSectionEntity(request, section));
		publicationPolicy.unpublishOnContentChange(book);
		return sectionMapper.toSectionResponseDto(section);
	}

	/**
	 * Creates a navigation or action option linking a source section to a validated target section.
	 */
	@Transactional
	public SectionResponseDto addOption(UUID bookId, UUID sectionId, CreateChoiceRequestDto request) {
		BookSectionEntity section = resourceLookup.getSectionInBookOrThrow(bookId, sectionId);
		BookSectionEntity nextSection = resourceLookup.resolveTargetSection(bookId, request.nextSectionId());

		SectionOptionEntity savedOption = optionRepository.save(
			sectionMapper.toOptionEntity(request, section, nextSection)
		);
		section.getOptions().add(savedOption);
		publicationPolicy.unpublishOnContentChange(section.getBook());
		return sectionMapper.toSectionResponseDto(section);
	}
}