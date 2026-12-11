import { apiRequest } from './http'
import type {
	AdventureImportDto,
	BookResponseDto,
	CreateBookRequestDto,
	PageResponseDto,
	UpdateBookRequestDto,
	UUID
} from '@/types/models'

const BOOKS_ENDPOINT = '/api/books'
const ADVENTURES_ENDPOINT = '/api/adventures'

export interface PageQueryParams {
	page?: number
	size?: number
	sort?: string
}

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
 * Retrieves a paginated list of adventure books.
 */
export function getBooks(
	params?: PageQueryParams,
	token?: string | null
): Promise<PageResponseDto<BookResponseDto>> {
	return apiRequest<PageResponseDto<BookResponseDto>>(
		`${BOOKS_ENDPOINT}${buildPageableQuery(params)}`,
		{
			method: 'GET',
			token
		}
	)
}

/**
 * Retrieves a single adventure book by its unique identifier.
 */
export function getBookById(bookId: UUID, token?: string | null): Promise<BookResponseDto> {
	return apiRequest<BookResponseDto>(`${BOOKS_ENDPOINT}/${bookId}`, {
		method: 'GET',
		token
	})
}

/**
 * Creates a new adventure book.
 */
export function createBook(
	payload: CreateBookRequestDto,
	token?: string | null
): Promise<BookResponseDto> {
	return apiRequest<BookResponseDto>(BOOKS_ENDPOINT, {
		method: 'POST',
		body: JSON.stringify(payload),
		token
	})
}

/**
 * Updates an existing adventure book.
 */
export function updateBook(
	bookId: UUID,
	payload: UpdateBookRequestDto,
	token?: string | null
): Promise<BookResponseDto> {
	return apiRequest<BookResponseDto>(`${BOOKS_ENDPOINT}/${bookId}`, {
		method: 'PUT',
		body: JSON.stringify(payload),
		token
	})
}

/**
 * Publishes an adventure book so players can play it.
 */
export function publishBook(bookId: UUID, token?: string | null): Promise<BookResponseDto> {
	return apiRequest<BookResponseDto>(`${BOOKS_ENDPOINT}/${bookId}/publish`, {
		method: 'PATCH',
		token
	})
}

/**
 * Unpublishes an adventure book.
 */
export function unpublishBook(bookId: UUID, token?: string | null): Promise<BookResponseDto> {
	return apiRequest<BookResponseDto>(`${BOOKS_ENDPOINT}/${bookId}/unpublish`, {
		method: 'PATCH',
		token
	})
}

/**
 * Deletes an adventure book by its unique identifier.
 */
export function deleteBook(bookId: UUID, token?: string | null): Promise<void> {
	return apiRequest<void>(`${BOOKS_ENDPOINT}/${bookId}`, {
		method: 'DELETE',
		token
	})
}

/**
 * Imports a complete adventure book including its sections.
 */
export function importAdventureBook(
	payload: AdventureImportDto,
	token?: string | null
): Promise<BookResponseDto> {
	return apiRequest<BookResponseDto>(`${ADVENTURES_ENDPOINT}/import`, {
		method: 'POST',
		body: JSON.stringify(payload),
		token
	})
}
