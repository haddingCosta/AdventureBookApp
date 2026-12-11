import { apiRequest } from './http'
import type {
	MakeChoiceRequestDto,
	PlaySectionResponseDto,
	ScoreResponseDto,
	UserProgressDto,
	UUID,
} from '@/types/models'

const PLAY_ENDPOINT = '/api/play'
const PROGRESS_ENDPOINT = '/api/progress'
const SCORES_ENDPOINT = '/api/scores'

/**
 * Starts an adventure playthrough for the specified book.
 */
export function startAdventure(
	bookId: UUID,
	token?: string | null,
): Promise<PlaySectionResponseDto> {
	return apiRequest<PlaySectionResponseDto>(`${PLAY_ENDPOINT}/${bookId}/start`, {
		method: 'POST',
		token,
	})
}

/**
 * Retrieves current gameplay section state for a book.
 */
export function getPlayProgress(bookId: UUID, token?: string | null): Promise<UserProgressDto> {
	return apiRequest<UserProgressDto>(`${PLAY_ENDPOINT}/${bookId}/progress`, {
		method: 'GET',
		token,
	})
}

/**
 * Submits a choice for the current section of a book playthrough.
 */
export function makeChoice(
	bookId: UUID,
	payload: MakeChoiceRequestDto,
	token?: string | null,
): Promise<PlaySectionResponseDto> {
	return apiRequest<PlaySectionResponseDto>(`${PLAY_ENDPOINT}/${bookId}/choose`, {
		method: 'POST',
		body: JSON.stringify(payload),
		token,
	})
}

/**
 * Retrieves persisted progress for a specific user and book.
 */
export function getUserBookProgress(
	userId: UUID,
	bookId: UUID,
	token?: string | null,
): Promise<UserProgressDto> {
	const query = new URLSearchParams({
		userId,
		bookId,
	}).toString()

	return apiRequest<UserProgressDto>(`${PROGRESS_ENDPOINT}?${query}`, {
		method: 'GET',
		token,
	})
}

/**
 * Starts or resets persisted progress for a specific user and book.
 */
export function startOrResetProgress(
	userId: UUID,
	bookId: UUID,
	token?: string | null,
): Promise<UserProgressDto> {
	const query = new URLSearchParams({
		userId,
		bookId,
	}).toString()

	return apiRequest<UserProgressDto>(`${PROGRESS_ENDPOINT}/start?${query}`, {
		method: 'POST',
		token,
	})
}

/**
 * Advances a progress record to the next section with updated health.
 */
export function advanceProgress(
	progressId: UUID,
	nextSectionId: UUID,
	updatedHealth: number,
	token?: string | null,
): Promise<UserProgressDto> {
	const query = new URLSearchParams({
		nextSectionId,
		updatedHealth: String(updatedHealth),
	}).toString()

	return apiRequest<UserProgressDto>(`${PROGRESS_ENDPOINT}/${progressId}/advance?${query}`, {
		method: 'POST',
		token,
	})
}

/**
 * Retrieves cumulative score statistics for a user.
 */
export function getUserScore(userId: UUID, token?: string | null): Promise<ScoreResponseDto> {
	return apiRequest<ScoreResponseDto>(`${SCORES_ENDPOINT}/users/${userId}`, {
		method: 'GET',
		token,
	})
}

/**
 * Records a victory outcome for a user.
 */
export function recordUserVictory(userId: UUID, token?: string | null): Promise<ScoreResponseDto> {
	return apiRequest<ScoreResponseDto>(`${SCORES_ENDPOINT}/users/${userId}/victory`, {
		method: 'POST',
		token,
	})
}

/**
 * Records a defeat outcome for a user.
 */
export function recordUserDeath(userId: UUID, token?: string | null): Promise<ScoreResponseDto> {
	return apiRequest<ScoreResponseDto>(`${SCORES_ENDPOINT}/users/${userId}/death`, {
		method: 'POST',
		token,
	})
}
