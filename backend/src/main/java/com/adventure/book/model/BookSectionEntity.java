package com.adventure.book.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a single narrative node or scene belonging to a book.
 */
@Entity
@Table(name = "sections")
@Getter
@Setter
@NoArgsConstructor
public class BookSectionEntity extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
		name = "book_id",
		nullable = false,
		foreignKey = @ForeignKey(name = "fk_sections_book")
	)
	private BookEntity book;

	@Column(nullable = false)
	private Integer number;

	@Column(nullable = false)
	private String text;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private SectionType type;

	@OneToMany(mappedBy = "section", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<SectionOptionEntity> options = new ArrayList<>();
}