package com.adventure.book.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing an adventure book.
 */
@Entity
@Table(name = "adventure_books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String title;

	@Column(nullable = true, columnDefinition = "TEXT")
	private String description;

	@Column(name = "author", nullable = false)
	private String author;

	@Column(name = "is_published", nullable = false)
	private Boolean isPublished = false;

	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	@OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@BatchSize(size = 20)
	private List<BookSectionEntity> sections = new ArrayList<>();

	/**
	 * Constructs a book entity.
	 *
	 * @param title the book title
	 * @param description the book description
	 * @param author the author
	 * @param isPublished publication status
	 */
	public BookEntity(String title, String description, String author, Boolean isPublished) {
		this.title = title;
		this.description = description;
		this.author = author;
		this.isPublished = isPublished;
	}

	public void addSection(BookSectionEntity section) {
		if (section != null) {
			this.sections.add(section);
			section.setBook(this);
		}
	}
}