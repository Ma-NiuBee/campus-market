import { createRouter, createWebHistory } from 'vue-router'
import { getToken, getUser } from '../utils/auth'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import HomeView from '../views/HomeView.vue'
import ProductDetailView from '../views/ProductDetailView.vue'
import PublishView from '../views/PublishView.vue'
import MyProductsView from '../views/MyProductsView.vue'
import MyOrdersView from '../views/MyOrdersView.vue'
import AdminLayout from '../views/admin/AdminLayout.vue'
import AdminProductsView from '../views/admin/AdminProductsView.vue'
import AdminUsersView from '../views/admin/AdminUsersView.vue'
import AdminStatsView from '../views/admin/AdminStatsView.vue'

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/login', name: 'login', component: LoginView, meta: { public: true, title: '登录' } },
  { path: '/register', name: 'register', component: RegisterView, meta: { public: true, title: '注册' } },
  { path: '/home', name: 'home', component: HomeView, meta: { title: '首页' } },
  { path: '/product/:id', name: 'product-detail', component: ProductDetailView, meta: { title: '商品详情' } },
  { path: '/publish', name: 'publish', component: PublishView, meta: { title: '发布闲置' } },
  { path: '/my-products', name: 'my-products', component: MyProductsView, meta: { title: '我的发布' } },
  { path: '/my-orders', name: 'my-orders', component: MyOrdersView, meta: { title: '我的订单' } },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAdmin: true },
    redirect: '/admin/products',
    children: [
      { path: 'products', name: 'admin-products', component: AdminProductsView, meta: { requiresAdmin: true, title: '商品审核' } },
      { path: 'users', name: 'admin-users', component: AdminUsersView, meta: { requiresAdmin: true, title: '用户管理' } },
      { path: 'stats', name: 'admin-stats', component: AdminStatsView, meta: { requiresAdmin: true, title: '数据看板' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/home' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 全局前置守卫：未登录访问受保护页面 → /login?redirect=...；已登录访问登录/注册 → /home；普通用户访问管理后台 → /home
router.beforeEach((to) => {
  const token = getToken()
  const user = getUser()
  if (to.meta.public) {
    if (token && (to.path === '/login' || to.path === '/register')) {
      return { path: '/home' }
    }
    return true
  }
  if (!token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && (!user || user.role !== 'ADMIN')) {
    return { path: '/home' }
  }
  return true
})

router.afterEach((to) => {
  const title = to.meta.title
  document.title = title ? `${title} · 校园二手交易平台` : '校园二手交易平台'
})

export default router
