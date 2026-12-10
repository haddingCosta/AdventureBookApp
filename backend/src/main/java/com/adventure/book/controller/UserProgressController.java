package com.adventure.book.controller;

import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.service.UserProgressService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes endpoints to inspect, start, reset, and advance player progress in a book.
 */
@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class UserProgressController {

	private final UserProgressService progressService;

	/**
	 * Retrieves existing progress for a given user and book.
	 */
	@GetMapping
	public UserProgressDto findByUserAndBook(
		@RequestParam UUID userId,
		@RequestParam UUID bookId
	) {
		return progressService.findByUserAndBook(userId, bookId);
	}

	/**
	 * Starts or resets a playthrough for the specified user and book.
	 */
	@PostMapping("/start")
	public UserProgressDto startOrReset(
		@RequestParam UUID userId,
		@RequestParam UUID bookId
	) {
		return progressService.startOrReset(userId, bookId);
	}

	/**
	 * Advances an active playthrough to the next section with updated health.
	 */
	@PostMapping("/{progressId}/advance")
	public UserProgressDto advanceSection(
		@PathVariable UUID progressId,
		@RequestParam UUID nextSectionId,
		@RequestParam int updatedHealth
	) {
		return progressService.advanceSection(progressId, nextSectionId, updatedHealth);
	}
}
