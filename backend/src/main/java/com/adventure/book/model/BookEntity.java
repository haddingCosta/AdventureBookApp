package com.adventure.book.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
public class BookEntity extends BaseEntity {

	@NotBlank(message = "Book title must not be blank")
	@Column(nullable = false)
	private String title;

	@NotNull(message = "Book level must not be null")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private BookLevel level;

	@NotBlank(message = "Book author must not be blank")
	@Column(nullable = false)
	private String author;

	@NotNull(message = "Initial health must not be null")
	@Positive(message = "Initial health must be greater than zero")
	@Column(name = "initial_health", nullable = false)
	private Integer initialHealth = 100;

	@Valid
	@OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("number ASC")
	private List<BookSectionEntity> sections = new ArrayList<>();

	@NotNull(message = "Published flag must not be null")
	@Column(nullable = false)
	private Boolean published = false;
}