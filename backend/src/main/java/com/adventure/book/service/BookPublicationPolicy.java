package com.adventure.book.service;

import com.adventure.book.model.BookEntity;
import com.adventure.book.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookPublicationPolicy {

	private final BookRepository bookRepository;

	public void unpublishOnContentChange(BookEntity book) {
		if (Boolean.TRUE.equals(book.getPublished())) {
			book.setPublished(false);
			bookRepository.save(book);
		}
	}
}