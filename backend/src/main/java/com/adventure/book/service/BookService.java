package com.adventure.book.service;

import com.adventure.book.dto.BookResponseDto;
import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.CreateBookRequestDto;
import com.adventure.book.dto.CreateChoiceRequestDto;
import com.adventure.book.dto.CreateSectionRequestDto;
import com.adventure.book.dto.SectionResponseDto;
import com.adventure.book.mapper.BookMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.SectionOptionRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages book lifecycle operations, section/option authoring, structural validation,
 * and publication state transitions.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

	private static final int DEFAULT_INITIAL_HEALTH = 10;

	private final BookRepository bookRepository;
	private final BookSectionRepository sectionRepository;
	private final SectionOptionRepository optionRepository;
	private final BookMapper bookMapper;
	private final BookStructureValidator bookStructureValidator;

	/**
	 * Returns a paginated list of all books.
	 */
	public Page<BookResponseDto> findAll(Pageable pageable) {
		return bookRepository.findAll(pageable).map(bookMapper::toResponseDto);
	}

	/**
	 * Retrieves a single book by ID or throws if not found.
	 */
	public BookResponseDto findById(UUID bookId) {
		return bookMapper.toResponseDto(getBookOrThrow(bookId));
	}

	/**
	 * Creates a new book persisted with published=false by default and 10 HP fallback.
	 */
	@Transactional
	public BookResponseDto create(CreateBookRequestDto request) {
		BookEntity entity = bookMapper.toEntity(request);
		if (entity.getInitialHealth() == null) {
			entity.setInitialHealth(DEFAULT_INITIAL_HEALTH);
		}
		// New books always start unpublished until explicitly validated and published.
		entity.setPublished(false);
		return bookMapper.toResponseDto(bookRepository.save(entity));
	}

	/**
	 * Updates book metadata and resets published state to false so changes require re-publication.
	 */
	@Transactional
	public BookResponseDto update(UUID bookId, CreateBookRequestDto request) {
		BookEntity book = getBookOrThrow(bookId);
		bookMapper.updateEntity(book, request);
		if (book.getInitialHealth() == null) {
			book.setInitialHealth(DEFAULT_INITIAL_HEALTH);
		}
		book.setPublished(false);
		return bookMapper.toResponseDto(bookRepository.save(book));
	}

	/**
	 * Validates structural rules for the given book and marks it as published if valid.
	 */
	@Transactional
	public BookResponseDto publish(UUID bookId) {
		BookEntity book = getBookOrThrow(bookId);
		List<BookSectionEntity> sections = sectionRepository
			.findByBookIdOrderByNumberAsc(bookId, Pageable.unpaged())
			.getContent();
		List<SectionOptionEntity> options = sections.stream()
			.flatMap(section -> section.getOptions() != null ? section.getOptions().stream() : Stream.empty())
			.toList();

		bookStructureValidator.validate(book, sections, options);
		book.setPublished(true);
		return bookMapper.toResponseDto(bookRepository.save(book));
	}

	/**
	 * Unpublishes a book so it is no longer available for active gameplay.
	 */
	@Transactional
	public BookResponseDto unpublish(UUID bookId) {
		BookEntity book = getBookOrThrow(bookId);
		book.setPublished(false);
		return bookMapper.toResponseDto(bookRepository.save(book));
	}

	/**
	 * Deletes an existing book by ID.
	 */
	@Transactional
	public void delete(UUID bookId) {
		bookRepository.delete(getBookOrThrow(bookId));
	}

	/**
	 * Lists sections of a book ordered by section number.
	 */
	public Page<BookSectionDto> findSections(UUID bookId, Pageable pageable) {
		getBookOrThrow(bookId);
		return sectionRepository.findByBookIdOrderByNumberAsc(bookId, pageable).map(bookMapper::toSectionDto);
	}

	/**
	 * Adds a new section to a book and unpublishes the book if it was previously published.
	 */
	@Transactional
	public SectionResponseDto addSection(UUID bookId, CreateSectionRequestDto request) {
		BookEntity book = getBookOrThrow(bookId);
		BookSectionEntity section = new BookSectionEntity();
		section.setBook(book);
		section.setNumber(request.number());
		section.setText(request.text());
		section.setType(request.type());
		BookSectionEntity savedSection = sectionRepository.save(section);

		unpublishIfNeeded(book);
		return bookMapper.toSectionResponseDto(savedSection);
	}

	/**
	 * Adds a navigation/action option to a section, verifying ownership and target section validity.
	 */
	@Transactional
	public SectionResponseDto addOption(UUID bookId, UUID sectionId, CreateChoiceRequestDto request) {
		BookSectionEntity section = sectionRepository.findWithOptionsById(sectionId)
			.orElseThrow(() -> new NoSuchElementException("Section not found: " + sectionId));
		if (!section.getBook().getId().equals(bookId)) {
			throw new IllegalArgumentException("Section does not belong to the specified book.");
		}

		BookSectionEntity nextSection = null;
		if (request.nextSectionId() != null) {
			nextSection = sectionRepository.findById(request.nextSectionId())
				.filter(target -> target.getBook().getId().equals(bookId))
				.orElseThrow(() -> new IllegalArgumentException("Invalid nextSectionId: " + request.nextSectionId()));
		}

		SectionOptionEntity option = new SectionOptionEntity();
		option.setSection(section);
		option.setNextSection(nextSection);
		option.setDescription(request.description());
		option.setType(request.type());

		section.getOptions().add(optionRepository.save(option));
		unpublishIfNeeded(section.getBook());
		return bookMapper.toSectionResponseDto(section);
	}

	/**
	 * Ensures a book is marked unpublished whenever its content or structure changes.
	 */
	private void unpublishIfNeeded(BookEntity book) {
		if (Boolean.TRUE.equals(book.getPublished())) {
			book.setPublished(false);
			bookRepository.save(book);
		}
	}

	/**
	 * Loads a book entity or throws NoSuchElementException when absent.
	 */
	private BookEntity getBookOrThrow(UUID bookId) {
		return bookRepository.findById(bookId)
			.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));
	}
}