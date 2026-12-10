package com.adventure.book.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "scores")
@Getter
@Setter
@NoArgsConstructor
public class ScoreEntity extends BaseEntity {

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
		name = "user_id",
		nullable = false,
		unique = true,
		foreignKey = @ForeignKey(name = "fk_scores_user")
	)
	private UserEntity user;

	@Column(name = "books_played", nullable = false)
	private Integer booksPlayed = 0;

	@Column(nullable = false)
	private Integer victories = 0;

	@Column(nullable = false)
	private Integer deaths = 0;
}