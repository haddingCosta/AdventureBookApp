package com.adventure.book.controller;

import com.adventure.book.dto.AdventureImportDto;
import com.adventure.book.dto.responses.BookResponseDto;
import com.adventure.book.service.AdventureService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/adventures")
@Validated
public class ImportController {

	private final AdventureService adventureService;

	@PostMapping("/import")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	public BookResponseDto importAdventure(
		@Valid @RequestBody AdventureImportDto request,
		HttpServletResponse response
	) {
		BookResponseDto imported = adventureService.importAdventure(request);

		response.setHeader(ControllerConstants.HEADER_CREATED_ID, String.valueOf(imported.id()));
		return imported;
	}
}