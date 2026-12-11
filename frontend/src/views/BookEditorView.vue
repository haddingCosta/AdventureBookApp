<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useBooksStore } from '@/stores/booksStore'
import { BookLevel, ConsequenceType, SectionType } from '@/types/enums'
import type { BookSectionDto, UUID } from '@/types/models'

const props = defineProps<{
	bookId: UUID
}>()

const router = useRouter()
const booksStore = useBooksStore()

const bookLevels = Object.values(BookLevel)
const sectionTypes = Object.values(SectionType)
const consequenceTypes = Object.values(ConsequenceType)

const feedbackMessage = ref<string | null>(null)
const editingSectionId = ref<UUID | null>(null)

const bookForm = reactive({
	title: '',
	author: '',
	level: BookLevel.EASY,
	initialHealth: 100
})

const newSectionForm = reactive({
	number: 1,
	text: '',
	type: SectionType.BEGIN
})

const editSectionForm = reactive({
	number: 1,
	text: '',
	type: SectionType.NODE
})

const newOptionForms = reactive<Record<UUID, { description: string; nextSectionId: string }>>({})
const newConsequenceForms = reactive<
	Record<UUID, { text: string; value: string; type: ConsequenceType }>
>({})

/**
 * Synchronizes local book form values when the loaded book changes.
 */
watch(
	() => booksStore.selectedBook,
	(book) => {
		if (!book) {
			return
		}
		bookForm.title = book.title
		bookForm.author = book.author
		bookForm.level = book.level
		bookForm.initialHealth = book.initialHealth
	},
	{ immediate: true }
)

/**
 * Suggests the next sequential section number after sections load.
 */
watch(
	() => booksStore.sections,
	(sections) => {
		const maxNumber = sections.reduce((max, sec) => Math.max(max, sec.number), 0)
		newSectionForm.number = maxNumber + 1
		if (sections.length > 0 && newSectionForm.type === SectionType.BEGIN) {
			newSectionForm.type = SectionType.NODE
		}
	},
	{ immediate: true }
)

onMounted(async () => {
	await booksStore.fetchBookDetails(props.bookId)
})

/**
 * Saves updates to the adventure book metadata.
 */
async function saveBookMetadata(): Promise<void> {
	feedbackMessage.value = null
	const updated = await booksStore.handleUpdateBook(props.bookId, {
		title: bookForm.title.trim(),
		author: bookForm.author.trim(),
		level: bookForm.level,
		initialHealth: bookForm.initialHealth
	})
	if (updated) {
		feedbackMessage.value = 'Book details updated.'
	}
}

/**
 * Creates a new narrative section inside the current book.
 */
async function createNewSection(): Promise<void> {
	feedbackMessage.value = null
	if (!newSectionForm.text.trim()) {
		return
	}

	const created = await booksStore.handleCreateSection(props.bookId, {
		number: newSectionForm.number,
		text: newSectionForm.text.trim(),
		type: newSectionForm.type
	})

	if (created) {
		newSectionForm.text = ''
		feedbackMessage.value = 'Section created.'
	}
}

/**
 * Opens inline editing for a given section.
 */
function startEditingSection(section: BookSectionDto): void {
	editingSectionId.value = section.id
	editSectionForm.number = section.number
	editSectionForm.text = section.text
	editSectionForm.type = section.type
}

/**
 * Cancels inline editing for a section.
 */
function cancelEditingSection(): void {
	editingSectionId.value = null
}

/**
 * Persists changes made to an existing section.
 */
async function saveSectionChanges(sectionId: UUID): Promise<void> {
	feedbackMessage.value = null
	const updated = await booksStore.handleUpdateSection(props.bookId, sectionId, {
		number: editSectionForm.number,
		text: editSectionForm.text.trim(),
		type: editSectionForm.type
	})
	if (updated) {
		editingSectionId.value = null
		feedbackMessage.value = 'Section updated.'
	}
}

/**
 * Ensures an option form state object exists for a given section ID.
 */
function getOptionForm(sectionId: UUID): { description: string; nextSectionId: string } {
	if (!newOptionForms[sectionId]) {
		newOptionForms[sectionId] = {
			description: '',
			nextSectionId: ''
		}
	}
	return newOptionForms[sectionId]
}

/**
 * Adds a new option to a section.
 */
async function addOptionToSection(sectionId: UUID): Promise<void> {
	feedbackMessage.value = null
	const form = getOptionForm(sectionId)
	if (!form.description.trim()) {
		return
	}

	const created = await booksStore.handleAddOption(props.bookId, sectionId, {
		description: form.description.trim(),
		nextSectionId: form.nextSectionId ? form.nextSectionId : null
	})

	if (created) {
		form.description = ''
		form.nextSectionId = ''
		feedbackMessage.value = 'Option added.'
	}
}

/**
 * Removes an option from a section.
 */
async function removeOption(sectionId: UUID, optionId: UUID): Promise<void> {
	feedbackMessage.value = null
	const removed = await booksStore.handleDeleteOption(props.bookId, sectionId, optionId)
	if (removed) {
		feedbackMessage.value = 'Option removed.'
	}
}

/**
 * Ensures a consequence form state object exists for a given option ID.
 */
function getConsequenceForm(
	optionId: UUID
): { text: string; value: string; type: ConsequenceType } {
	if (!newConsequenceForms[optionId]) {
		newConsequenceForms[optionId] = {
			text: '',
			value: '10',
			type: ConsequenceType.LOSE_HEALTH
		}
	}
	return newConsequenceForms[optionId]
}

/**
 * Attaches a new consequence to an option.
 */
async function addConsequenceToOption(optionId: UUID): Promise<void> {
	feedbackMessage.value = null
	const form = getConsequenceForm(optionId)
	if (!form.text.trim() || !form.value.trim()) {
		return
	}

	const created = await booksStore.handleAddConsequence(props.bookId, optionId, {
		text: form.text.trim(),
		value: form.value.trim(),
		type: form.type
	})

	if (created) {
		form.text = ''
		form.value = '10'
		feedbackMessage.value = 'Consequence added.'
	}
}

/**
 * Removes a consequence from an option.
 */
async function removeConsequence(optionId: UUID, consequenceId: UUID): Promise<void> {
	feedbackMessage.value = null
	const removed = await booksStore.handleDeleteConsequence(
		props.bookId,
		optionId,
		consequenceId
	)
	if (removed) {
		feedbackMessage.value = 'Consequence removed.'
	}
}
</script>

<template>
	<div class="editor-page">
		<section class="editor-container">
			<div class="editor-topbar">
				<button type="button" class="btn-back" @click="router.push({ name: 'books' })">
					&larr; Back to Library
				</button>
				<h1>Adventure Editor</h1>
			</div>

			<p v-if="feedbackMessage" class="alert-success">{{ feedbackMessage }}</p>
			<p v-if="booksStore.error" class="alert-error">{{ booksStore.error }}</p>

			<form class="parchment-card" @submit.prevent="saveBookMetadata">
				<h2>Book Metadata</h2>
				<div class="form-grid">
					<label>
						<span>Title</span>
						<input v-model="bookForm.title" type="text" required />
					</label>

					<label>
						<span>Author</span>
						<input v-model="bookForm.author" type="text" required />
					</label>

					<label>
						<span>Level</span>
						<select v-model="bookForm.level">
							<option v-for="level in bookLevels" :key="level" :value="level">
								{{ level }}
							</option>
						</select>
					</label>

					<label>
						<span>Initial Health</span>
						<input
							v-model.number="bookForm.initialHealth"
							type="number"
							min="1"
							required
						/>
					</label>
				</div>

				<div class="form-actions">
					<button type="submit" class="btn-gold" :disabled="booksStore.loading">
						Update Book
					</button>
				</div>
			</form>

			<form class="parchment-card" @submit.prevent="createNewSection">
				<h2>Add New Section</h2>
				<div class="form-grid">
					<label>
						<span>Section Number</span>
						<input v-model.number="newSectionForm.number" type="number" min="1" required />
					</label>

					<label>
						<span>Section Type</span>
						<select v-model="newSectionForm.type">
							<option v-for="type in sectionTypes" :key="type" :value="type">
								{{ type }}
							</option>
						</select>
					</label>
				</div>

				<label class="full-width">
					<span>Narrative Text</span>
					<textarea
						v-model="newSectionForm.text"
						rows="4"
						required
						placeholder="Describe the scene..."
					></textarea>
				</label>

				<div class="form-actions">
					<button type="submit" class="btn-gold" :disabled="booksStore.loading">
						Add Section
					</button>
				</div>
			</form>

			<div class="sections-list">
				<h2>Sections ({{ booksStore.sections.length }})</h2>

				<article
					v-for="section in booksStore.sections"
					:key="section.id"
					class="parchment-card"
				>
					<template v-if="editingSectionId === section.id">
						<div class="form-grid">
							<label>
								<span>Number</span>
								<input v-model.number="editSectionForm.number" type="number" min="1" />
							</label>
							<label>
								<span>Type</span>
								<select v-model="editSectionForm.type">
									<option v-for="type in sectionTypes" :key="type" :value="type">
										{{ type }}
									</option>
								</select>
							</label>
						</div>

						<label class="full-width">
							<span>Text</span>
							<textarea v-model="editSectionForm.text" rows="4"></textarea>
						</label>

						<div class="form-actions">
							<button
								type="button"
								class="btn-gold"
								@click="saveSectionChanges(section.id)"
							>
								Save Section
							</button>
							<button type="button" class="btn-back" @click="cancelEditingSection">
								Cancel
							</button>
						</div>
					</template>

					<template v-else>
						<div class="section-header">
							<div>
								<strong>Section #{{ section.number }}</strong>
								<span class="badge-type">{{ section.type }}</span>
							</div>
							<button
								type="button"
								class="btn-back"
								@click="startEditingSection(section)"
							>
								Edit Section
							</button>
						</div>

						<p class="section-text">{{ section.text }}</p>

						<div class="options-block">
							<h3>Options</h3>
							<ul v-if="section.options.length > 0" class="option-list">
								<li
									v-for="option in section.options"
									:key="option.id"
									class="option-card"
								>
									<div class="option-top">
										<div>
											<strong>{{ option.description }}</strong>
											<span class="target-hint">
												&rarr; Target Section ID:
												{{ option.nextSectionId ?? 'None' }}
											</span>
										</div>
										<button
											type="button"
											class="btn-danger"
											@click="removeOption(section.id, option.id)"
										>
											Delete Option
										</button>
									</div>

									<ul
										v-if="option.consequences.length > 0"
										class="consequence-list"
									>
										<li
											v-for="consequence in option.consequences"
											:key="consequence.id"
											class="consequence-row"
										>
											<span>
												[{{ consequence.type }}] {{ consequence.text }} ({{
													consequence.value
												}})
											</span>
											<button
												type="button"
												class="btn-danger-sm"
												@click="removeConsequence(option.id, consequence.id)"
											>
												Remove
											</button>
										</li>
									</ul>

									<form
										class="inline-form"
										@submit.prevent="addConsequenceToOption(option.id)"
									>
										<select v-model="getConsequenceForm(option.id).type">
											<option
												v-for="cType in consequenceTypes"
												:key="cType"
												:value="cType"
											>
												{{ cType }}
											</option>
										</select>
										<input
											v-model="getConsequenceForm(option.id).text"
											type="text"
											placeholder="Consequence text"
											required
										/>
										<input
											v-model="getConsequenceForm(option.id).value"
											type="text"
											placeholder="Value (e.g. 15)"
											required
										/>
										<button type="submit" class="btn-back">
											+ Consequence
										</button>
									</form>
								</li>
							</ul>

							<form
								class="inline-form"
								@submit.prevent="addOptionToSection(section.id)"
							>
								<input
									v-model="getOptionForm(section.id).description"
									type="text"
									placeholder="New choice description"
									required
								/>
								<select v-model="getOptionForm(section.id).nextSectionId">
									<option value="">-- Target Section --</option>
									<option
										v-for="target in booksStore.sections"
										:key="target.id"
										:value="target.id"
									>
										#{{ target.number }} ({{ target.type }})
									</option>
								</select>
								<button type="submit" class="btn-gold">+ Add Option</button>
							</form>
						</div>
					</template>
				</article>
			</div>
		</section>
	</div>
</template>

<style scoped>
.editor-page {
	padding: 1.75rem 1.25rem 3.5rem;
}

.editor-container {
	max-width: 920px;
	margin: 0 auto;
}

.editor-topbar {
	display: flex;
	align-items: center;
	gap: 1rem;
	margin-bottom: 1.5rem;
}

.editor-topbar h1 {
	margin: 0;
	font-size: 1.8rem;
	color: var(--ink-primary);
}

.parchment-card {
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	border-radius: 14px;
	padding: 1.5rem;
	margin-bottom: 1.25rem;
	box-shadow: 0 2px 8px rgba(44, 36, 27, 0.04);
}

.parchment-card h2 {
	margin: 0 0 0.75rem;
	font-size: 1.3rem;
}

.sections-list h2 {
	margin: 1.5rem 0 0.85rem;
	font-size: 1.45rem;
}

.form-grid {
	display: grid;
	grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
	gap: 1rem;
}

label {
	display: flex;
	flex-direction: column;
	gap: 0.35rem;
	font-size: 0.88rem;
	font-weight: 600;
	color: var(--ink-secondary);
}

.full-width {
	margin-top: 0.9rem;
}

input,
select,
textarea {
	padding: 0.5rem 0.7rem;
	border: 1px solid var(--border-soft);
	border-radius: 8px;
	font: inherit;
	background-color: var(--bg-surface);
	color: var(--ink-primary);
}

.form-actions {
	margin-top: 1rem;
	display: flex;
	gap: 0.55rem;
	justify-content: flex-end;
}

.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 0.5rem;
}

.badge-type {
	margin-left: 0.5rem;
	font-size: 0.74rem;
	font-weight: 700;
	padding: 0.16rem 0.55rem;
	border-radius: 999px;
	background-color: var(--accent-gold-soft);
	color: #8c5c08;
}

.section-text {
	white-space: pre-line;
	color: #3a3026;
	line-height: 1.65;
	margin-bottom: 1rem;
}

.options-block {
	border-top: 1px solid var(--border-soft);
	padding-top: 0.9rem;
}

.options-block h3 {
	margin: 0 0 0.5rem;
	font-size: 1.05rem;
}

.option-list,
.consequence-list {
	list-style: none;
	padding: 0;
	margin: 0.5rem 0 0.85rem;
	display: flex;
	flex-direction: column;
	gap: 0.6rem;
}

.option-card {
	background-color: var(--bg-card-subtle);
	border: 1px solid var(--border-soft);
	border-radius: 10px;
	padding: 0.85rem;
}

.option-top {
	display: flex;
	justify-content: space-between;
	align-items: center;
	gap: 0.5rem;
}

.target-hint {
	display: block;
	font-size: 0.8rem;
	color: var(--ink-muted);
	margin-top: 0.2rem;
}

.consequence-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	font-size: 0.85rem;
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	padding: 0.4rem 0.65rem;
	border-radius: 6px;
}

.inline-form {
	display: flex;
	flex-wrap: wrap;
	gap: 0.5rem;
	margin-top: 0.65rem;
}

button {
	border-radius: 8px;
	font-weight: 600;
	cursor: pointer;
}

.btn-gold {
	background-color: var(--accent-gold);
	border: none;
	color: #ffffff;
	padding: 0.48rem 0.9rem;
}

.btn-gold:hover:not(:disabled) {
	background-color: var(--accent-gold-hover);
}

.btn-back {
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	color: var(--ink-secondary);
	padding: 0.44rem 0.85rem;
	font-size: 0.85rem;
}

.btn-danger,
.btn-danger-sm {
	background-color: var(--danger-soft);
	border: none;
	color: var(--danger-ink);
	padding: 0.4rem 0.75rem;
	font-size: 0.82rem;
}

.btn-danger-sm {
	padding: 0.24rem 0.5rem;
	font-size: 0.76rem;
}

.alert-success {
	background-color: var(--success-soft);
	color: var(--success-ink);
	padding: 0.75rem 1rem;
	border-radius: 8px;
	margin-bottom: 1rem;
}

.alert-error {
	background-color: var(--danger-soft);
	color: var(--danger-ink);
	padding: 0.75rem 1rem;
	border-radius: 8px;
	margin-bottom: 1rem;
}
</style>
