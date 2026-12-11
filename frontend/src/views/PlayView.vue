<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useBooksStore } from '@/stores/booksStore'
import { useGameplayStore } from '@/stores/gameplayStore'
import { ConsequenceType } from '@/types/enums'
import type { UUID } from '@/types/models'

const props = defineProps<{
	bookId: UUID
}>()

const router = useRouter()
const booksStore = useBooksStore()
const gameplayStore = useGameplayStore()

onMounted(async () => {
	if (!booksStore.selectedBook || booksStore.selectedBook.id !== props.bookId) {
		await booksStore.fetchBookDetails(props.bookId)
	}
	await gameplayStore.beginAdventure(props.bookId)
})

onUnmounted(() => {
	gameplayStore.resetGameplay()
})

/**
 * Submits a chosen option and advances the story state.
 */
async function handleChoose(optionId: UUID): Promise<void> {
	await gameplayStore.chooseOption(optionId)
}

/**
 * Restarts the quest from the beginning.
 */
async function handleRestart(): Promise<void> {
	await gameplayStore.beginAdventure(props.bookId)
}

/**
 * Navigates back to the adventure library screen.
 */
function handleBackToLibrary(): void {
	router.push({ name: 'books' })
}
</script>

<template>
	<div class="play-page">
		<div class="play-container">
			<header class="play-header-bar">
				<button type="button" class="btn-back" @click="handleBackToLibrary">
					&larr; Back to Library
				</button>

				<div class="play-book-heading">
					<span class="book-crest">&#128214;</span>
					<span>{{ booksStore.selectedBook?.title ?? 'Adventure Quest' }}</span>
				</div>

				<div v-if="gameplayStore.currentPlayState" class="play-status-badges">
					<span class="pill-section">
						Sec. {{ gameplayStore.currentPlayState.sectionNumber }}
					</span>
					<span
						class="pill-health"
						:class="{ critical: gameplayStore.currentPlayState.health <= 25 }"
					>
						&#10084; {{ gameplayStore.currentPlayState.health }} HP
					</span>
				</div>
			</header>

			<p v-if="gameplayStore.error" class="alert-error">{{ gameplayStore.error }}</p>

			<p
				v-if="gameplayStore.loading && !gameplayStore.currentPlayState"
				class="loading-msg"
			>
				Preparing your quest...
			</p>

			<article v-if="gameplayStore.currentPlayState" class="story-sheet">
				<h1 class="scene-title">Section {{ gameplayStore.currentPlayState.sectionNumber }}</h1>

				<div class="scene-prose">
					<p>{{ gameplayStore.currentPlayState.text }}</p>
				</div>

				<div v-if="gameplayStore.isDefeated" class="ending-card defeat">
					<h2>Your Journey Ends in Shadow</h2>
					<p>Your health has fallen to zero. Rise again and choose a different path.</p>
					<div class="ending-actions">
						<button type="button" class="btn-gold" @click="handleRestart">
							Begin Quest Again
						</button>
						<button type="button" class="btn-back" @click="handleBackToLibrary">
							Back to Library
						</button>
					</div>
				</div>

				<div v-else-if="gameplayStore.isCompleted" class="ending-card victory">
					<h2>Quest Complete!</h2>
					<p>
						You reached the end of the tale with
						<strong>{{ gameplayStore.currentPlayState.health }} HP</strong> remaining.
					</p>
					<div class="ending-actions">
						<button type="button" class="btn-gold" @click="handleRestart">
							Play Again
						</button>
						<button type="button" class="btn-back" @click="handleBackToLibrary">
							Back to Library
						</button>
					</div>
				</div>

				<section v-else class="choices-block">
					<h2 class="choices-heading">What do you choose?</h2>

					<div class="choices-stack">
						<button
							v-for="(option, index) in gameplayStore.currentPlayState.options"
							:key="option.id"
							type="button"
							class="choice-card"
							:disabled="gameplayStore.loading"
							@click="handleChoose(option.id)"
						>
							<span class="choice-number">{{ index + 1 }}</span>

							<span class="choice-body">
								<span class="choice-title">{{ option.description }}</span>

								<span
									v-if="option.consequences && option.consequences.length > 0"
									class="choice-consequences"
								>
									<span
										v-for="consequence in option.consequences"
										:key="consequence.id"
										class="consequence-pill"
										:class="
											consequence.type === ConsequenceType.LOSE_HEALTH
												? 'loss'
												: 'gain'
										"
									>
										{{ consequence.text }} ({{
											consequence.type === ConsequenceType.LOSE_HEALTH
												? '-'
												: '+'
										}}{{ consequence.value }} HP)
									</span>
								</span>
							</span>
						</button>
					</div>
				</section>
			</article>
		</div>
	</div>
</template>

<style scoped>
.play-page {
	padding: 1.75rem 1.25rem 3.5rem;
}

.play-container {
	max-width: 820px;
	margin: 0 auto;
}

.play-header-bar {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 0.75rem;
	flex-wrap: wrap;
	margin-bottom: 1.25rem;
}

.btn-back {
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	color: var(--ink-secondary);
	border-radius: 8px;
	padding: 0.42rem 0.85rem;
	font-size: 0.84rem;
	font-weight: 600;
	cursor: pointer;
}

.btn-back:hover {
	border-color: #cfc5b4;
	color: var(--ink-primary);
}

.play-book-heading {
	display: flex;
	align-items: center;
	gap: 0.4rem;
	font-weight: 600;
	font-size: 0.92rem;
	color: var(--ink-secondary);
}

.play-status-badges {
	display: flex;
	gap: 0.45rem;
}

.pill-section,
.pill-health {
	font-size: 0.78rem;
	font-weight: 700;
	padding: 0.28rem 0.65rem;
	border-radius: 999px;
}

.pill-section {
	background-color: #f3efe6;
	color: var(--ink-secondary);
	border: 1px solid var(--border-soft);
}

.pill-health {
	background-color: var(--success-soft);
	color: var(--success-ink);
}

.pill-health.critical {
	background-color: var(--danger-soft);
	color: var(--danger-ink);
}

.story-sheet {
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	border-radius: 14px;
	padding: 2.25rem 2.5rem;
	box-shadow: 0 3px 14px rgba(44, 36, 27, 0.04);
}

.scene-title {
	margin: 0 0 1.35rem;
	text-align: center;
	font-size: 1.7rem;
	color: var(--ink-primary);
}

.scene-prose p {
	margin: 0 0 1.75rem;
	font-size: 1.02rem;
	line-height: 1.75;
	color: #3a3026;
	white-space: pre-line;
}

.choices-block {
	border-top: 1px solid var(--border-soft);
	padding-top: 1.4rem;
}

.choices-heading {
	margin: 0 0 1rem;
	font-size: 1.05rem;
	font-weight: 700;
	color: var(--ink-primary);
}

.choices-stack {
	display: flex;
	flex-direction: column;
	gap: 0.75rem;
}

.choice-card {
	width: 100%;
	text-align: left;
	background-color: var(--bg-card-subtle);
	border: 1px solid var(--border-soft);
	border-radius: 10px;
	padding: 0.95rem 1.1rem;
	display: flex;
	align-items: flex-start;
	gap: 0.85rem;
	cursor: pointer;
	transition: border-color 0.15s ease, background-color 0.15s ease, transform 0.12s ease;
}

.choice-card:hover:not(:disabled) {
	background-color: var(--accent-gold-soft);
	border-color: var(--accent-gold);
	transform: translateX(2px);
}

.choice-card:disabled {
	opacity: 0.55;
	cursor: not-allowed;
}

.choice-number {
	flex-shrink: 0;
	width: 1.45rem;
	height: 1.45rem;
	border-radius: 999px;
	background-color: #2c241b;
	color: #ffffff;
	font-size: 0.78rem;
	font-weight: 700;
	display: inline-flex;
	align-items: center;
	justify-content: center;
	margin-top: 0.1rem;
}

.choice-body {
	display: flex;
	flex-direction: column;
	gap: 0.35rem;
}

.choice-title {
	font-size: 0.96rem;
	font-weight: 600;
	color: var(--ink-primary);
}

.choice-consequences {
	display: flex;
	flex-wrap: wrap;
	gap: 0.35rem;
}

.consequence-pill {
	font-size: 0.75rem;
	font-weight: 600;
	padding: 0.14rem 0.5rem;
	border-radius: 6px;
}

.consequence-pill.loss {
	background-color: var(--danger-soft);
	color: var(--danger-ink);
}

.consequence-pill.gain {
	background-color: var(--success-soft);
	color: var(--success-ink);
}

.ending-card {
	margin-top: 1.25rem;
	padding: 1.35rem;
	border-radius: 10px;
	border: 1px solid var(--border-soft);
}

.ending-card.victory {
	background-color: var(--success-soft);
	color: var(--success-ink);
}

.ending-card.defeat {
	background-color: var(--danger-soft);
	color: var(--danger-ink);
}

.ending-actions {
	margin-top: 1rem;
	display: flex;
	gap: 0.65rem;
	flex-wrap: wrap;
}

.btn-gold {
	background-color: var(--accent-gold);
	color: #ffffff;
	border: none;
	border-radius: 8px;
	padding: 0.5rem 1rem;
	font-weight: 700;
	cursor: pointer;
}

.alert-error {
	background-color: var(--danger-soft);
	color: var(--danger-ink);
	padding: 0.75rem 1rem;
	border-radius: 8px;
	margin-bottom: 1rem;
}

.loading-msg {
	text-align: center;
	color: var(--ink-muted);
}

@media (max-width: 640px) {
	.story-sheet {
		padding: 1.35rem 1.15rem;
	}
}
</style>
