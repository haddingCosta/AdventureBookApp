import { apiRequest } from './http'
import type { PageQueryParams } from './booksApi'
import type { CreateUserRequestDto, PageResponseDto, UserResponseDto, UUID } from '@/types/models'

const USERS_ENDPOINT = '/api/users'

/**
 * Builds a query string for Spring Pageable parameters.
 */
function buildPageableQuery(params?: PageQueryParams): string {
	if (!params) {
		return ''
	}
	const searchParams = new URLSearchParams()
	if (params.page !== undefined) {
		searchParams.set('page', String(params.page))
	}
	if (params.size !== undefined) {
		searchParams.set('size', String(params.size))
	}
	if (params.sort) {
		searchParams.set('sort', params.sort)
	}
	const query = searchParams.toString()
	return query ? `?${query}` : ''
}

/**
 * Retrieves a paginated list of users.
 */
export function getUsers(
	params?: PageQueryParams,
	token?: string | null
): Promise<PageResponseDto<UserResponseDto>> {
	return apiRequest<PageResponseDto<UserResponseDto>>(
		`${USERS_ENDPOINT}${buildPageableQuery(params)}`,
		{
			method: 'GET',
			token
		}
	)
}

/**
 * Retrieves a single user by identifier.
 */
export function getUserById(userId: UUID, token?: string | null): Promise<UserResponseDto> {
	return apiRequest<UserResponseDto>(`${USERS_ENDPOINT}/${userId}`, {
		method: 'GET',
		token
	})
}

/**
 * Registers a new user account.
 */
export function createUser(
	payload: CreateUserRequestDto,
	token?: string | null
): Promise<UserResponseDto> {
	return apiRequest<UserResponseDto>(USERS_ENDPOINT, {
		method: 'POST',
		body: JSON.stringify(payload),
		token
	})
}
