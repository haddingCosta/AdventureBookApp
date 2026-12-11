import type { BookLevel, ConsequenceType, SectionType, UserType } from './enums'

/**
 * Unique identifier type representing a backend UUID string.
 */
export type UUID = string

/**
 * Represents a consequence attached to a section option.
 */
export interface ConsequenceDto {
	id: UUID
	text: string
	value: string
	type: ConsequenceType
}

/**
 * Represents a selectable option within a book section.
 */
export interface SectionOptionDto {
	id: UUID
	nextSectionId: UUID | null
	description: string
	consequences: ConsequenceDto[]
}

/**
 * Represents a narrative section of an adventure book.
 */
export interface BookSectionDto {
	id: UUID
	bookId: UUID
	number: number
	text: string
	type: SectionType
	options: SectionOptionDto[]
}

/**
 * Represents persisted gameplay progress for a user on a specific book.
 */
export interface UserProgressDto {
	id: UUID
	userId: UUID
	bookId: UUID
	sectionId: UUID
	health: number
}

/**
 * Payload used to import a complete adventure book with its sections.
 */
export interface AdventureImportDto {
	title: string
	level: BookLevel
	author: string
	initialHealth: number
	sections: CreateSectionRequestDto[]
}

/**
 * Response payload representing an adventure book.
 */
export interface BookResponseDto {
	id: UUID
	title: string
	level: BookLevel
	author: string
	initialHealth: number
	published: boolean
}

/**
 * Response payload representing the current section and player state during gameplay.
 */
export interface PlaySectionResponseDto {
	bookId: UUID
	sectionId: UUID
	sectionNumber: number
	text: string
	sectionType: SectionType
	health: number
	options: SectionOptionDto[]
}

/**
 * Cumulative playthrough statistics returned for a user.
 */
export interface ScoreResponseDto {
	id: UUID
	userId: UUID
	booksPlayed: number
	victories: number
	deaths: number
}

/**
 * Response payload representing a section and its available options.
 */
export interface SectionResponseDto {
	bookId: UUID
	sectionId: UUID
	sectionNumber: number
	text: string
	sectionType: SectionType
	options: SectionOptionDto[]
}

/**
 * Public representation of a user without sensitive credential fields.
 */
export interface UserResponseDto {
	id: UUID
	name: string
	username: string
	email: string
	type: UserType
}

/**
 * Payload for creating a new adventure book.
 */
export interface CreateBookRequestDto {
	title: string
	level: BookLevel
	author: string
	initialHealth: number
}

/**
 * Payload for updating an existing adventure book.
 */
export type UpdateBookRequestDto = CreateBookRequestDto

/**
 * Payload for creating a new choice/option on a section.
 */
export interface CreateChoiceRequestDto {
	nextSectionId: UUID | null
	description: string
}

/**
 * Payload for creating a consequence attached to a section option.
 */
export interface CreateConsequenceRequestDto {
	text: string
	value: string
	type: ConsequenceType
}

/**
 * Payload for creating a new book section.
 */
export interface CreateSectionRequestDto {
	number: number
	text: string
	type: SectionType
}

/**
 * Payload for updating an existing book section.
 */
export type UpdateSectionRequestDto = CreateSectionRequestDto

/**
 * Payload for registering a new user account.
 */
export interface CreateUserRequestDto {
	name: string
	username: string
	email: string
	password: string
	type: UserType
}

/**
 * Payload for submitting a player choice during gameplay.
 */
export interface MakeChoiceRequestDto {
	optionId: UUID
}

/**
 * Payload for updating an existing section option.
 */
export interface UpdateOptionRequestDto {
	nextSectionId: UUID | null
	description: string
}

/**
 * Standard error response returned by the backend API.
 */
export interface ErrorResponseDto {
	status?: number
	error?: string
	message?: string
	path?: string
	timestamp?: string
}

/**
 * Spring Data paginated response wrapper.
 */
export interface PageResponseDto<T> {
	content: T[]
	totalElements: number
	totalPages: number
	size: number
	number: number
	first: boolean
	last: boolean
	empty: boolean
}
