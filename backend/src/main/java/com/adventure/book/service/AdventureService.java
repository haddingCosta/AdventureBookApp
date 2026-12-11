package com.adventure.book.service;

import com.adventure.book.dto.AdventureImportDto;
import com.adventure.book.dto.requests.CreateBookRequestDto;
import com.adventure.book.dto.responses.BookResponseDto;
import com.adventure.book.mapper.BookMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles importing complete adventure book definitions and enforcing structural validity.
 */
@Service
@RequiredArgsConstructor
public class AdventureService {

	private static final int DEFAULT_INITIAL_HEALTH = 10;

	private final BookRepository bookRepository;
	private final BookSectionRepository sectionRepository;
	private final BookMapper bookMapper;
	private final BookStructureValidator bookStructureValidator;

	/**
	 * Imports a book and its sections, persists them with published=false,
	 * and validates that the resulting structure satisfies all domain rules.
	 */
	@Transactional
	public BookResponseDto importAdventure(AdventureImportDto request) {
		Integer health = request.initialHealth() != null ? request.initialHealth() : DEFAULT_INITIAL_HEALTH;
		BookEntity book = bookMapper.toEntity(new CreateBookRequestDto(
			request.title(),
			request.level(),
			request.author(),
			health
		));
		// Imported books start unpublished until explicitly published by an administrator.
		book.setPublished(false);
		BookEntity savedBook = bookRepository.save(book);

		List<BookSectionEntity> savedSections = List.of();
		if (request.sections() != null && !request.sections().isEmpty()) {
			List<BookSectionEntity> sections = request.sections().stream().map(dto -> {
				BookSectionEntity section = new BookSectionEntity();
				section.setBook(savedBook);
				section.setNumber(dto.getNumber());
				section.setText(dto.getText());
				section.setType(dto.getType());
				return section;
			}).toList();
			savedSections = sectionRepository.saveAll(sections);
			savedBook.getSections().addAll(savedSections);
		}

		List<SectionOptionEntity> options = savedSections.stream()
			.flatMap(section -> section.getOptions() != null ? section.getOptions().stream() : Stream.empty())
			.toList();
		bookStructureValidator.validate(savedBook, savedSections, options);

		return bookMapper.toResponseDto(savedBook);
	}
}