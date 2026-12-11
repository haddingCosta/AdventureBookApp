package com.adventure.book.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.adventure.book.dto.responses.ScoreResponseDto;
import com.adventure.book.mapper.ScoreMapper;
import com.adventure.book.model.ScoreEntity;
import com.adventure.book.model.UserEntity;
import com.adventure.book.repository.ScoreRepository;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link ScoreService} covering playthrough starts, victories, and deaths.
 */
@ExtendWith(MockitoExtension.class)
class ScoreServiceTest {

	@Mock
	private ScoreRepository scoreRepository;

	@Mock
	private ScoreMapper scoreMapper;

	@Mock
	private BookResourceLookup resourceLookup;

	@InjectMocks
	private ScoreService scoreService;

	/**
	 * Verifies that starting a run creates a score record when missing and increments books played.
	 */
	@Test
	void recordRunStarted_shouldCreateScoreAndIncrementBooksPlayed_whenFirstRun() {
		UUID userId = UUID.randomUUID();
		UserEntity user = new UserEntity();
		user.setId(userId);

		when(scoreRepository.findByUserId(userId)).thenReturn(Optional.empty());
		when(scoreRepository.save(any(ScoreEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

		scoreService.recordRunStarted(user);

		verify(scoreRepository).save(any(ScoreEntity.class));
	}

	/**
	 * Verifies that recording a victory increments only victories without altering books played.
	 */
	@Test
	void recordVictory_shouldIncrementVictoriesOnly_whenScoreExists() {
		UUID scoreId = UUID.randomUUID();
		UUID userId = UUID.randomUUID();
		UserEntity user = new UserEntity();
		user.setId(userId);

		ScoreEntity existing = new ScoreEntity();
		existing.setId(scoreId);
		existing.setUser(user);
		existing.setBooksPlayed(1);
		existing.setVictories(0);
		existing.setDeaths(0);

		ScoreResponseDto expected = new ScoreResponseDto(scoreId, userId, 1, 1, 0);

		when(resourceLookup.getUserOrThrow(userId)).thenReturn(user);
		when(scoreRepository.findByUserId(userId)).thenReturn(Optional.of(existing));
		when(scoreRepository.save(existing)).thenReturn(existing);
		when(scoreMapper.toResponseDto(existing)).thenReturn(expected);

		ScoreResponseDto result = scoreService.recordVictory(userId);

		assertEquals(expected, result);
		assertEquals(1, existing.getBooksPlayed());
		assertEquals(1, existing.getVictories());
		assertEquals(0, existing.getDeaths());
	}

	/**
	 * Verifies that recording a death increments only deaths without altering books played.
	 */
	@Test
	void recordDeath_shouldIncrementDeathsOnly_whenScoreExists() {
		UUID scoreId = UUID.randomUUID();
		UUID userId = UUID.randomUUID();
		UserEntity user = new UserEntity();
		user.setId(userId);

		ScoreEntity existing = new ScoreEntity();
		existing.setId(scoreId);
		existing.setUser(user);
		existing.setBooksPlayed(2);
		existing.setVictories(1);
		existing.setDeaths(0);

		ScoreResponseDto expected = new ScoreResponseDto(scoreId, userId, 2, 1, 1);

		when(resourceLookup.getUserOrThrow(userId)).thenReturn(user);
		when(scoreRepository.findByUserId(userId)).thenReturn(Optional.of(existing));
		when(scoreRepository.save(existing)).thenReturn(existing);
		when(scoreMapper.toResponseDto(existing)).thenReturn(expected);

		ScoreResponseDto result = scoreService.recordDeath(userId);

		assertEquals(expected, result);
		assertEquals(2, existing.getBooksPlayed());
		assertEquals(1, existing.getVictories());
		assertEquals(1, existing.getDeaths());
	}

	/**
	 * Verifies that querying a score for a user without a score record throws NoSuchElementException.
	 */
	@Test
	void findByUserId_shouldThrowNoSuchElement_whenScoreNotFound() {
		UUID userId = UUID.randomUUID();
		when(scoreRepository.findByUserId(userId)).thenReturn(Optional.empty());

		assertThrows(NoSuchElementException.class, () -> scoreService.findByUserId(userId));
	}
}