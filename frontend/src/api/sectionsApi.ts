import { apiRequest } from './http'
import type { PageQueryParams } from './booksApi'
import type {
	BookSectionDto,
	ConsequenceDto,
	CreateChoiceRequestDto,
	CreateConsequenceRequestDto,
	CreateSectionRequestDto,
	PageResponseDto,
	SectionOptionDto,
	SectionResponseDto,
	UpdateOptionRequestDto,
	UpdateSectionRequestDto,
	UUID,
} from '@/types/models'

const BOOKS_ENDPOINT = '/api/books'
const OPTIONS_ENDPOINT = '/api/options'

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
 * Retrieves a paginated list of sections for a given book.
 */
export function getSectionsByBook(
	bookId: UUID,
	params?: PageQueryParams,
	token?: string | null,
): Promise<PageResponseDto<BookSectionDto>> {
	return apiRequest<PageResponseDto<BookSectionDto>>(
		`${BOOKS_ENDPOINT}/${bookId}/sections${buildPageableQuery(params)}`,
		{
			method: 'GET',
			token,
		},
	)
}

/**
 * Retrieves a single section inside a book by section ID.
 */
export function getSectionById(
	bookId: UUID,
	sectionId: UUID,
	token?: string | null,
): Promise<BookSectionDto> {
	return apiRequest<BookSectionDto>(`${BOOKS_ENDPOINT}/${bookId}/sections/${sectionId}`, {
		method: 'GET',
		token,
	})
}

/**
 * Retrieves a single section inside a book by section number.
 */
export function getSectionByNumber(
	bookId: UUID,
	sectionNumber: number,
	token?: string | null,
): Promise<BookSectionDto> {
	return apiRequest<BookSectionDto>(
		`${BOOKS_ENDPOINT}/${bookId}/sections/number/${sectionNumber}`,
		{
			method: 'GET',
			token,
		},
	)
}

/**
 * Creates a new section within a book.
 */
export function createSection(
	bookId: UUID,
	payload: CreateSectionRequestDto,
	token?: string | null,
): Promise<SectionResponseDto> {
	return apiRequest<SectionResponseDto>(`${BOOKS_ENDPOINT}/${bookId}/sections`, {
		method: 'POST',
		body: JSON.stringify(payload),
		token,
	})
}

/**
 * Updates an existing section within a book.
 */
export function updateSection(
	bookId: UUID,
	sectionId: UUID,
	payload: UpdateSectionRequestDto,
	token?: string | null,
): Promise<SectionResponseDto> {
	return apiRequest<SectionResponseDto>(`${BOOKS_ENDPOINT}/${bookId}/sections/${sectionId}`, {
		method: 'PUT',
		body: JSON.stringify(payload),
		token,
	})
}

/**
 * Retrieves a paginated list of options for a given section.
 */
export function getSectionOptions(
	bookId: UUID,
	sectionId: UUID,
	params?: PageQueryParams,
	token?: string | null,
): Promise<PageResponseDto<SectionOptionDto>> {
	return apiRequest<PageResponseDto<SectionOptionDto>>(
		`${BOOKS_ENDPOINT}/${bookId}/sections/${sectionId}/options${buildPageableQuery(params)}`,
		{
			method: 'GET',
			token,
		},
	)
}

/**
 * Adds a new option to a section inside a book.
 */
export function addSectionOption(
	bookId: UUID,
	sectionId: UUID,
	payload: CreateChoiceRequestDto,
	token?: string | null,
): Promise<SectionResponseDto> {
	return apiRequest<SectionResponseDto>(
		`${BOOKS_ENDPOINT}/${bookId}/sections/${sectionId}/options`,
		{
			method: 'POST',
			body: JSON.stringify(payload),
			token,
		},
	)
}

/**
 * Updates an existing option within a book section.
 */
export function updateSectionOption(
	bookId: UUID,
	sectionId: UUID,
	optionId: UUID,
	payload: UpdateOptionRequestDto,
	token?: string | null,
): Promise<SectionOptionDto> {
	return apiRequest<SectionOptionDto>(
		`${BOOKS_ENDPOINT}/${bookId}/sections/${sectionId}/options/${optionId}`,
		{
			method: 'PUT',
			body: JSON.stringify(payload),
			token,
		},
	)
}

/**
 * Deletes an option within a book section.
 */
export function deleteSectionOption(
	bookId: UUID,
	sectionId: UUID,
	optionId: UUID,
	token?: string | null,
): Promise<void> {
	return apiRequest<void>(
		`${BOOKS_ENDPOINT}/${bookId}/sections/${sectionId}/options/${optionId}`,
		{
			method: 'DELETE',
			token,
		},
	)
}

/**
 * Lists all consequences defined for a section option.
 */
export function getOptionConsequences(
	optionId: UUID,
	token?: string | null,
): Promise<ConsequenceDto[]> {
	return apiRequest<ConsequenceDto[]>(`${OPTIONS_ENDPOINT}/${optionId}/consequences`, {
		method: 'GET',
		token,
	})
}

/**
 * Creates a new consequence under a section option.
 */
export function createOptionConsequence(
	optionId: UUID,
	payload: CreateConsequenceRequestDto,
	token?: string | null,
): Promise<ConsequenceDto> {
	return apiRequest<ConsequenceDto>(`${OPTIONS_ENDPOINT}/${optionId}/consequences`, {
		method: 'POST',
		body: JSON.stringify(payload),
		token,
	})
}

/**
 * Deletes a consequence from a section option.
 */
export function deleteOptionConsequence(
	optionId: UUID,
	consequenceId: UUID,
	token?: string | null,
): Promise<void> {
	return apiRequest<void>(`${OPTIONS_ENDPOINT}/${optionId}/consequences/${consequenceId}`, {
		method: 'DELETE',
		token,
	})
}
