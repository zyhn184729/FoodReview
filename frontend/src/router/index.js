import { createRouter, createWebHashHistory } from 'vue-router'
import { pinia } from '@/stores'
import { useAuthStore } from '@/stores/auth'
import { useAdminAuthStore } from '@/stores/adminAuth'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/UserLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('@/views/HomeView.vue'), meta: { title: '推荐' } },
      { path: 'merchants', name: 'merchants', component: () => import('@/views/MerchantListView.vue'), meta: { title: '商家' } },
      { path: 'merchants/:sid', name: 'merchant-detail', component: () => import('@/views/MerchantDetailView.vue'), meta: { title: '商家详情' } },
      { path: 'posts/:pid/edit', name: 'post-edit', component: () => import('@/views/WritePostView.vue'), meta: { title: '修改食评', requiresAuth: true } },
      { path: 'posts/:pid', name: 'post-detail', component: () => import('@/views/PostDetailView.vue'), meta: { title: '食评详情' } },
      { path: 'write', name: 'write', component: () => import('@/views/WritePostView.vue'), meta: { title: '写评价', requiresAuth: true } },
      { path: 'profile', name: 'profile', component: () => import('@/views/ProfileView.vue'), meta: { title: '个人中心', requiresAuth: true } }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录', guestOnly: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/RegisterView.vue'),
    meta: { title: '注册', guestOnly: true }
  },
  {
    path: '/forgot-password',
    name: 'forgot-password',
    component: () => import('@/views/ForgotPasswordView.vue'),
    meta: { title: '找回密码' }
  },
  {
    path: '/admin/login',
    name: 'admin-login',
    component: () => import('@/views/admin/AdminLoginView.vue'),
    meta: { title: '管理端登录' }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      { path: '', name: 'admin-dashboard', component: () => import('@/views/admin/AdminDashboardView.vue'), meta: { title: '数据看板' } },
      { path: 'users', name: 'admin-users', component: () => import('@/views/admin/AdminUsersView.vue'), meta: { title: '用户管理' } },
      { path: 'merchants', name: 'admin-merchants', component: () => import('@/views/admin/AdminMerchantsView.vue'), meta: { title: '商家管理' } },
      { path: 'posts', name: 'admin-posts', component: () => import('@/views/admin/AdminPostsView.vue'), meta: { title: '帖子管理' } },
      { path: 'comments', name: 'admin-comments', component: () => import('@/views/admin/AdminCommentsView.vue'), meta: { title: '评论管理' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  }
})

router.beforeEach(async (to) => {
  const auth = useAuthStore(pinia)
  const adminAuth = useAdminAuthStore(pinia)

  if (to.meta.requiresAdmin) {
    if (!adminAuth.token) {
      return { name: 'admin-login', query: { redirect: to.fullPath } }
    }
  }

  if (auth.token && !auth.user && !to.meta.requiresAdmin) {
    try {
      await auth.fetchMe()
    } catch {
      auth.clear()
    }
  }

  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }

  if (to.meta.guestOnly && auth.isLoggedIn) {
    return { name: 'home' }
  }

  const base = '矿大外卖你知我知'
  document.title = to.meta.title ? `${to.meta.title} · ${base}` : base
  return true
})

export default router
