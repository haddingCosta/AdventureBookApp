package com.adventure.book.controller;

import com.adventure.book.dto.BookResponseDto;
import com.adventure.book.dto.CreateBookRequestDto;
import com.adventure.book.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing and retrieving adventure books using DTO records.
 */
@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
@Slf4j
public class BookController {

	private final BookService bookService;


	/**
	 * Retrieves a paginated list of published books.
	 *
	 * @param pageable pagination parameters
	 * @return a page of published book response DTOs
	 */
	@GetMapping(value = "/published")
	public ResponseEntity<Page<BookResponseDto>> getPublishedBooks(Pageable pageable) {
		return ResponseEntity.ok(bookService.getPublishedBooks(pageable));
	}

	/**
	 * Retrieves a paginated list of published books.
	 *
	 * @param pageable pagination parameters
	 * @return a page of published book response DTOs
	 */
	@GetMapping
	public ResponseEntity<Page<BookResponseDto>> getAllBooks(Pageable pageable) {
		return ResponseEntity.ok(bookService.getAllBooks(pageable));
	}

	/**
	 * Retrieves a specific book by its ID.
	 *
	 * @param id the book ID
	 * @return the book response DTO
	 */
	@GetMapping("/{id}")
	public ResponseEntity<BookResponseDto> getBookById(@PathVariable Long id) {
		return ResponseEntity.ok(bookService.getBookById(id));
	}

	/**
	 * Creates a new adventure book.
	 *
	 * @param requestDto the request DTO containing new book data
	 * @return the created book response DTO
	 */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<BookResponseDto> createBook(@RequestBody CreateBookRequestDto requestDto) {
		return ResponseEntity.ok(bookService.createBook(requestDto));
	}

	/**
	 * Publishes an adventure book by its ID.
	 *
	 * @param id the book ID
	 * @return the updated book response DTO
	 */
	@PatchMapping("/{id}/publish")
	public ResponseEntity<BookResponseDto> publishBook(@PathVariable Long id) {
		return ResponseEntity.ok(bookService.setPublishBook(id, true));
	}

	/**
	 * Unpublishes an adventure book by its ID.
	 *
	 * @param id the book ID
	 * @return the updated book response DTO
	 */
	@PatchMapping("/{id}/unpublish")
	public ResponseEntity<BookResponseDto> unpublishBook(@PathVariable Long id) {
		return ResponseEntity.ok(bookService.setPublishBook(id, false));
	}

	/**
	 * Updates an existing adventure book by its ID.
	 *
	 * @param id the book ID
	 * @param requestDto the request DTO containing updated book data
	 * @return the updated book response DTO
	 */
	@PutMapping("/{id}")
	public ResponseEntity<BookResponseDto> updateBook(@PathVariable Long id, @RequestBody CreateBookRequestDto requestDto) {
		return ResponseEntity.ok(bookService.updateBook(id, requestDto));
	}
}