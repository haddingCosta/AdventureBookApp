package com.adventure.book.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.adventure.book.dto.requests.UpdateSectionRequestDto;
import com.adventure.book.dto.responses.SectionResponseDto;
import com.adventure.book.exception.DuplicateResourceException;
import com.adventure.book.mapper.SectionMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.SectionOptionRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SectionServiceUpdateTest {

	@Mock
	private BookRepository bookRepository;

	@Mock
	private BookSectionRepository sectionRepository;

	@Mock
	private SectionOptionRepository optionRepository;

	@Mock
	private SectionMapper sectionMapper;

	@Mock
	private BookPublicationPolicy publicationPolicy;

	@InjectMocks
	private SectionService sectionService;

	@Test
	void updateSection_shouldUpdateNumberAndText_whenValid() {
		UUID bookId = UUID.randomUUID();
		UUID sectionId = UUID.randomUUID();

		BookEntity book = new BookEntity();
		book.setId(bookId);

		BookSectionEntity existing = new BookSectionEntity();
		existing.setId(sectionId);
		existing.setBook(book);
		existing.setNumber(1);
		existing.setText("Texto antigo");

		BookSectionEntity mappedSection = new BookSectionEntity();
		mappedSection.setId(sectionId);
		mappedSection.setBook(book);
		mappedSection.setNumber(2);
		mappedSection.setText("Texto atualizado");

		UpdateSectionRequestDto request = new UpdateSectionRequestDto(2, "Texto atualizado", "NORMAL");
		SectionResponseDto expectedResponse = new SectionResponseDto(
			sectionId, bookId, 2, "Texto atualizado", "NORMAL", List.of()
		);

		when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
		when(sectionRepository.findWithOptionsById(sectionId)).thenReturn(Optional.of(existing));
		when(sectionRepository.existsByBookIdAndNumberAndIdNot(bookId, 2, sectionId)).thenReturn(false);
		when(sectionMapper.toSectionEntity(request, existing)).thenReturn(mappedSection);
		when(sectionRepository.save(mappedSection)).thenReturn(mappedSection);
		when(sectionMapper.toSectionResponseDto(mappedSection)).thenReturn(expectedResponse);

		SectionResponseDto result = sectionService.updateSection(bookId, sectionId, request);

		assertEquals(expectedResponse, result);
		verify(publicationPolicy).unpublishOnContentChange(book);
		verify(sectionRepository).save(mappedSection);
	}

	@Test
	void updateSection_shouldThrowNoSuchElement_whenBookNotFound() {
		UUID bookId = UUID.randomUUID();
		UUID sectionId = UUID.randomUUID();
		UpdateSectionRequestDto request = new UpdateSectionRequestDto(2, "Texto atualizado", "NORMAL");

		when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

		assertThrows(NoSuchElementException.class,
			() -> sectionService.updateSection(bookId, sectionId, request));

		verify(sectionRepository, never()).save(any());
		verify(publicationPolicy, never()).unpublishOnContentChange(any());
	}

	@Test
	void updateSection_shouldThrowIllegalArgument_whenSectionBelongsToDifferentBook() {
		UUID bookId = UUID.randomUUID();
		UUID otherBookId = UUID.randomUUID();
		UUID sectionId = UUID.randomUUID();

		BookEntity book = new BookEntity();
		book.setId(bookId);

		BookEntity otherBook = new BookEntity();
		otherBook.setId(otherBookId);

		BookSectionEntity sectionInOtherBook = new BookSectionEntity();
		sectionInOtherBook.setId(sectionId);
		sectionInOtherBook.setBook(otherBook);
		sectionInOtherBook.setNumber(1);

		UpdateSectionRequestDto request = new UpdateSectionRequestDto(2, "Texto atualizado", "NORMAL");

		when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
		when(sectionRepository.findWithOptionsById(sectionId)).thenReturn(Optional.of(sectionInOtherBook));

		assertThrows(IllegalArgumentException.class,
			() -> sectionService.updateSection(bookId, sectionId, request));

		verify(sectionRepository, never()).save(any());
		verify(publicationPolicy, never()).unpublishOnContentChange(any());
	}

	@Test
	void updateSection_shouldThrowDuplicateResource_whenTargetNumberAlreadyExistsInBook() {
		UUID bookId = UUID.randomUUID();
		UUID sectionId = UUID.randomUUID();

		BookEntity book = new BookEntity();
		book.setId(bookId);

		BookSectionEntity existing = new BookSectionEntity();
		existing.setId(sectionId);
		existing.setBook(book);
		existing.setNumber(1);
		existing.setText("Texto antigo");

		UpdateSectionRequestDto request = new UpdateSectionRequestDto(3, "Texto atualizado", "NORMAL");

		when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
		when(sectionRepository.findWithOptionsById(sectionId)).thenReturn(Optional.of(existing));
		when(sectionRepository.existsByBookIdAndNumberAndIdNot(bookId, 3, sectionId)).thenReturn(true);

		assertThrows(DuplicateResourceException.class,
			() -> sectionService.updateSection(bookId, sectionId, request));

		verify(sectionRepository, never()).save(any());
		verify(publicationPolicy, never()).unpublishOnContentChange(any());
	}
}