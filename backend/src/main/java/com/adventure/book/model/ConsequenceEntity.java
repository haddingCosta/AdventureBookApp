package com.adventure.book.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "consequences")
@Getter
@Setter
@NoArgsConstructor
public class ConsequenceEntity extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
		name = "option_id",
		nullable = false,
		foreignKey = @ForeignKey(name = "fk_consequences_option")
	)
	private SectionOptionEntity option;

	@Column(nullable = false)
	private String text;

	@Column(nullable = false)
	private String value;

	@Column(nullable = false)
	private String type;
}