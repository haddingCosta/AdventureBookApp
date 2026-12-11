import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/userStore'

declare module 'vue-router' {
	interface RouteMeta {
		title?: string
		requiresAdmin?: boolean
	}
}

const routes: RouteRecordRaw[] = [
	{
		path: '/',
		redirect: '/books'
	},
	{
		path: '/books',
		name: 'books',
		component: () => import('@/views/BooksView.vue'),
		meta: {
			title: 'Adventure Books'
		}
	},
	{
		path: '/books/:bookId/play',
		name: 'play-book',
		component: () => import('@/views/PlayView.vue'),
		props: true,
		meta: {
			title: 'Play Adventure'
		}
	},
	{
		path: '/books/:bookId/edit',
		name: 'edit-book',
		component: () => import('@/views/BookEditorView.vue'),
		props: true,
		meta: {
			title: 'Edit Adventure Book',
			requiresAdmin: true
		}
	},
	{
		path: '/users',
		name: 'users',
		component: () => import('@/views/UsersView.vue'),
		meta: {
			title: 'Players & Profiles'
		}
	},
	{
		path: '/:pathMatch(.*)*',
		redirect: '/books'
	}
]

const router = createRouter({
	history: createWebHistory(import.meta.env.BASE_URL),
	routes
})

router.beforeEach(async (to) => {
	const userStore = useUserStore()

	if (!userStore.isAuthenticated) {
		await userStore.restoreSession()
	}

	if (to.meta.requiresAdmin && !userStore.isAdmin) {
		return { name: 'books' }
	}

	if (to.meta.title) {
		document.title = `${to.meta.title} | Adventure Book`
	}

	return true
})

export default router
