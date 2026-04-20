import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', name: 'dashboard', component: () => import('@/views/DashboardView.vue') },
      { path: 'profile', name: 'profile', component: () => import('@/views/ProfileView.vue') },
      { path: 'search', name: 'search', component: () => import('@/views/SearchView.vue') },
      { path: 'articles', name: 'articles', component: () => import('@/views/ArticleView.vue') },
      { path: 'videos', name: 'videos', component: () => import('@/views/VideoView.vue') },
      { path: 'favorites', name: 'favorites', component: () => import('@/views/FavoriteView.vue') },
      { path: 'consult', name: 'consult', component: () => import('@/views/ConsultView.vue') },
      { path: 'questions', name: 'questions', component: () => import('@/views/QuestionView.vue'), meta: { practiceOnly: true } },
      { path: 'exams', name: 'exams', component: () => import('@/views/ExamView.vue'), meta: { practiceOnly: true } },
      { path: 'users', name: 'users', component: () => import('@/views/UserView.vue'), meta: { roles: ['SUPER_ADMIN', 'ADMIN'] } },
      { path: 'categories', name: 'categories', component: () => import('@/views/CategoryView.vue'), meta: { roles: ['SUPER_ADMIN', 'ADMIN'] } },
      { path: 'roles', name: 'roles', component: () => import('@/views/RoleView.vue'), meta: { roles: ['SUPER_ADMIN', 'ADMIN'] } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const authStore = useAuthStore()

  if (to.meta.public) {
    if (to.path === '/login' && authStore.token) {
      return '/dashboard'
    }
    return true
  }

  if (!authStore.token) {
    return '/login'
  }

  const roleLimit = to.meta.roles
  if (roleLimit?.length) {
    const ok = authStore.roleCodes.some((role) => roleLimit.includes(role))
    if (!ok) {
      return '/dashboard'
    }
  }

  if (to.meta.practiceOnly && !authStore.canUsePractice) {
    return '/dashboard'
  }

  return true
})

export default router
