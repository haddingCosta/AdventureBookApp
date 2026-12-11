import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { ApiError } from '@/api/http'
import { makeChoice, startAdventure } from '@/api/gameplayApi'
import { SectionType } from '@/types/enums'
import { useUserStore } from './userStore'
import type { PlaySectionResponseDto, UUID } from '@/types/models'

/**
 * Manages active adventure playthrough state, player health, and choice progression.
 */
export const useGameplayStore = defineStore('gameplay', () => {
	const userStore = useUserStore()

	const currentPlayState = ref<PlaySectionResponseDto | null>(null)
	const history = ref<PlaySectionResponseDto[]>([])
	const loading = ref(false)
	const error = ref<string | null>(null)

	const isDefeated = computed(() => {
		if (!currentPlayState.value) {
			return false
		}
		return currentPlayState.value.health <= 0
	})

	const isCompleted = computed(() => {
		if (!currentPlayState.value) {
			return false
		}
		return currentPlayState.value.sectionType === SectionType.END && !isDefeated.value
	})

	const isGameOver = computed(() => isDefeated.value || isCompleted.value)

	/**
	 * Starts or restarts an adventure playthrough for the given book.
	 */
	async function beginAdventure(bookId: UUID): Promise<boolean> {
		loading.value = true
		error.value = null
		try {
			const initialSection = await startAdventure(bookId, userStore.accessToken)
			currentPlayState.value = initialSection
			history.value = [initialSection]
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while starting adventure.'
			return false
		} finally {
			loading.value = false
		}
	}

	/**
	 * Submits a chosen option and advances the playthrough to the resulting section.
	 */
	async function chooseOption(optionId: UUID): Promise<boolean> {
		if (!currentPlayState.value) {
			error.value = 'No active adventure session found.'
			return false
		}

		loading.value = true
		error.value = null
		try {
			const nextSection = await makeChoice(
				currentPlayState.value.bookId,
				{ optionId },
				userStore.accessToken,
			)
			currentPlayState.value = nextSection
			history.value = [...history.value, nextSection]
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while submitting choice.'
			return false
		} finally {
			loading.value = false
		}
	}

	/**
	 * Resets local gameplay session state.
	 */
	function resetGameplay(): void {
		currentPlayState.value = null
		history.value = []
		error.value = null
	}

	return {
		currentPlayState,
		history,
		loading,
		error,
		isDefeated,
		isCompleted,
		isGameOver,
		beginAdventure,
		chooseOption,
		resetGameplay,
	}
})
