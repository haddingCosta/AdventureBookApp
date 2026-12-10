package com.adventure.book.controller;

import com.adventure.book.dto.responses.ScoreResponseDto;
import com.adventure.book.service.ScoreService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes endpoints to query and update cumulative user playthrough scores.
 */
@RestController
@RequestMapping("/api/scores")
@RequiredArgsConstructor
public class ScoreController {

	private final ScoreService scoreService;

	/**
	 * Retrieves the score summary for a user.
	 */
	@GetMapping("/users/{userId}")
	public ScoreResponseDto findByUserId(@PathVariable UUID userId) {
		return scoreService.findByUserId(userId);
	}

	/**
	 * Records a victory outcome for the specified user.
	 */
	@PostMapping("/users/{userId}/victory")
	public ScoreResponseDto recordVictory(@PathVariable UUID userId) {
		return scoreService.recordVictory(userId);
	}

	/**
	 * Records a defeat outcome for the specified user.
	 */
	@PostMapping("/users/{userId}/death")
	public ScoreResponseDto recordDeath(@PathVariable UUID userId) {
		return scoreService.recordDeath(userId);
	}
}
