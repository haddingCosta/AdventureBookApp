package com.adventure.book.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a gameplay consequence attached to a section option.
 */
@Entity
@Table(name = "consequences")
@Getter
@Setter
public class ConsequenceEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "option_id", nullable = false)
	private SectionOptionEntity option;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ConsequenceType type;

	@Column(name = "value", nullable = false)
	private String value;

	private String text;
}