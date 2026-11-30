package com.adventure.book.service;

import com.adventure.book.exception.*;
import com.adventure.book.mapper.BookMapper;
import com.adventure.book.model.*;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.utils.BookUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BookServiceValidationTest {

	@Mock private BookRepository bookRepository;
	@Mock private BookUtilities bookUtils;
	@Mock private BookMapper bookMapper;

	@InjectMocks
	private BookService bookService;

	private BookEntity validBook;

	@BeforeEach
	void setUp() {
		validBook = new BookEntity("Valid Quest", "Desc", "Author", true);

		BookSectionEntity s1 = new BookSectionEntity();
		s1.setSectionNumber(1);
		s1.setType("BEGIN");
		s1.setContent("Start");
		SectionChoiceEntity c1 = new SectionChoiceEntity();
		c1.setChoiceText("Go end");
		c1.setNextSectionNumber(2);
		s1.addChoice(c1);

		BookSectionEntity s2 = new BookSectionEntity();
		s2.setSectionNumber(2);
		s2.setType("END");
		s2.setContent("Finish");

		validBook.addSection(s1);
		validBook.addSection(s2);
	}

	@Test
	void validateBook_ValidStructure_DoesNotThrow() {
		assertDoesNotThrow(() -> bookService.validateBook(validBook));
	}

	@Test
	void validateBook_MissingBegin_ThrowsException() {
		validBook.getSections().get(0).setType("NODE");
		assertThrows(MissingBeginSectionException.class, () -> bookService.validateBook(validBook));
	}

	@Test
	void validateBook_MultipleBegins_ThrowsException() {
		validBook.getSections().get(1).setType("BEGIN");
		assertThrows(MissingBeginSectionException.class, () -> bookService.validateBook(validBook));
	}

	@Test
	void validateBook_MissingEnd_ThrowsException() {
		validBook.getSections().get(1).setType("NODE");
		assertThrows(MissingEndSectionException.class, () -> bookService.validateBook(validBook));
	}

	@Test
	void validateBook_InvalidNextSectionId_ThrowsException() {
		validBook.getSections().get(0).getChoices().get(0).setNextSectionNumber(999);
		assertThrows(InvalidTargetSectionException.class, () -> bookService.validateBook(validBook));
	}

	@Test
	void validateBook_NonEndingSectionWithoutOptions_ThrowsException() {
		validBook.getSections().get(0).getChoices().clear();
		assertThrows(SectionWithoutChoicesException.class, () -> bookService.validateBook(validBook));
	}
}