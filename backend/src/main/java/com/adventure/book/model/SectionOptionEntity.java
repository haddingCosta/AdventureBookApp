package com.adventure.book.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a navigation or action option available within a book section.
 */
@Entity
@Table(name = "section_options")
@Getter
@Setter
public class SectionOptionEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "section_id", nullable = false)
	private BookSectionEntity section;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "next_section_id")
	private BookSectionEntity nextSection;

	private String description;

	@OneToMany(mappedBy = "option", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ConsequenceEntity> consequences = new ArrayList<>();
}