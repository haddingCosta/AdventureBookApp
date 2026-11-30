package com.adventure.book.controller;

import com.adventure.book.dto.MakeChoiceRequestDto;
import com.adventure.book.dto.PlaySectionResponseDto;
import com.adventure.book.service.AdventureGameplayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/**
 * REST endpoints for playing an interactive adventure book.
 */
@RestController
@RequestMapping("/api/books/{bookId}/play")
@RequiredArgsConstructor
public class AdventureGameplayController {

	private final AdventureGameplayService gameplayService;

	/**
	 * Starts or resumes an adventure playthrough for the current user.
	 */
	@PostMapping("/start")
	public ResponseEntity<PlaySectionResponseDto> startOrResume(
		@PathVariable Long bookId,
		Principal principal,
		Authentication authentication
	) {
		String identifier = resolveIdentifier(principal, authentication);
		return ResponseEntity.ok(gameplayService.startOrResumeAdventure(bookId, identifier));
	}

	/**
	 * Submits a player choice to advance through the adventure.
	 */
	@PostMapping("/choose")
	public ResponseEntity<PlaySectionResponseDto> choose(
		@PathVariable Long bookId,
		@Valid @RequestBody MakeChoiceRequestDto request,
		Principal principal,
		Authentication authentication
	) {
		String identifier = resolveIdentifier(principal, authentication);
		return ResponseEntity.ok(gameplayService.makeChoice(bookId, identifier, request));
	}

	/**
	 * Restarts the adventure from the beginning.
	 */
	@PostMapping("/restart")
	public ResponseEntity<PlaySectionResponseDto> restart(
		@PathVariable Long bookId,
		Principal principal,
		Authentication authentication
	) {
		String identifier = resolveIdentifier(principal, authentication);
		return ResponseEntity.ok(gameplayService.restartAdventure(bookId, identifier));
	}

	/**
	 * Resolves the authenticated principal identifier.
	 */
	private String resolveIdentifier(Principal principal, Authentication authentication) {
		if (authentication != null && authentication.isAuthenticated()
			&& !"anonymousUser".equals(authentication.getName())
			&& authentication.getName() != null) {
			return authentication.getName();
		}
		if (principal != null && principal.getName() != null) {
			return principal.getName();
		}
		return "default-adventurer";
	}

	/**
	 * Explicitly saves/confirms the current adventure progress for the user.
	 */
	@PostMapping("/save")
	public ResponseEntity<PlaySectionResponseDto> save(
		@PathVariable Long bookId,
		Principal principal,
		Authentication authentication
	) {
		String identifier = resolveIdentifier(principal, authentication);
		return ResponseEntity.ok(gameplayService.startOrResumeAdventure(bookId, identifier));
	}


}