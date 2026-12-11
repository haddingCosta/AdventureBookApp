package com.adventure.book.service;

import com.adventure.book.dto.responses.ScoreResponseDto;
import com.adventure.book.mapper.ScoreMapper;
import com.adventure.book.model.ScoreEntity;
import com.adventure.book.model.UserEntity;
import com.adventure.book.repository.ScoreRepository;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Maintains cumulative playthrough statistics per user without duplicating
 * counter-increment logic across game outcomes.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScoreService {

	private enum Outcome {
		VICTORY,
		DEATH
	}

	private final ScoreRepository scoreRepository;
	private final ScoreMapper scoreMapper;
	private final BookResourceLookup resourceLookup;

	/**
	 * Retrieves the score record for a user or throws when none exists.
	 */
	public ScoreResponseDto findByUserId(UUID userId) {
		ScoreEntity score = scoreRepository.findByUserId(userId)
			.orElseThrow(() -> new NoSuchElementException("Score not found for user: " + userId));
		return scoreMapper.toResponseDto(score);
	}

	/**
	 * Increments the played books counter when an adventure run starts.
	 */
	@Transactional
	public void recordRunStarted(UserEntity user) {
		ScoreEntity score = getOrCreateScore(user);
		score.setBooksPlayed(score.getBooksPlayed() + 1);
		scoreRepository.save(score);
	}

	/**
	 * Records a victory outcome for the specified user.
	 */
	@Transactional
	public ScoreResponseDto recordVictory(UUID userId) {
		return recordOutcome(userId, Outcome.VICTORY);
	}

	/**
	 * Records a defeat outcome for the specified user.
	 */
	@Transactional
	public ScoreResponseDto recordDeath(UUID userId) {
		return recordOutcome(userId, Outcome.DEATH);
	}

	private ScoreResponseDto recordOutcome(UUID userId, Outcome outcome) {
		UserEntity user = resourceLookup.getUserOrThrow(userId);
		ScoreEntity score = getOrCreateScore(user);

		if (outcome == Outcome.VICTORY) {
			score.setVictories(score.getVictories() + 1);
		} else {
			score.setDeaths(score.getDeaths() + 1);
		}

		return scoreMapper.toResponseDto(scoreRepository.save(score));
	}

	private ScoreEntity getOrCreateScore(UserEntity user) {
		return scoreRepository.findByUserId(user.getId()).orElseGet(() -> {
			ScoreEntity score = new ScoreEntity();
			score.setUser(user);
			score.setBooksPlayed(0);
			score.setVictories(0);
			score.setDeaths(0);
			return score;
		});
	}
}