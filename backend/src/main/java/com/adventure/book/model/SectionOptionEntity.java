package com.adventure.book.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

@Entity
@Table(name = "section_options")
@Getter
@Setter
@NoArgsConstructor
public class SectionOptionEntity extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
		name = "section_id",
		nullable = false,
		foreignKey = @ForeignKey(name = "fk_section_options_section")
	)
	private BookSectionEntity section;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(
		name = "next_section_id",
		foreignKey = @ForeignKey(name = "fk_section_options_next_section")
	)
	private BookSectionEntity nextSection;

	@Column(nullable = false)
	private String description;

	@Column(nullable = false)
	private String type;

	@OneToMany(mappedBy = "option", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ConsequenceEntity> consequences = new ArrayList<>();
}