package com.adventure.book.service;

import com.adventure.book.dto.responses.ScoreResponseDto;
import com.adventure.book.mapper.ScoreMapper;
import com.adventure.book.model.ScoreEntity;
import com.adventure.book.model.UserEntity;
import com.adventure.book.repository.ScoreRepository;
import com.adventure.book.repository.UserRepository;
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
	private final UserRepository userRepository;
	private final ScoreMapper scoreMapper;

	/**
	 * Retrieves the score record for a user or throws when none exists.
	 */
	public ScoreResponseDto findByUserId(UUID userId) {
		ScoreEntity score = scoreRepository.findByUserId(userId)
			.orElseThrow(() -> new NoSuchElementException("Score not found for user: " + userId));
		return scoreMapper.toResponseDto(score);
	}

	/**
	 * Records a completed book with a victory for the specified user.
	 */
	@Transactional
	public ScoreResponseDto recordVictory(UUID userId) {
		return recordOutcome(userId, Outcome.VICTORY);
	}

	/**
	 * Records a completed book ending in defeat for the specified user.
	 */
	@Transactional
	public ScoreResponseDto recordDeath(UUID userId) {
		return recordOutcome(userId, Outcome.DEATH);
	}

	private ScoreResponseDto recordOutcome(UUID userId, Outcome outcome) {
		UserEntity user = userRepository.findById(userId)
			.orElseThrow(() -> new NoSuchElementException("User not found: " + userId));

		ScoreEntity score = scoreRepository.findByUserId(userId)
			.orElseGet(() -> createInitialScore(user));

		score.setBooksPlayed(score.getBooksPlayed() + 1);
		if (outcome == Outcome.VICTORY) {
			score.setVictories(score.getVictories() + 1);
		} else {
			score.setDeaths(score.getDeaths() + 1);
		}

		return scoreMapper.toResponseDto(scoreRepository.save(score));
	}

	private ScoreEntity createInitialScore(UserEntity user) {
		ScoreEntity score = new ScoreEntity();
		score.setUser(user);
		score.setBooksPlayed(0);
		score.setVictories(0);
		score.setDeaths(0);
		return score;
	}
}