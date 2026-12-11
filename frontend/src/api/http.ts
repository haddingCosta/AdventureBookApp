import type { ErrorResponseDto } from '@/types/models'

const DEFAULT_BASE_URL = 'http://localhost:8081'

/**
 * Custom error thrown when an HTTP request fails or returns a non-OK status.
 */
export class ApiError extends Error {
	public readonly status: number
	public readonly details?: ErrorResponseDto

	/**
	 * Creates a new ApiError instance.
	 */
	constructor(message: string, status: number, details?: ErrorResponseDto) {
		super(message)
		this.name = 'ApiError'
		this.status = status
		this.details = details
	}
}

/**
 * Resolves the configured backend base URL without trailing slashes.
 */
function getBaseUrl(): string {
	const configuredUrl = import.meta.env.VITE_API_BASE_URL as string | undefined
	const rawUrl = configuredUrl && configuredUrl.trim().length > 0 ? configuredUrl.trim() : DEFAULT_BASE_URL
	return rawUrl.replace(/\/+$/, '')
}

/**
 * Builds request headers with JSON content type and optional bearer token.
 */
function buildHeaders(customHeaders?: HeadersInit, token?: string | null): Headers {
	const headers = new Headers(customHeaders)
	if (!headers.has('Content-Type')) {
		headers.set('Content-Type', 'application/json')
	}
	if (token && !headers.has('Authorization')) {
		headers.set('Authorization', `Bearer ${token}`)
	}
	return headers
}

export interface RequestOptions extends Omit<RequestInit, 'headers'> {
	headers?: HeadersInit
	token?: string | null
}

/**
 * Executes a typed HTTP request against the backend API.
 */
export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
	const normalizedPath = path.startsWith('/') ? path : `/${path}`
	const url = `${getBaseUrl()}${normalizedPath}`
	const headers = buildHeaders(options.headers, options.token)

	let response: Response
	try {
		response = await fetch(url, {
			...options,
			headers
		})
	} catch {
		throw new ApiError('Network request failed while contacting the backend API.', 0)
	}

	if (!response.ok) {
		let errorBody: ErrorResponseDto | undefined
		const contentType = response.headers.get('content-type') ?? ''

		if (contentType.includes('application/json')) {
			try {
				errorBody = (await response.json()) as ErrorResponseDto
			} catch {
				errorBody = undefined
			}
		}

		const message =
			errorBody?.message ??
			errorBody?.error ??
			`Request failed with HTTP status ${response.status}.`

		throw new ApiError(message, response.status, errorBody)
	}

	if (response.status === 204) {
		return undefined as T
	}

	const text = await response.text()
	if (!text) {
		return undefined as T
	}

	return JSON.parse(text) as T
}
