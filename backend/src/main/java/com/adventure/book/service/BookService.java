package com.adventure.book.service;

import com.adventure.book.dto.BookResponseDto;
import com.adventure.book.dto.CreateBookRequestDto;
import com.adventure.book.exception.GenericNotFoundException;
import com.adventure.book.exception.InvalidAdventureStructureException;
import com.adventure.book.exception.InvalidTargetSectionException;
import com.adventure.book.exception.MissingBeginSectionException;
import com.adventure.book.exception.MissingEndSectionException;
import com.adventure.book.exception.SectionWithoutChoicesException;
import com.adventure.book.mapper.BookMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionChoiceEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.utils.BookUtilities;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookService {

	private final BookRepository bookRepository;
	private final BookUtilities bookUtils;
	private final BookMapper bookMapper;

	@Transactional(readOnly = true)
	public Page<BookResponseDto> getPublishedBooks(Pageable pageable) {
		return bookRepository.findByIsPublishedTrue(pageable)
			.map(bookMapper::toDto);
	}

	@Transactional(readOnly = true)
	public Page<BookResponseDto> getAllBooks(Pageable pageable) {
		return bookRepository.findAll(pageable)
			.map(bookMapper::toDto);
	}

	@Transactional(readOnly = true)
	public BookResponseDto getBookById(Long id) {
		BookEntity bookEntity = bookRepository.findById(id)
			.orElseThrow(() -> new GenericNotFoundException("book", String.valueOf(id)));
		return bookMapper.toDto(bookEntity);
	}

	@Transactional
	public BookResponseDto setPublishBook(Long id, final boolean isPublished) {
		BookEntity bookEntity = bookRepository.findById(id)
			.orElseThrow(() -> new GenericNotFoundException("book", String.valueOf(id)));

		log.info("Setting published = {} in book {}", isPublished, bookEntity.getId());
		bookEntity.setIsPublished(isPublished);
		return bookMapper.toDto(bookRepository.save(bookEntity));
	}

	/**
	 * Creates a new adventure book.
	 *
	 * @param requestDto the request DTO containing new book data
	 * @return the created book response DTO
	 */
	@Transactional
	public BookResponseDto createBook(CreateBookRequestDto requestDto) {
		BookEntity bookEntity = bookMapper.toEntity(requestDto);

		validateBook(bookEntity);
		BookEntity saved = bookUtils.saveBook(bookEntity);
		return bookMapper.toDto(saved);
	}



	/**
	 * Updates an existing book and synchronizes its sections and choices.
	 *
	 * @param id the book ID
	 * @param requestDto the update request DTO containing new sections and choices
	 * @return the updated book response DTO
	 */
	@Transactional
	public BookResponseDto updateBook(Long id, CreateBookRequestDto requestDto) {
		// 1. Fetch the existing book from the database
		BookEntity book = bookRepository.findById(id)
			.orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

		// 2. Update basic book details
		book.setTitle(requestDto.title());
		book.setDescription(requestDto.description());
		book.setAuthor(requestDto.author());
		if (requestDto.isPublished() != null) {
			book.setIsPublished(requestDto.isPublished());
		}

		// 3. Clear existing sections to leverage orphanRemoval = true
		book.getSections().clear();
		bookRepository.flush(); // Flushes the delete operations to prevent unique/foreign key conflicts

		// 4. Add the new sections and establish bidirectional relationships properly
		if (requestDto.sections() != null) {
			requestDto.sections().forEach(secDto -> {
				BookSectionEntity section = new BookSectionEntity();
				section.setSectionNumber(secDto.sectionNumber());
				section.setType(secDto.type());
				section.setContent(secDto.content());

				if (secDto.options() != null) {
					secDto.options().forEach(optDto -> {
						SectionChoiceEntity choice = new SectionChoiceEntity();
						choice.setChoiceText(optDto.text());
						choice.setNextSectionNumber(optDto.gotoId());
						choice.setConsequenceType(optDto.consequenceType());
						choice.setConsequenceValue(optDto.consequenceValue());
						section.addChoice(choice);
					});
				}

				// This method sets section.setBook(this) and adds it to the list safely
				book.addSection(section);
			});
		}

		// 5. Save and flush the updated aggregate root
		BookEntity updatedBook = bookRepository.save(book);

		// 6. Return the mapped response DTO
		return bookMapper.toDto(updatedBook);
	}

	/**
	 * Validates the structure of the adventure book based on official rules:
	 * - Must have exactly one BEGIN section.
	 * - Must have at least one END section.
	 * - Non-ending sections must contain choices.
	 * - All choice target references must point to existing sections.
	 */
	public void validateBook(BookEntity book) {
		if (book.getSections() == null || book.getSections().isEmpty()) {
			throw new MissingBeginSectionException();
		}

		// 1. Check for exactly one beginning section
		long beginCount = book.getSections().stream()
			.filter(s -> "BEGIN".equalsIgnoreCase(s.getType()))
			.count();

		if (beginCount != 1) {
			throw new MissingBeginSectionException();
		}

		// 2. Check for at least one ending section
		boolean hasEnd = book.getSections().stream()
			.anyMatch(s -> "END".equalsIgnoreCase(s.getType()));

		if (!hasEnd) {
			throw new MissingEndSectionException();
		}

		// Collect all valid section numbers and validate that no section has empty content
		Set<Integer> sectionNumbers = new HashSet<>();
		for (BookSectionEntity section : book.getSections()) {
			if (section.getContent() == null || section.getContent().isBlank()) {
				throw new InvalidAdventureStructureException("Section " + section.getSectionNumber() + " cannot have empty content.");
			}
			sectionNumbers.add(section.getSectionNumber());
		}

		// 3. Validate options and target references
		for (BookSectionEntity section : book.getSections()) {
			boolean isEnd = "END".equalsIgnoreCase(section.getType());

			if (!isEnd) {
				if (section.getChoices() == null || section.getChoices().isEmpty()) {
					throw new SectionWithoutChoicesException(section.getSectionNumber());
				}
			}

			if (section.getChoices() != null) {
				for (SectionChoiceEntity choice : section.getChoices()) {
					if (!sectionNumbers.contains(choice.getNextSectionNumber())) {
						throw new InvalidTargetSectionException(choice.getNextSectionNumber());
					}
				}
			}
		}
	}

}