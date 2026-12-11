<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useUserStore } from '@/stores/userStore'
import { UserType } from '@/types/enums'

const userStore = useUserStore()

const userTypes = Object.values(UserType)
const tokenInput = ref(userStore.accessToken ?? '')
const createdMessage = ref<string | null>(null)

const registerForm = reactive({
	name: '',
	username: '',
	email: '',
	password: '',
	type: UserType.GAMER
})

onMounted(async () => {
	await userStore.fetchUsers()
})

/**
 * Submits a new user account registration request.
 */
async function handleRegister(): Promise<void> {
	createdMessage.value = null
	const created = await userStore.registerUser({
		name: registerForm.name.trim(),
		username: registerForm.username.trim(),
		email: registerForm.email.trim(),
		password: registerForm.password,
		type: registerForm.type
	})

	if (created) {
		registerForm.name = ''
		registerForm.username = ''
		registerForm.email = ''
		registerForm.password = ''
		registerForm.type = UserType.GAMER
		createdMessage.value = `User "${created.username}" created and set as active.`
	}
}

/**
 * Applies the bearer token entered in the session configuration form.
 */
function saveToken(): void {
	userStore.setAccessToken(tokenInput.value.trim() ? tokenInput.value.trim() : null)
	createdMessage.value = 'Access token updated.'
}
</script>

<template>
	<div class="users-page">
		<section class="users-container">
			<h1>Players &amp; Profiles</h1>

			<p v-if="createdMessage" class="alert-success">{{ createdMessage }}</p>
			<p v-if="userStore.error" class="alert-error">{{ userStore.error }}</p>

			<div class="two-col">
				<form class="parchment-card" @submit.prevent="handleRegister">
					<h2>Register User</h2>

					<label>
						<span>Name</span>
						<input v-model="registerForm.name" type="text" maxlength="150" required />
					</label>

					<label>
						<span>Username</span>
						<input
							v-model="registerForm.username"
							type="text"
							minlength="3"
							maxlength="60"
							required
						/>
					</label>

					<label>
						<span>Email</span>
						<input v-model="registerForm.email" type="email" maxlength="150" required />
					</label>

					<label>
						<span>Password</span>
						<input
							v-model="registerForm.password"
							type="password"
							minlength="8"
							maxlength="100"
							required
						/>
					</label>

					<label>
						<span>Role</span>
						<select v-model="registerForm.type">
							<option v-for="type in userTypes" :key="type" :value="type">
								{{ type }}
							</option>
						</select>
					</label>

					<div class="form-actions">
						<button type="submit" class="btn-gold" :disabled="userStore.loading">
							Create Account
						</button>
					</div>
				</form>

				<div class="parchment-card">
					<h2>Active Session &amp; Score</h2>

					<div v-if="userStore.currentUser" class="profile-summary">
						<p><strong>Name:</strong> {{ userStore.currentUser.name }}</p>
						<p><strong>Username:</strong> {{ userStore.currentUser.username }}</p>
						<p><strong>Role:</strong> {{ userStore.currentUser.type }}</p>

						<div v-if="userStore.score" class="score-grid">
							<div class="stat-box">
								<span class="stat-value">{{ userStore.score.booksPlayed }}</span>
								<span class="stat-label">Books Played</span>
							</div>
							<div class="stat-box">
								<span class="stat-value">{{ userStore.score.victories }}</span>
								<span class="stat-label">Victories</span>
							</div>
							<div class="stat-box">
								<span class="stat-value">{{ userStore.score.deaths }}</span>
								<span class="stat-label">Deaths</span>
							</div>
						</div>
					</div>
					<p v-else class="status-text">No active user selected.</p>

					<div class="token-box">
						<label>
							<span>Bearer Token (Optional)</span>
							<input
								v-model="tokenInput"
								type="text"
								placeholder="Paste JWT token if security is enabled"
							/>
						</label>
						<div class="form-actions">
							<button type="button" class="btn-back" @click="saveToken">
								Save Token
							</button>
						</div>
					</div>

					<h3>Registered Users</h3>
					<ul class="users-list">
						<li v-for="user in userStore.users" :key="user.id" class="user-row">
							<span>{{ user.name }} (@{{ user.username }}) &mdash; {{ user.type }}</span>
							<button
								type="button"
								class="btn-back"
								@click="userStore.fetchUserById(user.id)"
							>
								Select
							</button>
						</li>
					</ul>
				</div>
			</div>
		</section>
	</div>
</template>

<style scoped>
.users-page {
	padding: 1.75rem 1.25rem 3.5rem;
}

.users-container {
	max-width: 1020px;
	margin: 0 auto;
}

.users-container h1 {
	margin: 0 0 1.25rem;
	font-size: 1.9rem;
	color: var(--ink-primary);
}

.two-col {
	display: grid;
	grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
	gap: 1.5rem;
}

.parchment-card {
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	border-radius: 14px;
	padding: 1.5rem;
	display: flex;
	flex-direction: column;
	gap: 0.8rem;
	box-shadow: 0 2px 8px rgba(44, 36, 27, 0.04);
}

.parchment-card h2 {
	margin: 0 0 0.25rem;
	font-size: 1.3rem;
}

.parchment-card h3 {
	margin: 0.5rem 0 0.25rem;
	font-size: 1.05rem;
}

label {
	display: flex;
	flex-direction: column;
	gap: 0.3rem;
	font-size: 0.88rem;
	font-weight: 600;
	color: var(--ink-secondary);
}

input,
select {
	padding: 0.5rem 0.7rem;
	border: 1px solid var(--border-soft);
	border-radius: 8px;
	font: inherit;
	background-color: var(--bg-surface);
	color: var(--ink-primary);
}

.form-actions {
	display: flex;
	justify-content: flex-end;
	margin-top: 0.35rem;
}

.profile-summary p {
	margin: 0.25rem 0;
	font-size: 0.92rem;
	color: var(--ink-secondary);
}

.score-grid {
	display: grid;
	grid-template-columns: repeat(3, 1fr);
	gap: 0.65rem;
	margin-top: 0.85rem;
}

.stat-box {
	background-color: var(--bg-card-subtle);
	border: 1px solid var(--border-soft);
	border-radius: 10px;
	padding: 0.75rem 0.5rem;
	text-align: center;
	display: flex;
	flex-direction: column;
}

.stat-value {
	font-size: 1.3rem;
	font-weight: 700;
	color: var(--hero-brown-dark);
}

.stat-label {
	font-size: 0.76rem;
	color: var(--ink-muted);
}

.token-box {
	border-top: 1px solid var(--border-soft);
	padding-top: 0.85rem;
}

.users-list {
	list-style: none;
	padding: 0;
	margin: 0;
	display: flex;
	flex-direction: column;
	gap: 0.55rem;
}

.user-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	gap: 0.5rem;
	padding: 0.5rem 0.7rem;
	background-color: var(--bg-card-subtle);
	border: 1px solid var(--border-soft);
	border-radius: 8px;
	font-size: 0.88rem;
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
	padding: 0.5rem 1rem;
}

.btn-gold:hover:not(:disabled) {
	background-color: var(--accent-gold-hover);
}

.btn-back {
	background-color: var(--bg-surface);
	border: 1px solid var(--border-soft);
	color: var(--ink-secondary);
	padding: 0.4rem 0.75rem;
	font-size: 0.84rem;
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

.status-text {
	color: var(--ink-muted);
	margin: 0;
}
</style>
