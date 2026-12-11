package com.adventure.book.controller;

import com.adventure.book.dto.SectionOptionDto;
import com.adventure.book.dto.requests.CreateChoiceRequestDto;
import com.adventure.book.dto.requests.UpdateOptionRequestDto;
import com.adventure.book.dto.responses.SectionResponseDto;
import com.adventure.book.service.SectionOptionService;
import jakarta.validation.Valid;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes endpoints to update and remove options within a book section.
 */
@RestController
@RequestMapping("/api/books/{bookId}sections/{sectionId}/options")
@RequiredArgsConstructor
public class SectionOptionController {

	private final SectionOptionService optionService;
	private final SectionOptionService sectionOptionService;

	/**
	 * Updates an existing section option belonging to the specified book.
	 */
	@PutMapping("/{optionId}")
	public SectionOptionDto update(
		@PathVariable UUID bookId,
		@PathVariable UUID optionId,
		@Valid @RequestBody UpdateOptionRequestDto request
	) {
		return optionService.update(bookId, optionId, request);
	}

	/**
	 *
	 * @param bookId
	 * @param sectionId
	 * @param request
	 * @return
	 */
	@PostMapping("/{sectionId}/options")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	public SectionResponseDto addOption(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@NotNull(message = "Section ID must not be null")
		@PathVariable UUID sectionId,
		@Valid @RequestBody CreateChoiceRequestDto request
	) {
		return sectionOptionService.addOption(bookId, sectionId, request);
	}

	/**
	 * Deletes an existing section option belonging to the specified book.
	 */
	@DeleteMapping("/{optionId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID bookId, @PathVariable UUID optionId) {
		optionService.delete(bookId, optionId);
	}
}
