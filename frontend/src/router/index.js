import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue')
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/DashboardView.vue')
      },
      {
        path: 'jobs',
        name: 'Jobs',
        component: () => import('@/views/JobsView.vue')
      },
      {
        path: 'jobs/:jobId',
        name: 'JobDetail',
        component: () => import('@/views/JobDetailView.vue')
      },
      {
        path: 'diagnosis/new',
        name: 'DiagnosisInput',
        component: () => import('@/views/DiagnosisInputView.vue')
      },
      {
        path: 'diagnosis/:taskNo/status',
        name: 'DiagnosisStatus',
        component: () => import('@/views/DiagnosisStatusView.vue')
      },
      {
        path: 'reports/:reportId',
        name: 'ReportDetail',
        component: () => import('@/views/ReportView.vue')
      },
      {
        path: 'favorites',
        name: 'Favorites',
        component: () => import('@/views/FavoritesView.vue')
      },
      {
        path: 'history',
        name: 'History',
        component: () => import('@/views/HistoryView.vue')
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/ProfileView.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('job_compass_token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  if (to.path === '/login' && token) {
    next('/')
    return
  }
  next()
})

export default router

