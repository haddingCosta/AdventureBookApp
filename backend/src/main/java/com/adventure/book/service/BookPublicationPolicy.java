package com.adventure.book.service;

import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Enforces book publication state changes whenever narrative content or options change.
 */
@Component
@RequiredArgsConstructor
public class BookPublicationPolicy {

	private final BookRepository bookRepository;

	/**
	 * Unpublishes the given book and persists it if it is currently published.
	 */
	public void unpublishOnContentChange(BookEntity book) {
		// Skip persistence when the book is null or already unpublished.
		if (book != null && Boolean.TRUE.equals(book.getPublished())) {
			book.setPublished(false);
			bookRepository.save(book);
		}
	}

	/**
	 * Resolves the owning book from a section and applies publication invalidation.
	 */
	public void unpublishOnContentChange(BookSectionEntity section) {
		BookEntity book = section != null ? section.getBook() : null;
		unpublishOnContentChange(book);
	}

	/**
	 * Resolves the owning book from an option and applies publication invalidation.
	 */
	public void unpublishOnContentChange(SectionOptionEntity option) {
		BookSectionEntity section = option != null ? option.getSection() : null;
		unpublishOnContentChange(section);
	}
}