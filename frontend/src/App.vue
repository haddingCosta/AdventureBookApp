<script setup lang="ts">
import { onMounted } from 'vue'
import { RouterLink, RouterView } from 'vue-router'
import { useUserStore } from '@/stores/userStore'

const userStore = useUserStore()

onMounted(async () => {
	await userStore.restoreSession()
	if (userStore.users.length === 0) {
		await userStore.fetchUsers()
	}
})

/**
 * Handles quick user switching from the top bar.
 */
async function handleUserChange(event: Event): Promise<void> {
	const target = event.target as HTMLSelectElement
	const selectedId = target.value
	if (!selectedId) {
		userStore.logout()
		return
	}
	await userStore.fetchUserById(selectedId)
}
</script>

<template>
	<div class="app-shell">
		<header class="topbar">
			<div class="topbar-inner">
				<RouterLink to="/books" class="brand-title">Adventure Book</RouterLink>

				<nav class="topbar-nav">
					<RouterLink to="/books">Library</RouterLink>
					<RouterLink to="/users">Users &amp; Scores</RouterLink>
				</nav>

				<div class="user-box">
					<label for="header-user-select" class="sr-only">Active User</label>
					<select
						id="header-user-select"
						:value="userStore.currentUser?.id ?? ''"
						@change="handleUserChange"
					>
						<option value="">Guest Player</option>
						<option v-for="user in userStore.users" :key="user.id" :value="user.id">
							{{ user.name }} ({{ user.type }})
						</option>
					</select>
				</div>
			</div>
		</header>

		<main class="app-main">
			<RouterView />
		</main>
	</div>
</template>

<style scoped>
.app-shell {
	min-height: 100vh;
	display: flex;
	flex-direction: column;
	background-color: var(--bg-parchment);
}

.topbar {
	background-color: var(--hero-brown-dark);
	border-bottom: 1px solid rgba(217, 155, 38, 0.25);
	color: #f9f5ee;
}

.topbar-inner {
	max-width: 1180px;
	margin: 0 auto;
	padding: 0.65rem 1.5rem;
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 1rem;
}

.brand-title {
	font-family: Georgia, 'Times New Roman', serif;
	font-size: 1.05rem;
	font-weight: 700;
	color: #f6d38a;
	text-decoration: none;
	letter-spacing: 0.02em;
}

.topbar-nav {
	display: flex;
	align-items: center;
	gap: 1.25rem;
}

.topbar-nav a {
	color: #e7dccb;
	text-decoration: none;
	font-size: 0.9rem;
	font-weight: 500;
}

.topbar-nav a.router-link-active {
	color: var(--accent-gold);
}

.user-box select {
	background-color: var(--hero-brown-mid);
	color: #fff9ee;
	border: 1px solid rgba(246, 211, 138, 0.35);
	border-radius: 6px;
	padding: 0.32rem 0.65rem;
	font-size: 0.85rem;
}

.app-main {
	flex: 1;
	width: 100%;
}

.sr-only {
	position: absolute;
	width: 1px;
	height: 1px;
	overflow: hidden;
	clip: rect(0, 0, 0, 0);
}
</style>
