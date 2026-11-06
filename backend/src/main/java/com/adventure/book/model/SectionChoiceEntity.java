package com.adventure.book.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "section_choices")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SectionChoiceEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// A única ligação à secção de origem
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "source_section_id", nullable = false)
	private BookSectionEntity section;

	@Column(name = "choice_text", nullable = false, columnDefinition = "TEXT")
	private String choiceText;

	@Column(name = "next_section_number", nullable = false)
	private Integer nextSectionNumber;

	@Column(name = "consequence_type")
	private String consequenceType;

	@Column(name = "consequence_value")
	private String consequenceValue;
}