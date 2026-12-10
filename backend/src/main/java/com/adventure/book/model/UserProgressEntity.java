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
@Table(name = "progress")
@Getter
@Setter
@NoArgsConstructor
public class UserProgressEntity extends BaseEntity {

	@Column(nullable = false)
	private Integer health;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
		name = "user_id",
		nullable = false,
		foreignKey = @ForeignKey(name = "fk_progress_user")
	)
	private UserEntity user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
		name = "book_id",
		nullable = false,
		foreignKey = @ForeignKey(name = "fk_progress_book")
	)
	private BookEntity book;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
		name = "section_id",
		nullable = false,
		foreignKey = @ForeignKey(name = "fk_progress_section")
	)
	private BookSectionEntity section;
}