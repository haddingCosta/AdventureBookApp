import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { ApiError } from '@/api/http'
import { createUser, getUserById, getUsers } from '@/api/usersApi'
import { getUserScore } from '@/api/gameplayApi'
import { UserType } from '@/types/enums'
import type {
	CreateUserRequestDto,
	ScoreResponseDto,
	UserResponseDto,
	UUID
} from '@/types/models'

const STORAGE_USER_ID_KEY = 'adventure_book_active_user_id'
const STORAGE_TOKEN_KEY = 'adventure_book_access_token'

/**
 * Manages active user session state, access token, and player score summary.
 */
export const useUserStore = defineStore('user', () => {
	const currentUser = ref<UserResponseDto | null>(null)
	const users = ref<UserResponseDto[]>([])
	const score = ref<ScoreResponseDto | null>(null)
	const accessToken = ref<string | null>(localStorage.getItem(STORAGE_TOKEN_KEY))
	const loading = ref(false)
	const error = ref<string | null>(null)

	const isAuthenticated = computed(() => currentUser.value !== null)
	const isAdmin = computed(() => currentUser.value?.type === UserType.ADMIN)
	const isGamer = computed(() => currentUser.value?.type === UserType.GAMER)

	/**
	 * Stores or clears the bearer token used for authenticated backend requests.
	 */
	function setAccessToken(token: string | null): void {
		accessToken.value = token
		if (token) {
			localStorage.setItem(STORAGE_TOKEN_KEY, token)
		} else {
			localStorage.removeItem(STORAGE_TOKEN_KEY)
		}
	}

	/**
	 * Sets the active user and persists the identifier locally for development convenience.
	 */
	function setCurrentUser(user: UserResponseDto | null): void {
		currentUser.value = user
		if (user) {
			localStorage.setItem(STORAGE_USER_ID_KEY, user.id)
		} else {
			localStorage.removeItem(STORAGE_USER_ID_KEY)
			score.value = null
		}
	}

	/**
	 * Restores the previously selected user from local storage if available.
	 */
	async function restoreSession(): Promise<void> {
		const savedUserId = localStorage.getItem(STORAGE_USER_ID_KEY)
		if (!savedUserId) {
			return
		}
		await fetchUserById(savedUserId)
	}

	/**
	 * Loads a paginated list of registered users.
	 */
	async function fetchUsers(): Promise<void> {
		loading.value = true
		error.value = null
		try {
			const page = await getUsers({ page: 0, size: 50 }, accessToken.value)
			users.value = page.content
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while loading users.'
		} finally {
			loading.value = false
		}
	}

	/**
	 * Loads a single user profile by identifier and sets it as the active user.
	 */
	async function fetchUserById(userId: UUID): Promise<void> {
		loading.value = true
		error.value = null
		try {
			const user = await getUserById(userId, accessToken.value)
			setCurrentUser(user)
			await fetchUserScore(user.id)
		} catch (err) {
			setCurrentUser(null)
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while loading user profile.'
		} finally {
			loading.value = false
		}
	}

	/**
	 * Registers a new user account and activates its session.
	 */
	async function registerUser(payload: CreateUserRequestDto): Promise<UserResponseDto | null> {
		loading.value = true
		error.value = null
		try {
			const created = await createUser(payload, accessToken.value)
			setCurrentUser(created)
			users.value = [...users.value, created]
			return created
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while creating user.'
			return null
		} finally {
			loading.value = false
		}
	}

	/**
	 * Loads cumulative playthrough statistics for the specified user.
	 */
	async function fetchUserScore(userId: UUID): Promise<void> {
		try {
			score.value = await getUserScore(userId, accessToken.value)
		} catch {
			score.value = null
		}
	}

	/**
	 * Clears active session state and stored credentials.
	 */
	function logout(): void {
		setCurrentUser(null)
		setAccessToken(null)
		error.value = null
	}

	return {
		currentUser,
		users,
		score,
		accessToken,
		loading,
		error,
		isAuthenticated,
		isAdmin,
		isGamer,
		setAccessToken,
		setCurrentUser,
		restoreSession,
		fetchUsers,
		fetchUserById,
		registerUser,
		fetchUserScore,
		logout
	}
})
