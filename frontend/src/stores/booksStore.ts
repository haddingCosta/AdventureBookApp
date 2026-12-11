import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { ApiError } from '@/api/http'
import {
	createBook,
	deleteBook,
	getBookById,
	getBooks,
	importAdventureBook,
	publishBook,
	unpublishBook,
	updateBook,
} from '@/api/booksApi'
import {
	addSectionOption,
	createOptionConsequence,
	createSection,
	deleteOptionConsequence,
	deleteSectionOption,
	getSectionsByBook,
	updateSection,
	updateSectionOption,
} from '@/api/sectionsApi'
import { useUserStore } from './userStore'
import type {
	AdventureImportDto,
	BookResponseDto,
	BookSectionDto,
	CreateBookRequestDto,
	CreateChoiceRequestDto,
	CreateConsequenceRequestDto,
	CreateSectionRequestDto,
	UpdateBookRequestDto,
	UpdateOptionRequestDto,
	UpdateSectionRequestDto,
	UUID,
} from '@/types/models'

/**
 * Manages adventure books catalog, book metadata editing, and section/option authoring.
 */
export const useBooksStore = defineStore('books', () => {
	const userStore = useUserStore()

	const books = ref<BookResponseDto[]>([])
	const selectedBook = ref<BookResponseDto | null>(null)
	const sections = ref<BookSectionDto[]>([])
	const totalElements = ref(0)
	const totalPages = ref(0)
	const currentPage = ref(0)
	const loading = ref(false)
	const error = ref<string | null>(null)

	const publishedBooks = computed(() => books.value.filter((book) => book.published))

	/**
	 * Loads a paginated list of adventure books.
	 */
	async function fetchBooks(page = 0, size = 20): Promise<void> {
		loading.value = true
		error.value = null
		try {
			const response = await getBooks(
				{ page, size, sort: 'title,asc' },
				userStore.accessToken,
			)
			books.value = response.content
			totalElements.value = response.totalElements
			totalPages.value = response.totalPages
			currentPage.value = response.number
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while loading books.'
		} finally {
			loading.value = false
		}
	}

	/**
	 * Loads a single book and its sections by book identifier.
	 */
	async function fetchBookDetails(bookId: UUID): Promise<void> {
		loading.value = true
		error.value = null
		try {
			const [book, sectionPage] = await Promise.all([
				getBookById(bookId, userStore.accessToken),
				getSectionsByBook(
					bookId,
					{ page: 0, size: 200, sort: 'number,asc' },
					userStore.accessToken,
				),
			])
			selectedBook.value = book
			sections.value = sectionPage.content
		} catch (err) {
			error.value =
				err instanceof ApiError
					? err.message
					: 'Unexpected error while loading book details.'
		} finally {
			loading.value = false
		}
	}

	/**
	 * Creates a new adventure book and appends it to the catalog state.
	 */
	async function handleCreateBook(
		payload: CreateBookRequestDto,
	): Promise<BookResponseDto | null> {
		loading.value = true
		error.value = null
		try {
			const created = await createBook(payload, userStore.accessToken)
			books.value = [...books.value, created]
			return created
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while creating book.'
			return null
		} finally {
			loading.value = false
		}
	}

	/**
	 * Updates an existing adventure book in both backend and local state.
	 */
	async function handleUpdateBook(
		bookId: UUID,
		payload: UpdateBookRequestDto,
	): Promise<BookResponseDto | null> {
		loading.value = true
		error.value = null
		try {
			const updated = await updateBook(bookId, payload, userStore.accessToken)
			books.value = books.value.map((book) => (book.id === bookId ? updated : book))
			if (selectedBook.value?.id === bookId) {
				selectedBook.value = updated
			}
			return updated
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while updating book.'
			return null
		} finally {
			loading.value = false
		}
	}

	/**
	 * Toggles the published status of an adventure book.
	 */
	async function toggleBookPublish(book: BookResponseDto): Promise<void> {
		loading.value = true
		error.value = null
		try {
			const updated = book.published
				? await unpublishBook(book.id, userStore.accessToken)
				: await publishBook(book.id, userStore.accessToken)
			books.value = books.value.map((item) => (item.id === book.id ? updated : item))
			if (selectedBook.value?.id === book.id) {
				selectedBook.value = updated
			}
		} catch (err) {
			error.value =
				err instanceof ApiError
					? err.message
					: 'Unexpected error while updating publication status.'
		} finally {
			loading.value = false
		}
	}

	/**
	 * Deletes a book by identifier and removes it from local state.
	 */
	async function handleDeleteBook(bookId: UUID): Promise<boolean> {
		loading.value = true
		error.value = null
		try {
			await deleteBook(bookId, userStore.accessToken)
			books.value = books.value.filter((book) => book.id !== bookId)
			if (selectedBook.value?.id === bookId) {
				selectedBook.value = null
				sections.value = []
			}
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while deleting book.'
			return false
		} finally {
			loading.value = false
		}
	}

	/**
	 * Imports a full adventure definition and refreshes the books list.
	 */
	async function handleImportAdventure(
		payload: AdventureImportDto,
	): Promise<BookResponseDto | null> {
		loading.value = true
		error.value = null
		try {
			const imported = await importAdventureBook(payload, userStore.accessToken)
			books.value = [...books.value, imported]
			return imported
		} catch (err) {
			error.value =
				err instanceof ApiError
					? err.message
					: 'Unexpected error while importing adventure.'
			return null
		} finally {
			loading.value = false
		}
	}

	/**
	 * Creates a section inside the currently selected book and refreshes sections.
	 */
	async function handleCreateSection(
		bookId: UUID,
		payload: CreateSectionRequestDto,
	): Promise<boolean> {
		loading.value = true
		error.value = null
		try {
			await createSection(bookId, payload, userStore.accessToken)
			await fetchBookDetails(bookId)
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while creating section.'
			return false
		} finally {
			loading.value = false
		}
	}

	/**
	 * Updates an existing section and refreshes the book sections list.
	 */
	async function handleUpdateSection(
		bookId: UUID,
		sectionId: UUID,
		payload: UpdateSectionRequestDto,
	): Promise<boolean> {
		loading.value = true
		error.value = null
		try {
			await updateSection(bookId, sectionId, payload, userStore.accessToken)
			await fetchBookDetails(bookId)
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while updating section.'
			return false
		} finally {
			loading.value = false
		}
	}

	/**
	 * Adds a new option to a section and refreshes the book sections list.
	 */
	async function handleAddOption(
		bookId: UUID,
		sectionId: UUID,
		payload: CreateChoiceRequestDto,
	): Promise<boolean> {
		loading.value = true
		error.value = null
		try {
			await addSectionOption(bookId, sectionId, payload, userStore.accessToken)
			await fetchBookDetails(bookId)
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while adding option.'
			return false
		} finally {
			loading.value = false
		}
	}

	/**
	 * Updates an existing option and refreshes the book sections list.
	 */
	async function handleUpdateOption(
		bookId: UUID,
		sectionId: UUID,
		optionId: UUID,
		payload: UpdateOptionRequestDto,
	): Promise<boolean> {
		loading.value = true
		error.value = null
		try {
			await updateSectionOption(bookId, sectionId, optionId, payload, userStore.accessToken)
			await fetchBookDetails(bookId)
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while updating option.'
			return false
		} finally {
			loading.value = false
		}
	}

	/**
	 * Deletes an option and refreshes the book sections list.
	 */
	async function handleDeleteOption(
		bookId: UUID,
		sectionId: UUID,
		optionId: UUID,
	): Promise<boolean> {
		loading.value = true
		error.value = null
		try {
			await deleteSectionOption(bookId, sectionId, optionId, userStore.accessToken)
			await fetchBookDetails(bookId)
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while deleting option.'
			return false
		} finally {
			loading.value = false
		}
	}

	/**
	 * Attaches a consequence to an option and refreshes the book sections list.
	 */
	async function handleAddConsequence(
		bookId: UUID,
		optionId: UUID,
		payload: CreateConsequenceRequestDto,
	): Promise<boolean> {
		loading.value = true
		error.value = null
		try {
			await createOptionConsequence(optionId, payload, userStore.accessToken)
			await fetchBookDetails(bookId)
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError ? err.message : 'Unexpected error while adding consequence.'
			return false
		} finally {
			loading.value = false
		}
	}

	/**
	 * Removes a consequence from an option and refreshes the book sections list.
	 */
	async function handleDeleteConsequence(
		bookId: UUID,
		optionId: UUID,
		consequenceId: UUID,
	): Promise<boolean> {
		loading.value = true
		error.value = null
		try {
			await deleteOptionConsequence(optionId, consequenceId, userStore.accessToken)
			await fetchBookDetails(bookId)
			return true
		} catch (err) {
			error.value =
				err instanceof ApiError
					? err.message
					: 'Unexpected error while deleting consequence.'
			return false
		} finally {
			loading.value = false
		}
	}

	return {
		books,
		selectedBook,
		sections,
		totalElements,
		totalPages,
		currentPage,
		loading,
		error,
		publishedBooks,
		fetchBooks,
		fetchBookDetails,
		handleCreateBook,
		handleUpdateBook,
		toggleBookPublish,
		handleDeleteBook,
		handleImportAdventure,
		handleCreateSection,
		handleUpdateSection,
		handleAddOption,
		handleUpdateOption,
		handleDeleteOption,
		handleAddConsequence,
		handleDeleteConsequence,
	}
})
