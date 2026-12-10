package com.adventure.book.controller;

import com.adventure.book.dto.requests.MakeChoiceRequestDto;
import com.adventure.book.dto.responses.PlaySectionResponseDto;
import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.service.AdventureGameplayService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/play")
@Validated
public class GameplayController {

	private final AdventureGameplayService gameplayService;

	@PostMapping("/{bookId}/start")
	@ResponseStatus(HttpStatus.CREATED)
	public PlaySectionResponseDto startAdventure(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		return gameplayService.startAdventure(bookId);
	}

	@GetMapping("/{bookId}/progress")
	public UserProgressDto getProgress(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId
	) {
		return gameplayService.getProgress(bookId);
	}

	@PostMapping("/{bookId}/choose")
	@ResponseStatus(HttpStatus.CREATED)
	public PlaySectionResponseDto makeChoice(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@Valid @RequestBody MakeChoiceRequestDto request
	) {
		return gameplayService.makeChoice(bookId, request);
	}
}