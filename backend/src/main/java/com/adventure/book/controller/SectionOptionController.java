package com.adventure.book.controller;

import com.adventure.book.dto.SectionOptionDto;
import com.adventure.book.dto.requests.UpdateOptionRequestDto;
import com.adventure.book.service.SectionOptionService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes endpoints to update and remove options within a book section.
 */
@RestController
@RequestMapping("/api/books/{bookId}/options")
@RequiredArgsConstructor
public class SectionOptionController {

	private final SectionOptionService optionService;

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
	 * Deletes an existing section option belonging to the specified book.
	 */
	@DeleteMapping("/{optionId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID bookId, @PathVariable UUID optionId) {
		optionService.delete(bookId, optionId);
	}
}
