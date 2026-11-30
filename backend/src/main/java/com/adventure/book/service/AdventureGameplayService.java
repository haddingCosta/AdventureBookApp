package com.adventure.book.service;

import com.adventure.book.dto.MakeChoiceRequestDto;
import com.adventure.book.dto.PlaySectionResponseDto;
import com.adventure.book.dto.SectionChoiceDto;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionChoiceEntity;
import com.adventure.book.model.UserEntity;
import com.adventure.book.model.UserProgressEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.SectionChoiceRepository;
import com.adventure.book.repository.UserProgressRepository;
import com.adventure.book.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Core gameplay engine handling adventure progression, choice consequences,
 * health tracking, and terminal states.
 */
@Service
@RequiredArgsConstructor
public class AdventureGameplayService {

	private static final int DEFAULT_HEALTH_POINTS = 10;
	private static final Pattern SIGNED_INT_PATTERN = Pattern.compile("[+-]?\\d+");

	private final BookRepository bookRepository;
	private final BookSectionRepository sectionRepository;
	private final SectionChoiceRepository choiceRepository;
	private final UserProgressRepository progressRepository;
	private final UserRepository userRepository;

	/**
	 * Starts a new playthrough or resumes an existing one for the given user and book.
	 */
	@Transactional
	public PlaySectionResponseDto startOrResumeAdventure(Long bookId, String username) {
		BookEntity book = bookRepository.findById(bookId)
			.orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + bookId));

		UserEntity user = resolveUser(username);

		UserProgressEntity progress = progressRepository
			.findByUserIdAndBookId(user.getId(), bookId)
			.orElseGet(() -> {
				BookSectionEntity firstSection = findStartingSection(bookId);
				UserProgressEntity newProgress = new UserProgressEntity(
					user.getId(),
					bookId,
					firstSection.getId()
				);
				newProgress.setHealthPoints(DEFAULT_HEALTH_POINTS);
				newProgress.setUpdatedAt(LocalDateTime.now());
				return progressRepository.save(newProgress);
			});

		if (progress.getHealthPoints() == null) {
			progress.setHealthPoints(DEFAULT_HEALTH_POINTS);
		}

		if (progress.getCurrentSectionId() == null) {
			BookSectionEntity firstSection = findStartingSection(bookId);
			progress.setCurrentSectionId(firstSection.getId());
			progress.setUpdatedAt(LocalDateTime.now());
			progressRepository.save(progress);
		}

		return buildPlayResponse(book, progress);
	}

	/**
	 * Resolves the player's choice, applies health consequences, and advances state.
	 */
	@Transactional
	public PlaySectionResponseDto makeChoice(Long bookId, String username, MakeChoiceRequestDto request) {
		BookEntity book = bookRepository.findById(bookId)
			.orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + bookId));

		UserEntity user = resolveUser(username);

		UserProgressEntity progress = progressRepository
			.findByUserIdAndBookId(user.getId(), bookId)
			.orElseThrow(() -> new IllegalStateException("Active progress not found for book: " + bookId));

		BookSectionEntity currentSection = getCurrentSection(book.getId(), progress);
		if (isCompleted(currentSection, progress)) {
			throw new IllegalStateException("This adventure run is already completed. Restart to play again.");
		}

		SectionChoiceEntity selectedChoice = choiceRepository.findById(request.choiceId())
			.orElseThrow(() -> new IllegalArgumentException("Choice not found with id: " + request.choiceId()));

		if (selectedChoice.getSection() != null
			&& !currentSection.getId().equals(selectedChoice.getSection().getId())) {
			throw new IllegalArgumentException(
				"Choice " + selectedChoice.getId() + " does not belong to section " + currentSection.getId()
			);
		}

		applyChoiceConsequence(selectedChoice, progress);

		Integer nextSectionNumber = selectedChoice.getNextSectionNumber();
		boolean playerDied = progress.getHealthPoints() != null && progress.getHealthPoints() <= 0;

		if (!playerDied) {
			if (nextSectionNumber == null) {
				throw new IllegalStateException("Choice " + selectedChoice.getId() + " has no target section configured.");
			}
			BookSectionEntity targetSection = sectionRepository
				.findByBookIdAndSectionNumber(bookId, nextSectionNumber)
				.orElseThrow(() -> new IllegalArgumentException(
					"Target section " + nextSectionNumber + " not found in book " + bookId
				));
			progress.setCurrentSectionId(targetSection.getId());
		}

		progress.setUpdatedAt(LocalDateTime.now());
		progressRepository.save(progress);

		return buildPlayResponse(book, progress);
	}

	/**
	 * Resets the player's progress back to the starting section and default health points.
	 */
	@Transactional
	public PlaySectionResponseDto restartAdventure(Long bookId, String username) {
		BookEntity book = bookRepository.findById(bookId)
			.orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + bookId));

		UserEntity user = resolveUser(username);
		BookSectionEntity firstSection = findStartingSection(bookId);

		UserProgressEntity progress = progressRepository
			.findByUserIdAndBookId(user.getId(), bookId)
			.orElseGet(() -> new UserProgressEntity(
				user.getId(),
				bookId,
				firstSection.getId()
			));

		progress.setCurrentSectionId(firstSection.getId());
		progress.setHealthPoints(DEFAULT_HEALTH_POINTS);
		progress.setUpdatedAt(LocalDateTime.now());
		progressRepository.save(progress);

		return buildPlayResponse(book, progress);
	}

	/**
	 * Applies choice consequences (LOSE_HEALTH / GAIN_HEALTH) to player health points.
	 */
	private void applyChoiceConsequence(SectionChoiceEntity choice, UserProgressEntity progress) {
		String type = choice.getConsequenceType();
		String value = choice.getConsequenceValue();

		if (type == null || type.isBlank() || value == null || value.isBlank()) {
			return;
		}

		Integer parsed = extractSignedInt(value);
		if (parsed == null) {
			return;
		}

		int currentHp = progress.getHealthPoints() != null ? progress.getHealthPoints() : DEFAULT_HEALTH_POINTS;
		int amount = Math.abs(parsed);

		switch (type.trim().toUpperCase()) {
			case "LOSE_HEALTH" -> progress.setHealthPoints(Math.max(0, currentHp - amount));
			case "GAIN_HEALTH" -> progress.setHealthPoints(currentHp + amount);
			default -> {
				// Ignore unsupported consequence types
			}
		}
	}

	private Integer extractSignedInt(String rawValue) {
		Matcher matcher = SIGNED_INT_PATTERN.matcher(rawValue);
		if (!matcher.find()) {
			return null;
		}
		try {
			return Integer.parseInt(matcher.group());
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	private UserEntity resolveUser(String identifier) {
		return userRepository.findByUsername(identifier)
			.or(() -> userRepository.findByEmail(identifier))
			.orElseGet(() -> {
				String email = identifier.contains("@") ? identifier : identifier + "@adventure.local";
				return userRepository.save(new UserEntity(identifier, email));
			});
	}

	private BookSectionEntity findStartingSection(Long bookId) {
		return sectionRepository.findFirstByBookIdAndTypeOrderBySectionNumberAsc(bookId, "BEGIN")
			.orElseGet(() -> sectionRepository.findFirstByBookIdOrderBySectionNumberAsc(bookId)
				.orElseThrow(() -> new IllegalStateException("Book has no sections configured: " + bookId)));
	}

	private BookSectionEntity getCurrentSection(Long bookId, UserProgressEntity progress) {
		Long sectionId = progress.getCurrentSectionId();
		if (sectionId == null) {
			throw new IllegalStateException("Current section ID is not set for progress: " + progress.getId());
		}
		return sectionRepository.findById(sectionId)
			.filter(section -> section.getBook() != null && bookId.equals(section.getBook().getId()))
			.orElseThrow(() -> new IllegalStateException(
				"Current section " + sectionId + " not found for book " + bookId
			));
	}

	private boolean isCompleted(BookSectionEntity section, UserProgressEntity progress) {
		boolean endSection = "END".equalsIgnoreCase(section.getType());
		boolean noHealthLeft = progress.getHealthPoints() != null && progress.getHealthPoints() <= 0;
		return endSection || noHealthLeft;
	}

	private PlaySectionResponseDto buildPlayResponse(BookEntity book, UserProgressEntity progress) {
		BookSectionEntity currentSection = getCurrentSection(book.getId(), progress);
		boolean completed = isCompleted(currentSection, progress);
		int healthPoints = progress.getHealthPoints() != null ? progress.getHealthPoints() : DEFAULT_HEALTH_POINTS;

		List<SectionChoiceDto> choiceDtos = completed
			? List.of()
			: currentSection.getChoices().stream()
				.map(choice -> new SectionChoiceDto(
					choice.getId(),
					choice.getChoiceText(),
					choice.getNextSectionNumber(),
					choice.getConsequenceType(),
					choice.getConsequenceValue()
				))
				.toList();

		return new PlaySectionResponseDto(
			progress.getId(),
			book.getId(),
			book.getTitle(),
			currentSection.getSectionNumber(),
			currentSection.getType(),
			currentSection.getContent(),
			choiceDtos,
			completed,
			healthPoints
		);
	}
}