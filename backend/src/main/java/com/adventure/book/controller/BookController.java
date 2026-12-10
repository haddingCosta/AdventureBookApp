package com.adventure.book.controller;

import com.adventure.book.dto.BookResponseDto;
import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.CreateBookRequestDto;
import com.adventure.book.dto.CreateChoiceRequestDto;
import com.adventure.book.dto.CreateSectionRequestDto;
import com.adventure.book.dto.SectionResponseDto;
import com.adventure.book.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes REST endpoints for managing adventure books, sections, options,
 * and publication lifecycle states.
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Validated
public class BookController {

	private final BookService bookService;

	/**
	 * Returns a paginated list of books.
	 */
	@GetMapping
	public ResponseEntity<Page<BookResponseDto>> findAll(Pageable pageable) {
		return ResponseEntity.ok(bookService.findAll(pageable));
	}

	/**
	 * Returns details for a specific book by ID.
	 */
	@GetMapping("/{bookId}")
	public ResponseEntity<BookResponseDto> findById(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		return ResponseEntity.ok(bookService.findById(bookId));
	}

	/**
	 * Creates a new book entry.
	 */
	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<BookResponseDto> create(@Valid @RequestBody CreateBookRequestDto request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(bookService.create(request));
	}

	/**
	 * Updates an existing book entry.
	 */
	@PutMapping("/{bookId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<BookResponseDto> update(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@Valid @RequestBody CreateBookRequestDto request
	) {
		return ResponseEntity.ok(bookService.update(bookId, request));
	}

	/**
	 * Validates structural rules and publishes a book so players can start it.
	 */
	@PatchMapping("/{bookId}/publish")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<BookResponseDto> publish(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		return ResponseEntity.ok(bookService.publish(bookId));
	}

	/**
	 * Unpublishes a book so it is hidden or blocked from gameplay.
	 */
	@PatchMapping("/{bookId}/unpublish")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<BookResponseDto> unpublish(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		return ResponseEntity.ok(bookService.unpublish(bookId));
	}

	/**
	 * Deletes a book by ID.
	 */
	@DeleteMapping("/{bookId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		bookService.delete(bookId);
		return ResponseEntity.noContent().build();
	}

	/**
	 * Returns sections for a specific book.
	 */
	@GetMapping("/{bookId}/sections")
	public ResponseEntity<Page<BookSectionDto>> findSections(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		Pageable pageable
	) {
		return ResponseEntity.ok(bookService.findSections(bookId, pageable));
	}

	/**
	 * Adds a new section to a book.
	 */
	@PostMapping("/{bookId}/sections")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<SectionResponseDto> addSection(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@Valid @RequestBody CreateSectionRequestDto request
	) {
		return ResponseEntity.status(HttpStatus.CREATED).body(bookService.addSection(bookId, request));
	}

	/**
	 * Adds a choice option to a section within a book.
	 */
	@PostMapping("/{bookId}/sections/{sectionId}/options")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<SectionResponseDto> addOption(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@NotNull(message = "Section ID must not be null")
		@PathVariable UUID sectionId,
		@Valid @RequestBody CreateChoiceRequestDto request
	) {
		return ResponseEntity.status(HttpStatus.CREATED).body(bookService.addOption(bookId, sectionId, request));
	}
}