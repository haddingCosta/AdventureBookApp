package com.adventure.book.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.adventure.book.dto.requests.MakeChoiceRequestDto;
import com.adventure.book.dto.responses.PlaySectionResponseDto;
import com.adventure.book.mapper.GameplayMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.ConsequenceEntity;
import com.adventure.book.model.ConsequenceType;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.model.UserEntity;
import com.adventure.book.model.UserProgressEntity;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.SectionOptionRepository;
import com.adventure.book.repository.UserProgressRepository;
import com.adventure.book.security.CurrentUserProvider;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

/**
 * Unit tests for {@link AdventureGameplayService} verifying gameplay flow,
 * health consequences, and delegation of score updates to {@link ScoreService}.
 */
@ExtendWith(MockitoExtension.class)
class AdventureGameplayServiceTest {

	@Mock
	private CurrentUserProvider currentUserProvider;

	@Mock
	private BookSectionRepository sectionRepository;

	@Mock
	private SectionOptionRepository optionRepository;

	@Mock
	private UserProgressRepository progressRepository;

	@Mock
	private ScoreService scoreService;

	@Mock
	private GameplayMapper gameplayMapper;

	@Mock
	private BookStructureValidator bookStructureValidator;

	@Mock
	private BookResourceLookup resourceLookup;

	@InjectMocks
	private AdventureGameplayService gameplayService;

	/**
	 * Verifies that starting an adventure initializes progress and delegates played count to ScoreService.
	 */
	@Test
	void startAdventure_shouldInitializeProgressAndRecordRun_whenBookIsPublishedAndValid() {
		UUID bookId = UUID.randomUUID();
		UUID userId = UUID.randomUUID();
		UUID sectionId = UUID.randomUUID();

		UserEntity user = new UserEntity();
		user.setId(userId);

		BookEntity book = new BookEntity();
		book.setId(bookId);
		book.setInitialHealth(100);
		book.setPublished(true);

		BookSectionEntity firstSection = new BookSectionEntity();
		firstSection.setId(sectionId);
		firstSection.setBook(book);
		firstSection.setNumber(1);
		firstSection.setOptions(List.of());

		UserProgressEntity savedProgress = new UserProgressEntity();
		savedProgress.setUser(user);
		savedProgress.setBook(book);
		savedProgress.setSection(firstSection);
		savedProgress.setHealth(100);

		PlaySectionResponseDto expectedDto = new PlaySectionResponseDto(
			bookId, sectionId, 1, "Opening text", "NORMAL", 100, List.of()
		);

		when(currentUserProvider.getCurrentUser()).thenReturn(user);
		when(resourceLookup.getPublishedBookOrThrow(bookId, true)).thenReturn(book);
		when(sectionRepository.findByBookIdOrderByNumberAsc(bookId, Pageable.unpaged()))
			.thenReturn(new PageImpl<>(List.of(firstSection)));
		when(resourceLookup.getSectionByNumberInBookOrThrow(bookId, 1)).thenReturn(firstSection);
		when(sectionRepository.findWithOptionsById(sectionId)).thenReturn(Optional.of(firstSection));
		when(progressRepository.findByUserIdAndBookId(userId, bookId)).thenReturn(Optional.empty());
		when(progressRepository.save(any(UserProgressEntity.class))).thenReturn(savedProgress);
		when(gameplayMapper.toPlaySectionDto(savedProgress, firstSection)).thenReturn(expectedDto);

		PlaySectionResponseDto result = gameplayService.startAdventure(bookId);

		assertEquals(expectedDto, result);
		verify(scoreService).recordRunStarted(user);
	}

	/**
	 * Verifies that gaining health increases player health while remaining alive.
	 */
	@Test
	void makeChoice_shouldIncreaseHealth_whenGainHealthConsequenceIsApplied() {
		UUID bookId = UUID.randomUUID();
		UUID userId = UUID.randomUUID();
		UUID currentSectionId = UUID.randomUUID();
		UUID nextSectionId = UUID.randomUUID();
		UUID optionId = UUID.randomUUID();

		UserEntity user = new UserEntity();
		user.setId(userId);

		BookSectionEntity currentSection = new BookSectionEntity();
		currentSection.setId(currentSectionId);

		BookSectionEntity nextSection = new BookSectionEntity();
		nextSection.setId(nextSectionId);

		ConsequenceEntity heal = new ConsequenceEntity();
		heal.setType(ConsequenceType.GAIN_HEALTH);
		heal.setValue("3");

		SectionOptionEntity option = new SectionOptionEntity();
		option.setId(optionId);
		option.setSection(currentSection);
		option.setNextSection(nextSection);
		option.setConsequences(List.of(heal));

		UserProgressEntity progress = new UserProgressEntity();
		progress.setUser(user);
		progress.setSection(currentSection);
		progress.setHealth(50);

		PlaySectionResponseDto expectedDto = new PlaySectionResponseDto(
			bookId, nextSectionId, 4, "Recovered", "NORMAL", 53, List.of()
		);

		when(currentUserProvider.getCurrentUser()).thenReturn(user);
		when(resourceLookup.getProgressOrThrow(userId, bookId)).thenReturn(progress);
		when(optionRepository.findDetailById(optionId)).thenReturn(Optional.of(option));
		when(sectionRepository.findWithOptionsById(nextSectionId)).thenReturn(Optional.of(nextSection));
		when(progressRepository.save(progress)).thenReturn(progress);
		when(gameplayMapper.toPlaySectionDto(progress, nextSection)).thenReturn(expectedDto);

		PlaySectionResponseDto result = gameplayService.makeChoice(bookId, new MakeChoiceRequestDto(optionId));

		assertEquals(expectedDto, result);
		assertEquals(53, progress.getHealth());
		verify(scoreService, never()).recordDeath(any());
		verify(scoreService, never()).recordVictory(any());
	}

	/**
	 * Verifies that lethal LOSE_HEALTH consequences clamp health at zero and record death.
	 */
	@Test
	void makeChoice_shouldClampHealthToZeroAndRecordDeath_whenLoseHealthReachesZero() {
		UUID bookId = UUID.randomUUID();
		UUID userId = UUID.randomUUID();
		UUID currentSectionId = UUID.randomUUID();
		UUID nextSectionId = UUID.randomUUID();
		UUID optionId = UUID.randomUUID();

		UserEntity user = new UserEntity();
		user.setId(userId);

		BookSectionEntity currentSection = new BookSectionEntity();
		currentSection.setId(currentSectionId);

		BookSectionEntity nextSection = new BookSectionEntity();
		nextSection.setId(nextSectionId);

		ConsequenceEntity lethalDamage = new ConsequenceEntity();
		lethalDamage.setType(ConsequenceType.LOSE_HEALTH);
		lethalDamage.setValue("150");

		SectionOptionEntity option = new SectionOptionEntity();
		option.setId(optionId);
		option.setSection(currentSection);
		option.setNextSection(nextSection);
		option.setConsequences(List.of(lethalDamage));

		UserProgressEntity progress = new UserProgressEntity();
		progress.setUser(user);
		progress.setSection(currentSection);
		progress.setHealth(100);

		PlaySectionResponseDto expectedDto = new PlaySectionResponseDto(
			bookId, nextSectionId, 2, "Defeat", "ENDING", 0, List.of()
		);

		when(currentUserProvider.getCurrentUser()).thenReturn(user);
		when(resourceLookup.getProgressOrThrow(userId, bookId)).thenReturn(progress);
		when(optionRepository.findDetailById(optionId)).thenReturn(Optional.of(option));
		when(sectionRepository.findWithOptionsById(nextSectionId)).thenReturn(Optional.of(nextSection));
		when(progressRepository.save(progress)).thenReturn(progress);
		when(gameplayMapper.toPlaySectionDto(progress, nextSection)).thenReturn(expectedDto);

		PlaySectionResponseDto result = gameplayService.makeChoice(bookId, new MakeChoiceRequestDto(optionId));

		assertEquals(expectedDto, result);
		assertEquals(0, progress.getHealth());
		verify(scoreService).recordDeath(userId);
		verify(scoreService, never()).recordVictory(any());
	}

	/**
	 * Verifies that reaching an ending section with positive health delegates victory recording to ScoreService.
	 */
	@Test
	void makeChoice_shouldRecordVictory_whenEndingSectionIsReachedAlive() {
		UUID bookId = UUID.randomUUID();
		UUID userId = UUID.randomUUID();
		UUID currentSectionId = UUID.randomUUID();
		UUID endingSectionId = UUID.randomUUID();
		UUID optionId = UUID.randomUUID();

		UserEntity user = new UserEntity();
		user.setId(userId);

		BookSectionEntity currentSection = new BookSectionEntity();
		currentSection.setId(currentSectionId);

		BookSectionEntity endingSection = new BookSectionEntity();
		endingSection.setId(endingSectionId);

		SectionOptionEntity option = new SectionOptionEntity();
		option.setId(optionId);
		option.setSection(currentSection);
		option.setNextSection(endingSection);
		option.setConsequences(List.of());

		UserProgressEntity progress = new UserProgressEntity();
		progress.setUser(user);
		progress.setSection(currentSection);
		progress.setHealth(80);

		PlaySectionResponseDto expectedDto = new PlaySectionResponseDto(
			bookId, endingSectionId, 5, "Ending", "ENDING", 80, List.of()
		);

		when(currentUserProvider.getCurrentUser()).thenReturn(user);
		when(resourceLookup.getProgressOrThrow(userId, bookId)).thenReturn(progress);
		when(optionRepository.findDetailById(optionId)).thenReturn(Optional.of(option));
		when(sectionRepository.findWithOptionsById(endingSectionId)).thenReturn(Optional.of(endingSection));
		when(progressRepository.save(progress)).thenReturn(progress);
		when(bookStructureValidator.isEndingSection(endingSection)).thenReturn(true);
		when(gameplayMapper.toPlaySectionDto(progress, endingSection)).thenReturn(expectedDto);

		PlaySectionResponseDto result = gameplayService.makeChoice(bookId, new MakeChoiceRequestDto(optionId));

		assertEquals(expectedDto, result);
		verify(scoreService).recordVictory(userId);
		verify(scoreService, never()).recordDeath(any());
	}

	/**
	 * Verifies that choices are rejected when player health is already zero.
	 */
	@Test
	void makeChoice_shouldThrowIllegalState_whenPlayerIsAlreadyDead() {
		UUID bookId = UUID.randomUUID();
		UUID userId = UUID.randomUUID();

		UserEntity user = new UserEntity();
		user.setId(userId);

		UserProgressEntity deadProgress = new UserProgressEntity();
		deadProgress.setUser(user);
		deadProgress.setHealth(0);

		when(currentUserProvider.getCurrentUser()).thenReturn(user);
		when(resourceLookup.getProgressOrThrow(userId, bookId)).thenReturn(deadProgress);

		assertThrows(IllegalStateException.class,
			() -> gameplayService.makeChoice(bookId, new MakeChoiceRequestDto(UUID.randomUUID())));

		verify(scoreService, never()).recordDeath(any());
		verify(scoreService, never()).recordVictory(any());
	}
}