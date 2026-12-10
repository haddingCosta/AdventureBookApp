package com.adventure.book.controller;

import com.adventure.book.dto.responses.BookResponseDto;
import com.adventure.book.dto.requests.CreateBookRequestDto;
import com.adventure.book.dto.requests.CreateChoiceRequestDto;
import com.adventure.book.dto.responses.SectionResponseDto;
import com.adventure.book.dto.requests.UpdateBookRequestDto;
import com.adventure.book.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Validated
public class BookController {

	private final BookService bookService;

	@GetMapping
	public Page<BookResponseDto> findAll(Pageable pageable) {
		return bookService.findAll(pageable);
	}

	@GetMapping("/{bookId}")
	public BookResponseDto findById(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		return bookService.findById(bookId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	public BookResponseDto create(@Valid @RequestBody CreateBookRequestDto request) {
		return bookService.create(request);
	}

	@PutMapping("/{bookId}")
	@PreAuthorize("hasRole('ADMIN')")
	public BookResponseDto update(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@Valid @RequestBody UpdateBookRequestDto request
	) {
		return bookService.update(bookId, request);
	}

	@PatchMapping("/{bookId}/publish")
	@PreAuthorize("hasRole('ADMIN')")
	public BookResponseDto publish(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		return bookService.publish(bookId);
	}

	@PatchMapping("/{bookId}/unpublish")
	@PreAuthorize("hasRole('ADMIN')")
	public BookResponseDto unpublish(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		return bookService.unpublish(bookId);
	}

	@DeleteMapping("/{bookId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasRole('ADMIN')")
	public void delete(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		bookService.delete(bookId);
	}
}