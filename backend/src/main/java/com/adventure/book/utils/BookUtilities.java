package com.adventure.book.utils;

import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionChoiceEntity;
import com.adventure.book.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class BookUtilities {

	private final BookRepository bookRepository;

	/**
	 * Ensures the bidirectional relationship (Book -> Sections) is correctly associated
	 * @param bookEntity
	 * @return the persisted Adventure book entity
	 */
	@Transactional
	public BookEntity saveBook(BookEntity bookEntity) {

		if (bookEntity.getSections() != null) {
			for (BookSectionEntity section : bookEntity.getSections()) {
				section.setBook(bookEntity);

				// Ensure the bidirectional relationship for choices is correctly associated if present
				if (section.getChoices() != null) {
					for (SectionChoiceEntity choice : section.getChoices()) {
						choice.setSection(section);
					}
				}
			}
		}

		return bookRepository.save(bookEntity);
	}



}
