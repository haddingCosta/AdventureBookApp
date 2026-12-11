<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useBooksStore } from '@/stores/booksStore'
import { useUserStore } from '@/stores/userStore'
import { BookLevel } from '@/types/enums'
import type { AdventureImportDto, BookResponseDto } from '@/types/models'

const router = useRouter()
const booksStore = useBooksStore()
const userStore = useUserStore()

const showCreateForm = ref(false)
const showImportForm = ref(false)
const importJsonText = ref('')
const localValidationError = ref<string | null>(null)

const newBookForm = reactive({
	title: '',
	author: '',
	level: BookLevel.EASY,
	initialHealth: 100,
})

const bookLevels = Object.values(BookLevel)

const visibleBooks = computed(() => {
	if (userStore.isAdmin) {
		return booksStore.books
	}
	return booksStore.publishedBooks
})

onMounted(async () => {
	await booksStore.fetchBooks(0, 50)
})

/**
 * Navigates to the interactive gameplay screen for the selected book.
 */
function playBook(bookId: string): void {
	router.push({ name: 'play-book', params: { bookId } })
}

/**
 * Navigates to the book editor screen for administrators.
 */
function editBook(bookId: string): void {
	router.push({ name: 'edit-book', params: { bookId } })
}

/**
 * Submits the new book creation form.
 */
async function submitCreateBook(): Promise<void> {
	localValidationError.value = null
	if (!newBookForm.title.trim() || !newBookForm.author.trim()) {
		localValidationError.value = 'Title and author are required.'
		return
	}
	if (newBookForm.initialHealth <= 0) {
		localValidationError.value = 'Initial health must be greater than zero.'
		return
	}

	const created = await booksStore.handleCreateBook({
		title: newBookForm.title.trim(),
		author: newBookForm.author.trim(),
		level: newBookForm.level,
		initialHealth: newBookForm.initialHealth,
	})

	if (created) {
		newBookForm.title = ''
		newBookForm.author = ''
		newBookForm.level = BookLevel.EASY
		newBookForm.initialHealth = 100
		showCreateForm.value = false
	}
}

/**
 * Parses and imports a full adventure definition from JSON input.
 */
async function submitImportJson(): Promise<void> {
	localValidationError.value = null
	if (!importJsonText.value.trim()) {
		localValidationError.value = 'Please paste a valid JSON payload.'
		return
	}

	let parsed: AdventureImportDto
	try {
		parsed = JSON.parse(importJsonText.value) as AdventureImportDto
	} catch {
		localValidationError.value = 'Invalid JSON format.'
		return
	}

	const imported = await booksStore.handleImportAdventure(parsed)
	if (imported) {
		importJsonText.value = ''
		showImportForm.value = false
	}
}

/**
 * Prompts confirmation before deleting an adventure book.
 */
async function confirmDeleteBook(book: BookResponseDto): Promise<void> {
	const confirmed = window.confirm(`Delete "${book.title}" permanently?`)
	if (!confirmed) {
		return
	}
	await booksStore.handleDeleteBook(book.id)
}
</script>

<template>
	<section class="books-view">
		<div class="view-header">
			<div>
				<h1>Adventure Books</h1>
				<p class="subtitle">Choose a published book to start your adventure.</p>
			</div>

			<div v-if="userStore.isAdmin" class="admin-actions">
				<button type="button" class="btn-primary" @click="showCreateForm = !showCreateForm">
					{{ showCreateForm ? 'Cancel New Book' : '+ New Book' }}
				</button>
				<button
					type="button"
					class="btn-secondary"
					@click="showImportForm = !showImportForm"
				>
					{{ showImportForm ? 'Cancel Import' : 'Import JSON' }}
				</button>
			</div>
		</div>

		<p v-if="localValidationError" class="alert-error">{{ localValidationError }}</p>
		<p v-if="booksStore.error" class="alert-error">{{ booksStore.error }}</p>

		<form
			v-if="showCreateForm && userStore.isAdmin"
			class="panel-card"
			@submit.prevent="submitCreateBook"
		>
			<h2>Create Adventure Book</h2>
			<div class="form-grid">
				<label>
					<span>Title</span>
					<input
						v-model="newBookForm.title"
						type="text"
						required
						placeholder="The Dark Cavern"
					/>
				</label>

				<label>
					<span>Author</span>
					<input
						v-model="newBookForm.author"
						type="text"
						required
						placeholder="Author name"
					/>
				</label>

				<label>
					<span>Difficulty Level</span>
					<select v-model="newBookForm.level">
						<option v-for="level in bookLevels" :key="level" :value="level">
							{{ level }}
						</option>
					</select>
				</label>

				<label>
					<span>Initial Health</span>
					<input
						v-model.number="newBookForm.initialHealth"
						type="number"
						min="1"
						required
					/>
				</label>
			</div>

			<div class="form-actions">
				<button type="submit" class="btn-primary" :disabled="booksStore.loading">
					Save Book
				</button>
			</div>
		</form>

		<form
			v-if="showImportForm && userStore.isAdmin"
			class="panel-card"
			@submit.prevent="submitImportJson"
		>
			<h2>Import Adventure JSON</h2>
			<label>
				<span>AdventureImportDto JSON</span>
				<textarea
					v-model="importJsonText"
					rows="8"
					placeholder='{"title":"...","level":"EASY","author":"...","initialHealth":100,"sections":[]}'
				></textarea>
			</label>
			<div class="form-actions">
				<button type="submit" class="btn-primary" :disabled="booksStore.loading">
					Import Adventure
				</button>
			</div>
		</form>

		<p v-if="booksStore.loading" class="status-text">Loading books...</p>

		<div v-else-if="visibleBooks.length === 0" class="empty-state">
			<p>No adventure books available yet.</p>
		</div>

		<div v-else class="books-grid">
			<article v-for="book in visibleBooks" :key="book.id" class="book-card">
				<div class="book-card-header">
					<span class="badge-level">{{ book.level }}</span>
					<span
						v-if="userStore.isAdmin"
						class="badge-status"
						:class="book.published ? 'published' : 'draft'"
					>
						{{ book.published ? 'Published' : 'Draft' }}
					</span>
				</div>

				<h2>{{ book.title }}</h2>
				<p class="book-meta">Author: {{ book.author }}</p>
				<p class="book-meta">Initial Health: {{ book.initialHealth }} HP</p>

				<div class="card-actions">
					<button
						type="button"
						class="btn-primary"
						:disabled="!book.published"
						@click="playBook(book.id)"
					>
						Play
					</button>

					<template v-if="userStore.isAdmin">
						<button type="button" class="btn-secondary" @click="editBook(book.id)">
							Edit
						</button>
						<button
							type="button"
							class="btn-secondary"
							@click="booksStore.toggleBookPublish(book)"
						>
							{{ book.published ? 'Unpublish' : 'Publish' }}
						</button>
						<button type="button" class="btn-danger" @click="confirmDeleteBook(book)">
							Delete
						</button>
					</template>
				</div>
			</article>
		</div>
	</section>
</template>

<style scoped>
.view-header {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
	gap: 1rem;
	margin-bottom: 1.5rem;
}

.subtitle {
	color: #64748b;
	margin-top: 0.25rem;
}

.admin-actions {
	display: flex;
	gap: 0.5rem;
}

.panel-card {
	background: #ffffff;
	border: 1px solid #e2e8f0;
	border-radius: 8px;
	padding: 1.25rem;
	margin-bottom: 1.5rem;
}

.form-grid {
	display: grid;
	grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
	gap: 1rem;
	margin-top: 0.75rem;
}

label {
	display: flex;
	flex-direction: column;
	gap: 0.35rem;
	font-size: 0.9rem;
	font-weight: 500;
}

input,
select,
textarea {
	padding: 0.5rem 0.65rem;
	border: 1px solid #cbd5e1;
	border-radius: 6px;
	font: inherit;
}

.form-actions {
	margin-top: 1rem;
	display: flex;
	justify-content: flex-end;
}

.books-grid {
	display: grid;
	grid-template-columns: repeat(auto-fill, minmax(290px, 1fr));
	gap: 1.25rem;
}

.book-card {
	background: #ffffff;
	border: 1px solid #e2e8f0;
	border-radius: 8px;
	padding: 1.25rem;
	display: flex;
	flex-direction: column;
	gap: 0.5rem;
}

.book-card-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.badge-level,
.badge-status {
	font-size: 0.75rem;
	font-weight: 700;
	padding: 0.2rem 0.55rem;
	border-radius: 999px;
}

.badge-level {
	background-color: #e0f2fe;
	color: #0369a1;
}

.badge-status.published {
	background-color: #dcfce7;
	color: #15803d;
}

.badge-status.draft {
	background-color: #fef3c7;
	color: #b45309;
}

.book-meta {
	font-size: 0.9rem;
	color: #475569;
	margin: 0;
}

.card-actions {
	margin-top: auto;
	padding-top: 0.75rem;
	display: flex;
	flex-wrap: wrap;
	gap: 0.5rem;
}

button {
	padding: 0.45rem 0.85rem;
	border-radius: 6px;
	border: none;
	font-weight: 600;
	cursor: pointer;
}

button:disabled {
	opacity: 0.5;
	cursor: not-allowed;
}

.btn-primary {
	background-color: #2563eb;
	color: #ffffff;
}

.btn-secondary {
	background-color: #e2e8f0;
	color: #1e293b;
}

.btn-danger {
	background-color: #fee2e2;
	color: #b91c1c;
}

.alert-error {
	background-color: #fee2e2;
	color: #991b1b;
	padding: 0.75rem 1rem;
	border-radius: 6px;
	margin-bottom: 1rem;
}

.empty-state,
.status-text {
	color: #64748b;
	padding: 1rem 0;
}
</style>
<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useBooksStore } from '@/stores/booksStore'
import { useUserStore } from '@/stores/userStore'
import { BookLevel } from '@/types/enums'
import type { AdventureImportDto, BookResponseDto } from '@/types/models'

const router = useRouter()
const booksStore = useBooksStore()
const userStore = useUserStore()

const searchQuery = ref('')
const selectedLevel = ref<BookLevel | 'ALL'>('ALL')
const showCreateModal = ref(false)
const showImportModal = ref(false)
const importJsonText = ref('')
const localError = ref<string | null>(null)

const bookLevels = Object.values(BookLevel)

const createForm = reactive({
	title: '',
	author: '',
	level: BookLevel.MEDIUM,
	initialHealth: 100
})

const sourceBooks = computed(() => {
	return userStore.isAdmin ? booksStore.books : booksStore.publishedBooks
})

const filteredBooks = computed(() => {
	const query = searchQuery.value.trim().toLowerCase()
	return sourceBooks.value.filter((book) => {
		const matchesLevel = selectedLevel.value === 'ALL' || book.level === selectedLevel.value
		const matchesQuery =
			!query ||
			book.title.toLowerCase().includes(query) ||
			book.author.toLowerCase().includes(query)
		return matchesLevel && matchesQuery
	})
})

onMounted(async () => {
	await booksStore.fetchBooks(0, 50)
})

/**
 * Selects or clears a difficulty level filter chip.
 */
function toggleLevelFilter(level: BookLevel): void {
	selectedLevel.value = selectedLevel.value === level ? 'ALL' : level
}

/**
 * Starts a quest by opening the interactive game screen.
 */
function beginQuest(bookId: string): void {
	router.push({ name: 'play-book', params: { bookId } })
}

/**
 * Opens the section and option editor for a book.
 */
function openEditor(bookId: string): void {
	router.push({ name: 'edit-book', params: { bookId } })
}

/**
 * Creates a new adventure book from the admin form.
 */
async function submitCreateBook(): Promise<void> {
	localError.value = null
	if (!createForm.title.trim() || !createForm.author.trim()) {
		localError.value = 'Title and author are required.'
		return
	}

	const created = await booksStore.handleCreateBook({
		title: createForm.title.trim(),
		author: createForm.author.trim(),
		level: createForm.level,
		initialHealth: createForm.initialHealth
	})

	if (created) {
		createForm.title = ''
		createForm.author = ''
		createForm.level = BookLevel.MEDIUM
		createForm.initialHealth = 100
		showCreateModal.value = false
	}
}

/**
 * Parses and imports an adventure JSON payload.
 */
async function submitImportJson(): Promise<void> {
	localError.value = null
	if (!importJsonText.value.trim()) {
		localError.value = 'Please paste a JSON adventure payload.'
		return
	}

	let parsed: AdventureImportDto
	try {
		parsed = JSON.parse(importJsonText.value) as AdventureImportDto
	} catch {
		localError.value = 'Invalid JSON structure.'
		return
	}

	const imported = await booksStore.handleImportAdventure(parsed)
	if (imported) {
		importJsonText.value = ''
		showImportModal.value = false
	}
}

/**
 * Deletes a book after confirmation.
 */
async function removeBook(book: BookResponseDto): Promise<void> {
	const confirmed = window.confirm(`Delete "${book.title}"?`)
	if (!confirmed) {
		return
	}
	await booksStore.handleDeleteBook(book.id)
}
</script>

<template>
	<div class="library-page">
		<section class="hero-banner">
			<div class="hero-content">
				<h1 class="hero-title">
					<span class="sparkle">&#10022;</span>
					Adventure Awaits
					<span class="sparkle">&#10022;</span>
				</h1>
				<p class="hero-subtitle">
					Embark on epic quests where every choice shapes your destiny. Explore mystical
					realms, face perilous trials, and become the hero of your own story.
				</p>
				<div class="hero-badge">
					<span>&#128214; {{ sourceBooks.length }} Adventures Available</span>
					<span class="sparkle-sm">&#10024;</span>
				</div>
			</div>
		</section>

		<section class="library-container">
			<div class="library-heading">
				<h2 class="library-title">&#128218; The Adventure Library</h2>
				<p class="library-subtitle">
					Choose your next adventure from our collection of interactive tales. Each book
					offers unique paths and multiple outcomes based on your choices.
				</p>

				<div v-if="userStore.isAdmin" class="admin-toolbar">
					<button
						type="button"
						class="btn-outline"
						@click="showCreateModal = !showCreateModal"
					>
						{{ showCreateModal ? 'Close Create Form' : '+ New Adventure' }}
					</button>
					<button
						type="button"
						class="btn-outline"
						@click="showImportModal = !showImportModal"
					>
						{{ showImportModal ? 'Close JSON Import' : 'Import JSON' }}
					</button>
				</div>
			</div>

			<p v-if="localError" class="alert-error">{{ localError }}</p>
			<p v-if="booksStore.error" class="alert-error">{{ booksStore.error }}</p>

			<form
				v-if="showCreateModal && userStore.isAdmin"
				class="admin-panel"
				@submit.prevent="submitCreateBook"
			>
				<h3>Create Adventure Book</h3>
				<div class="admin-grid">
					<label>
						<span>Title</span>
						<input
							v-model="createForm.title"
							type="text"
							required
							placeholder="The Crystal Caverns"
						/>
					</label>
					<label>
						<span>Author</span>
						<input
							v-model="createForm.author"
							type="text"
							required
							placeholder="Elena Brightwater"
						/>
					</label>
					<label>
						<span>Level</span>
						<select v-model="createForm.level">
							<option v-for="lvl in bookLevels" :key="lvl" :value="lvl">
								{{ lvl }}
							</option>
						</select>
					</label>
					<label>
						<span>Initial Health</span>
						<input
							v-model.number="createForm.initialHealth"
							type="number"
							min="1"
							required
						/>
					</label>
				</div>
				<div class="admin-panel-actions">
					<button type="submit" class="btn-gold" :disabled="booksStore.loading">
						Create Book
					</button>
				</div>
			</form>

			<form
				v-if="showImportModal && userStore.isAdmin"
				class="admin-panel"
				@submit.prevent="submitImportJson"
			>
				<h3>Import Adventure JSON</h3>
				<textarea
					v-model="importJsonText"
					rows="7"
					placeholder='{"title":"...","level":"MEDIUM","author":"...","initialHealth":100,"sections":[]}'
				></textarea>
				<div class="admin-panel-actions">
					<button type="submit" class="btn-gold" :disabled="booksStore.loading">
						Import Adventure
					</button>
				</div>
			</form>

			<div class="search-wrapper">
				<span class="search-icon">&#128269;</span>
				<input
					v-model="searchQuery"
					type="search"
					class="search-input"
					placeholder="Search adventures by title or author..."
				/>
			</div>

			<div class="filter-bar">
				<span class="filter-label">&#9661; Filters:</span>
				<button
					type="button"
					class="filter-chip"
					:class="{ active: selectedLevel === 'ALL' }"
					@click="selectedLevel = 'ALL'"
				>
					All Levels
				</button>
				<button
					v-for="level in bookLevels"
					:key="level"
					type="button"
					class="filter-chip"
					:class="{ active: selectedLevel === level }"
					@click="toggleLevelFilter(level)"
				>
					{{ level }}
				</button>
			</div>

			<p v-if="booksStore.loading" class="muted-center">Loading adventures...</p>

			<div v-else-if="filteredBooks.length === 0" class="empty-box">
				No adventures match your current filters.
			</div>

			<div v-else class="books-grid">
				<article v-for="book in filteredBooks" :key="book.id" class="quest-card">
					<div class="quest-card-top">
						<h3 class="quest-title">{{ book.title }}</h3>
						<p class="quest-author">by {{ book.author }}</p>
					</div>

					<p class="quest-excerpt">
						Step into <strong>{{ book.title }}</strong> and test your decisions across
						branching paths. Begin your expedition with {{ book.initialHealth }} health
						points and survive to the end.
					</p>

					<div class="quest-meta-row">
						<span class="level-tag" :class="book.level.toLowerCase()">
							{{ book.level }}
						</span>
						<span class="health-tag">{{ book.initialHealth }} HP</span>
						<span
							v-if="userStore.isAdmin"
							class="status-tag"
							:class="book.published ? 'pub' : 'draft'"
						>
							{{ book.published ? 'Published' : 'Draft' }}
						</span>
					</div>

					<button
						type="button"
						class="btn-begin-quest"
						:disabled="!book.published"
						@click="beginQuest(book.id)"
					>
						&#10025; Begin Quest
					</button>

					<div v-if="userStore.isAdmin" class="admin-card-actions">
						<button type="button" class="btn-mini" @click="openEditor(book.id)">
							Edit
						</button>
						<button
							type="button"
							class="btn-mini"
							@click="booksStore.toggleBookPublish(book)"
						>
							{{ book.published ? 'Unpublish' : 'Publish' }}
						</button>
						<button type="button" class="btn-mini-danger" @click="removeBook(book)">
							Delete
						</button>
					</div>
				</article>
			</div>
		</section>
	</div>
</template>

<style scoped>
.hero-banner {
	background: linear-gradient(135deg, var(--hero-brown-dark) 0%, var(--hero-brown-mid) 100%);
	color: #fff8eb;
	padding: 3.5rem 1.5rem;
	text-align: center;
	border-bottom: 1px solid rgba(217, 155, 38, 0.35);
}

.hero-content {
	max-width: 740px;
	margin: 0 auto;
}

.hero-title {
	margin: 0 0 0.9rem;
	font-size: clamp(2.1rem, 4vw, 3rem);
	font-weight: 700;
	color: #f6d38a;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 0.75rem;
}

.sparkle {
	color: var(--accent-gold);
	font-size: 1.5rem;
}

.hero-subtitle {
	margin: 0 auto 1.5rem;
	max-width: 620px;
	color: #ede1cf;
	font-size: 1rem;
	line-height: 1.6;
}

.hero-badge {
	display: inline-flex;
	align-items: center;
	gap: 0.5rem;
	padding: 0.45rem 1rem;
	border-radius: 999px;
	background-color: rgba(255, 248, 235, 0.12);
	border: 1px solid rgba(246, 211, 138, 0.35);
	font-size: 0.85rem;
	color: #f9ebd2;
}

.library-container {
	max-width: 1120px;
	margin: 0 auto;
	padding: 2.5rem 1.5rem 3.5rem;
}

.library-heading {
	text-align: center;
	margin-bottom: 1.75rem;
}

.library-title {
	margin: 0 0 0.5rem;
	font-size: 1.9rem;
	color: var(--ink-primary);
}

.library-subtitle {
	margin: 0 auto;
	max-width: 640px;
	color: var(--ink-secondary);
	font-size: 0.96rem;
	line-height: 1.55;
}

.admin-toolbar {
	margin-top: 1rem;
	display: flex;
	justify-content: center;
	gap: 0.65rem;
}

.admin-panel {
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	border-radius: 12px;
	padding: 1.25rem;
	margin-bottom: 1.5rem;
}

.admin-panel h3 {
	margin: 0 0 0.85rem;
	font-size: 1.15rem;
}

.admin-grid {
	display: grid;
	grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
	gap: 0.9rem;
}

label {
	display: flex;
	flex-direction: column;
	gap: 0.3rem;
	font-size: 0.86rem;
	font-weight: 600;
	color: var(--ink-secondary);
}

input,
select,
textarea {
	border: 1px solid var(--border-soft);
	border-radius: 8px;
	padding: 0.55rem 0.75rem;
	font: inherit;
	background-color: var(--bg-surface);
	color: var(--ink-primary);
}

.admin-panel-actions {
	margin-top: 1rem;
	display: flex;
	justify-content: flex-end;
}

.search-wrapper {
	position: relative;
	max-width: 540px;
	margin: 0 auto 1rem;
}

.search-icon {
	position: absolute;
	left: 0.95rem;
	top: 50%;
	transform: translateY(-50%);
	color: var(--ink-muted);
	pointer-events: none;
}

.search-input {
	width: 100%;
	padding: 0.65rem 1rem 0.65rem 2.4rem;
	border-radius: 999px;
	border: 1px solid var(--border-soft);
	background-color: var(--bg-surface);
	box-shadow: 0 1px 3px rgba(44, 36, 27, 0.04);
}

.filter-bar {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	justify-content: center;
	gap: 0.45rem;
	margin-bottom: 2rem;
}

.filter-label {
	font-size: 0.82rem;
	color: var(--ink-muted);
	margin-right: 0.25rem;
}

.filter-chip {
	border: 1px solid var(--border-soft);
	background-color: var(--bg-surface);
	color: var(--ink-secondary);
	border-radius: 999px;
	padding: 0.3rem 0.75rem;
	font-size: 0.8rem;
	font-weight: 600;
	cursor: pointer;
	transition: all 0.15s ease;
}

.filter-chip.active {
	background-color: var(--accent-gold-soft);
	border-color: var(--accent-gold);
	color: var(--hero-brown-dark);
}

.books-grid {
	display: grid;
	grid-template-columns: repeat(auto-fill, minmax(310px, 1fr));
	gap: 1.5rem;
}

.quest-card {
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	border-radius: 14px;
	padding: 1.5rem;
	display: flex;
	flex-direction: column;
	gap: 0.9rem;
	box-shadow: 0 2px 8px rgba(44, 36, 27, 0.04);
	transition: transform 0.16s ease, box-shadow 0.16s ease;
}

.quest-card:hover {
	transform: translateY(-2px);
	box-shadow: 0 8px 20px rgba(44, 36, 27, 0.08);
}

.quest-title {
	margin: 0;
	font-size: 1.35rem;
	color: var(--ink-primary);
}

.quest-author {
	margin: 0.2rem 0 0;
	font-size: 0.85rem;
	font-style: italic;
	color: var(--ink-muted);
}

.quest-excerpt {
	margin: 0;
	font-size: 0.9rem;
	line-height: 1.55;
	color: var(--ink-secondary);
}

.quest-meta-row {
	display: flex;
	flex-wrap: wrap;
	gap: 0.45rem;
	margin-top: auto;
	padding-top: 0.35rem;
}

.level-tag,
.health-tag,
.status-tag {
	font-size: 0.74rem;
	font-weight: 700;
	padding: 0.2rem 0.6rem;
	border-radius: 999px;
}

.level-tag.easy {
	background-color: var(--success-soft);
	color: var(--success-ink);
}

.level-tag.medium {
	background-color: var(--accent-gold-soft);
	color: #8c5c08;
}

.level-tag.hard,
.level-tag.nightmare {
	background-color: var(--danger-soft);
	color: var(--danger-ink);
}

.health-tag {
	background-color: #f3efe6;
	color: var(--ink-secondary);
}

.status-tag.pub {
	background-color: var(--success-soft);
	color: var(--success-ink);
}

.status-tag.draft {
	background-color: #f3efe6;
	color: var(--ink-muted);
}

.btn-begin-quest {
	width: 100%;
	background-color: var(--accent-gold);
	color: #ffffff;
	border: none;
	border-radius: 8px;
	padding: 0.65rem 1rem;
	font-size: 0.92rem;
	font-weight: 700;
	cursor: pointer;
	transition: background-color 0.15s ease;
}

.btn-begin-quest:hover:not(:disabled) {
	background-color: var(--accent-gold-hover);
}

.btn-begin-quest:disabled {
	opacity: 0.45;
	cursor: not-allowed;
}

.admin-card-actions {
	display: flex;
	gap: 0.4rem;
	padding-top: 0.4rem;
	border-top: 1px dashed var(--border-soft);
}

.btn-outline,
.btn-gold,
.btn-mini,
.btn-mini-danger {
	border-radius: 7px;
	font-weight: 600;
	cursor: pointer;
}

.btn-outline {
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	color: var(--ink-primary);
	padding: 0.42rem 0.85rem;
	font-size: 0.84rem;
}

.btn-gold {
	background-color: var(--accent-gold);
	border: none;
	color: #ffffff;
	padding: 0.5rem 1rem;
}

.btn-mini {
	flex: 1;
	background-color: #f6f2ea;
	border: 1px solid var(--border-soft);
	color: var(--ink-primary);
	padding: 0.3rem 0.5rem;
	font-size: 0.78rem;
}

.btn-mini-danger {
	background-color: var(--danger-soft);
	border: none;
	color: var(--danger-ink);
	padding: 0.3rem 0.55rem;
	font-size: 0.78rem;
}

.alert-error {
	background-color: var(--danger-soft);
	color: var(--danger-ink);
	padding: 0.75rem 1rem;
	border-radius: 8px;
	margin-bottom: 1rem;
}

.muted-center,
.empty-box {
	text-align: center;
	color: var(--ink-muted);
	padding: 2rem 1rem;
}
</style>
