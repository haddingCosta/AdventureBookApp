package com.adventure.book.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a section within an adventure book.
 */
@Entity
@Table(name = "book_sections")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookSectionEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "book_id", nullable = false)
	private BookEntity book;

	@Column(name = "section_number", nullable = false)
	private Integer sectionNumber;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String content;

	@Column(nullable = false)
	private String type = "NODE"; // e.g., BEGIN, NODE, END

	/**
	 * Choices available from this section.
	 * Uses @BatchSize to prevent the N+1 query problem when loading choices for multiple sections.
	 */
	@OneToMany(mappedBy = "section", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@BatchSize(size = 25)
	private List<SectionChoiceEntity> choices = new ArrayList<>();

	public void addChoice(SectionChoiceEntity choice) {
		choices.add(choice);
		choice.setSection(this);
	}
}