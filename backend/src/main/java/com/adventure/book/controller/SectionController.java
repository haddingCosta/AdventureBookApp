package com.adventure.book.controller;

import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.requests.CreateChoiceRequestDto;
import com.adventure.book.dto.requests.CreateSectionRequestDto;
import com.adventure.book.dto.requests.UpdateSectionRequestDto;
import com.adventure.book.dto.responses.SectionResponseDto;
import com.adventure.book.service.SectionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books/{bookId}/sections")
@RequiredArgsConstructor
@Validated
public class SectionController {

	private final SectionService sectionService;

	@GetMapping
	public Page<BookSectionDto> findAll(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		Pageable pageable
	) {
		return sectionService.findSections(bookId, pageable);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	public SectionResponseDto create(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@Valid @RequestBody CreateSectionRequestDto request
	) {
		return sectionService.addSection(bookId, request);
	}

	@GetMapping("/{sectionId}")
	public BookSectionDto getSection(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@NotNull(message = "Section ID must not be null")
		@PathVariable UUID sectionId
	) {
		return sectionService.getSectionInsideBook(bookId, sectionId);
	}

	@GetMapping("/number/{number}")
	public BookSectionDto getSectionByNumber(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@NotNull(message = "Number must not be null")
		@PathVariable int number
	) {
		return sectionService.getSectionInsideBook(bookId, number);
	}

	@PutMapping("/{sectionId}")
	@PreAuthorize("hasRole('ADMIN')")
	public SectionResponseDto updateSection(
		@NotNull(message = "Book ID must not be null")
		@PathVariable UUID bookId,
		@NotNull(message = "Section ID must not be null")
		@PathVariable UUID sectionId,
		@Valid @RequestBody UpdateSectionRequestDto request
	) {
		return sectionService.updateSection(bookId, sectionId, request);
	}
}
