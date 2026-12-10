package com.adventure.book.service;

import com.adventure.book.dto.responses.BookResponseDto;
import com.adventure.book.dto.requests.CreateBookRequestDto;
import com.adventure.book.dto.requests.UpdateBookRequestDto;
import com.adventure.book.mapper.BookMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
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
 * Manages book lifecycle operations, structural validation before publishing,
 * and publication state transitions.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

	private static final int DEFAULT_INITIAL_HEALTH = 10;

	private final BookRepository bookRepository;
	private final BookSectionRepository sectionRepository;
	private final BookMapper bookMapper;
	private final BookStructureValidator bookStructureValidator;
	private final BookPublicationPolicy publicationPolicy;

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
	 * Creates a new book persisted with published=false by default and fallback initial health.
	 */
	@Transactional
	public BookResponseDto create(CreateBookRequestDto request) {
		BookEntity entity = bookMapper.toEntity(request);
		applyInitialHealthFallback(entity);
		entity.setPublished(false);
		return bookMapper.toResponseDto(bookRepository.save(entity));
	}

	/**
	 * Updates book metadata and resets published state so changes require re-publication.
	 */
	@Transactional
	public BookResponseDto update(UUID bookId, UpdateBookRequestDto request) {
		BookEntity book = getBookOrThrow(bookId);
		bookMapper.updateEntity(book, request);
		applyInitialHealthFallback(book);
		publicationPolicy.unpublishOnContentChange(book);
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

	private void applyInitialHealthFallback(BookEntity book) {
		if (book.getInitialHealth() == null) {
			book.setInitialHealth(DEFAULT_INITIAL_HEALTH);
		}
	}

	private BookEntity getBookOrThrow(UUID bookId) {
		return bookRepository.findById(bookId)
			.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));
	}
}
