package com.adventure.book.controller;

import com.adventure.book.dto.ConsequenceDto;
import com.adventure.book.dto.requests.CreateConsequenceRequestDto;
import com.adventure.book.service.ConsequenceService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes endpoints to manage consequences attached to section options.
 */
@RestController
@RequestMapping("/api/options/{optionId}/consequences")
@RequiredArgsConstructor
public class ConsequenceController {

	private final ConsequenceService consequenceService;

	/**
	 * Lists all consequences defined for the given section option.
	 */
	@GetMapping
	public List<ConsequenceDto> findByOptionId(@PathVariable UUID optionId) {
		return consequenceService.findByOptionId(optionId);
	}

	/**
	 * Creates a new consequence under the specified section option.
	 */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ConsequenceDto create(
		@PathVariable UUID optionId,
		@Valid @RequestBody CreateConsequenceRequestDto request
	) {
		return consequenceService.create(optionId, request);
	}

	/**
	 * Deletes a consequence by its identifier.
	 */
	@DeleteMapping("/{consequenceId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID optionId, @PathVariable UUID consequenceId) {
		consequenceService.delete(consequenceId);
	}
}
