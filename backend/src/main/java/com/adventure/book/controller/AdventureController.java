package com.adventure.book.controller;

import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.service.AdventureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for handling adventure gameplay and user progress using DTO records.
 */
@RestController
@RequestMapping("/api/adventure")
public class AdventureController {

	private final AdventureService adventureService;

	/**
	 * Constructs the AdventureController with the required AdventureService.
	 *
	 * @param adventureService the adventure service
	 */
	public AdventureController(AdventureService adventureService) {
		this.adventureService = adventureService;
	}

	/**
	 * Retrieves a specific book section by book ID and section number.
	 *
	 * @param bookId the book ID
	 * @param sectionNumber the section number
	 * @return the book section DTO with choices
	 */
	@GetMapping("/books/{bookId}/sections/{sectionNumber}")
	public ResponseEntity<BookSectionDto> getSection(
		@PathVariable Long bookId,
		@PathVariable Integer sectionNumber) {
		return ResponseEntity.ok(adventureService.getSection(bookId, sectionNumber));
	}

	/**
	 * Retrieves the current adventure progress for a user and a book.
	 *
	 * @param userId the user ID
	 * @param bookId the book ID
	 * @return the user progress DTO
	 */
	@GetMapping("/progress")
	public ResponseEntity<UserProgressDto> getUserProgress(
		@RequestParam Long userId,
		@RequestParam Long bookId) {
		return ResponseEntity.ok(adventureService.getUserProgress(userId, bookId));
	}

	/**
	 * Updates the user's progress to a new section.
	 *
	 * @param userId the user ID
	 * @param bookId the book ID
	 * @param newSectionId the target section ID
	 * @return the updated user progress DTO
	 */
	@PutMapping("/progress")
	public ResponseEntity<UserProgressDto> updateProgress(
		@RequestParam Long userId,
		@RequestParam Long bookId,
		@RequestParam Long newSectionId) {
		return ResponseEntity.ok(adventureService.updateProgress(userId, bookId, newSectionId));
	}
}