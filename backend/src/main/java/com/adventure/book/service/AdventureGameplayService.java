package com.adventure.book.service;

import com.adventure.book.dto.MakeChoiceRequestDto;
import com.adventure.book.dto.PlaySectionResponseDto;
import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.mapper.GameplayMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.ConsequenceEntity;
import com.adventure.book.model.ScoreEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.model.UserEntity;
import com.adventure.book.model.UserProgressEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.ScoreRepository;
import com.adventure.book.repository.SectionOptionRepository;
import com.adventure.book.repository.UserProgressRepository;
import com.adventure.book.repository.UserRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Stream;

import com.adventure.book.security.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orchestrates gameplay sessions, health consequences, death/ending outcomes,
 * persisted player progress, and score updates.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdventureGameplayService {

	private static final int DEFAULT_INITIAL_HEALTH = 10;

	private final CurrentUserProvider currentUserProvider;
	private final BookRepository bookRepository;
	private final BookSectionRepository sectionRepository;
	private final SectionOptionRepository optionRepository;
	private final UserProgressRepository progressRepository;
	private final ScoreRepository scoreRepository;
	private final GameplayMapper gameplayMapper;
	private final BookStructureValidator bookStructureValidator;

	/**
	 * Starts or restarts an adventure for the authenticated user on a published, valid book.
	 */
	@Transactional
	public PlaySectionResponseDto startAdventure(UUID bookId) {
		UserEntity user = currentUserProvider.getCurrentUser();
		BookEntity book = bookRepository.findById(bookId)
			.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		// Players can only start published books that pass structural validation.
		if (!Boolean.TRUE.equals(book.getPublished())) {
			throw new IllegalArgumentException("Book is not published: " + bookId);
		}

		List<BookSectionEntity> sections = sectionRepository
			.findByBookIdOrderByNumberAsc(bookId, Pageable.unpaged())
			.getContent();
		List<SectionOptionEntity> options = sections.stream()
			.flatMap(section -> section.getOptions() != null ? section.getOptions().stream() : Stream.empty())
			.toList();
		bookStructureValidator.validate(book, sections, options);

		BookSectionEntity first = sectionRepository.findByBookIdAndNumber(bookId, 1)
			.orElseThrow(() -> new NoSuchElementException("Beginning section (1) not found for book: " + bookId));
		BookSectionEntity section = sectionRepository.findWithOptionsById(first.getId()).orElse(first);

		int initialHealth = book.getInitialHealth() != null ? book.getInitialHealth() : DEFAULT_INITIAL_HEALTH;

		UserProgressEntity progress = progressRepository.findByUserIdAndBookId(user.getId(), bookId)
			.orElseGet(UserProgressEntity::new);
		progress.setUser(user);
		progress.setBook(book);
		progress.setSection(section);
		progress.setHealth(initialHealth);

		UserProgressEntity saved = progressRepository.save(progress);
		score(user, true);
		return gameplayMapper.toPlaySectionDto(saved, section);
	}

	/**
	 * Retrieves persisted progress for the current user and book.
	 */
	public UserProgressDto getProgress(UUID bookId) {
		return gameplayMapper.toProgressDto(progress(currentUserProvider.getCurrentUser().getId(), bookId));
	}

	/**
	 * Applies the selected option's health consequences, transitions to the next section,
	 * and records death or victory when terminal conditions are reached.
	 */
	@Transactional
	public PlaySectionResponseDto makeChoice(UUID bookId, MakeChoiceRequestDto request) {
		UUID userId = currentUserProvider.getCurrentUser().getId();
		UserProgressEntity progress = progress(userId, bookId);

		// Prevent further choices once the player is already dead.
		if (progress.getHealth() <= 0) {
			throw new IllegalStateException("Adventure is over: player health has reached zero.");
		}

		BookEntity book = progress.getBook();
		if (!Boolean.TRUE.equals(book.getPublished())) {
			throw new IllegalArgumentException("Book is not published: " + bookId);
		}

		SectionOptionEntity option = optionRepository.findDetailById(request.optionId())
			.orElseThrow(() -> new NoSuchElementException("Option not found: " + request.optionId()));

		if (!option.getSection().getId().equals(progress.getSection().getId())) {
			throw new IllegalArgumentException("Option does not belong to the current section.");
		}

		int health = progress.getHealth();
		for (ConsequenceEntity consequence : option.getConsequences()) {
			if ("HEALTH".equalsIgnoreCase(consequence.getType())) {
				health += Integer.parseInt(consequence.getValue().trim());
			}
		}
		// Health cannot drop below zero; reaching zero ends the adventure in death.
		progress.setHealth(Math.max(0, health));

		BookSectionEntity next = option.getNextSection() != null
			? sectionRepository.findWithOptionsById(option.getNextSection().getId()).orElse(option.getNextSection())
			: progress.getSection();
		progress.setSection(next);

		UserProgressEntity saved = progressRepository.save(progress);
		ScoreEntity score = score(progress.getUser(), false);
		if (saved.getHealth() <= 0) {
			score.setDeaths(score.getDeaths() + 1);
			scoreRepository.save(score);
		} else if (bookStructureValidator.isEndingSection(next)) {
			score.setVictories(score.getVictories() + 1);
			scoreRepository.save(score);
		}

		return gameplayMapper.toPlaySectionDto(saved, next);
	}

	/**
	 * Loads persisted user progress for a book or throws if no progress record exists.
	 */
	private UserProgressEntity progress(UUID userId, UUID bookId) {
		return progressRepository.findByUserIdAndBookId(userId, bookId)
			.orElseThrow(() -> new NoSuchElementException("Progress not found for book: " + bookId));
	}

	/**
	 * Loads or initializes the user's score summary and optionally increments played books.
	 */
	private ScoreEntity score(UserEntity user, boolean incrementPlayed) {
		ScoreEntity score = scoreRepository.findByUserId(user.getId()).orElseGet(() -> {
			ScoreEntity newScore = new ScoreEntity();
			newScore.setUser(user);
			newScore.setBooksPlayed(0);
			newScore.setVictories(0);
			newScore.setDeaths(0);
			return newScore;
		});
		if (incrementPlayed) {
			score.setBooksPlayed(score.getBooksPlayed() + 1);
		}
		return scoreRepository.save(score);
	}
}