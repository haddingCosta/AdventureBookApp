package com.adventure.book.service;

import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.requests.CreateChoiceRequestDto;
import com.adventure.book.dto.requests.CreateSectionRequestDto;
import com.adventure.book.dto.responses.SectionResponseDto;
import com.adventure.book.mapper.SectionMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.SectionOptionRepository;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SectionService {

	private final BookRepository bookRepository;
	private final BookSectionRepository sectionRepository;
	private final SectionOptionRepository optionRepository;
	private final SectionMapper sectionMapper;
	private final BookPublicationPolicy publicationPolicy;

	public Page<BookSectionDto> findSections(UUID bookId, Pageable pageable) {
		getBookOrThrow(bookId);
		return sectionRepository.findByBookIdOrderByNumberAsc(bookId, pageable).map(sectionMapper::toSectionDto);
	}

	@Transactional
	public SectionResponseDto addSection(UUID bookId, CreateSectionRequestDto request) {
		BookEntity book = getBookOrThrow(bookId);
		BookSectionEntity savedSection = sectionRepository.save(sectionMapper.toSectionEntity(request, book));
		publicationPolicy.unpublishOnContentChange(book);
		return sectionMapper.toSectionResponseDto(savedSection);
	}

	@Transactional
	public SectionResponseDto addOption(UUID bookId, UUID sectionId, CreateChoiceRequestDto request) {
		BookSectionEntity section = getSectionInBookOrThrow(bookId, sectionId);
		BookSectionEntity nextSection = resolveTargetSection(bookId, request.nextSectionId());

		SectionOptionEntity savedOption = optionRepository.save(
			sectionMapper.toOptionEntity(request, section, nextSection)
		);
		section.getOptions().add(savedOption);
		publicationPolicy.unpublishOnContentChange(section.getBook());
		return sectionMapper.toSectionResponseDto(section);
	}

	private BookEntity getBookOrThrow(UUID bookId) {
		return bookRepository.findById(bookId)
			.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));
	}

	private BookSectionEntity getSectionInBookOrThrow(UUID bookId, UUID sectionId) {
		BookSectionEntity section = sectionRepository.findWithOptionsById(sectionId)
			.orElseThrow(() -> new NoSuchElementException("Section not found: " + sectionId));

		if (!section.getBook().getId().equals(bookId)) {
			throw new IllegalArgumentException("Section does not belong to the specified book.");
		}
		return section;
	}

	private BookSectionEntity resolveTargetSection(UUID bookId, UUID nextSectionId) {
		if (nextSectionId == null) {
			return null;
		}
		return sectionRepository.findById(nextSectionId)
			.filter(target -> target.getBook().getId().equals(bookId))
			.orElseThrow(() -> new IllegalArgumentException("Invalid nextSectionId: " + nextSectionId));
	}
}