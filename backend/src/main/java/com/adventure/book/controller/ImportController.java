package com.adventure.book.controller;

import com.adventure.book.dto.BookResponseDto;
import com.adventure.book.service.AdventureService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class ImportController {

	private final AdventureService adventureService;

	/**
	 * Handles the upload of an adventure JSON file.
	 * Acts purely as an HTTP adapter delegating execution to the service layer.
	 *
	 * @param file The uploaded multipart file containing adventure data
	 * @return ResponseEntity with the Book imported
	 */
	@PostMapping(value = "/adventure", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<BookResponseDto> importAdventure(@RequestParam("file") MultipartFile file) {
		BookResponseDto responseDto = adventureService.importAdventure(file);
		return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
	}
}