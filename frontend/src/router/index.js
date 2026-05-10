import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/RegisterView.vue')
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
        meta: { requiresAuth: false },
        component: () => import('@/views/JobsView.vue')
      },
      {
        path: 'jobs/:jobId',
        name: 'JobDetail',
        meta: { requiresAuth: false },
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
  // 子路由显式设置 requiresAuth: false 时放行，否则继承父路由的 requiresAuth: true
  const requiresAuth = to.matched.some(r => r.meta.requiresAuth) && to.meta.requiresAuth !== false
  if (requiresAuth && !token) {
    next('/login')
    return
  }
  if ((to.path === '/login' || to.path === '/register') && token) {
    next('/')
    return
  }
  next()
})

export default router

