import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Dashboard from '../views/Home.vue'
import CategoryManagement from '../views/CategoryManagement.vue'
import ProductManagement from '../views/ProductManagement.vue'
import OrderManagement from '../views/OrderManagement.vue'
import SystemSettings from '../views/SystemSettings.vue'
import UserDetail from '../views/UserDetail.vue'
import DataDisplay from '../views/DataDisplay.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Dashboard,
    meta: { requiresAuth: true },  // 需要登录才能访问
    children: [
      {
        path: '',
        name: 'DataDisplay',
        component: DataDisplay,
        meta: { requiresAuth: true }
      },
      {
        path: 'users',
        name: 'UserManagement',
        component: UserDetail,
        meta: { requiresAuth: true }
      },
      {
        path: 'users/:id',
        name: 'UserDetail',
        component: UserDetail,
        meta: { requiresAuth: true }
      },
      {
        path: 'categories',
        name: 'CategoryManagement',
        component: CategoryManagement,
        meta: { requiresAuth: true }
      },
      {
        path: 'products',
        name: 'ProductManagement',
        component: ProductManagement,
        meta: { requiresAuth: true }
      },
      {
        path: 'orders',
        name: 'OrderManagement',
        component: OrderManagement,
        meta: { requiresAuth: true }
      },
      {
        path: 'settings',
        name: 'SystemSettings',
        component: SystemSettings,
        meta: { requiresAuth: true }
      }
    ]
  },
  {
    path: '/',
    redirect: '/login'  // 默认跳转登录页
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录用户跳转到登录页
router.beforeEach((to, from, next) => {
  const isAuthenticated = localStorage.getItem('token')  // 实际项目中根据登录状态判断
  if (to.matched.some(record => record.meta.requiresAuth) && !isAuthenticated) {
    next('/login')
  } else {
    next()
  }
})

export default router