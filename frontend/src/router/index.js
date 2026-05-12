import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'devices',
        name: 'Devices',
        component: () => import('@/views/Devices.vue'),
        meta: { title: '设备管理', roles: ['ADMIN'] }
      },
      {
        path: 'device-query',
        name: 'DeviceQuery',
        component: () => import('@/views/DeviceQuery.vue'),
        meta: { title: '设备查询' }
      },
      {
        path: 'borrow-approve',
        name: 'BorrowApprove',
        component: () => import('@/views/BorrowApprove.vue'),
        meta: { title: '借用审核', roles: ['ADMIN'] }
      },
      {
        path: 'borrow-return',
        name: 'BorrowReturn',
        component: () => import('@/views/BorrowReturn.vue'),
        meta: { title: '借用归还', roles: ['ADMIN'] }
      },
      {
        path: 'my-records',
        name: 'MyRecords',
        component: () => import('@/views/MyRecords.vue'),
        meta: { title: '我的记录' }
      },
      {
        path: 'maintenance',
        name: 'Maintenance',
        component: () => import('@/views/Maintenance.vue'),
        meta: { title: '维护记录', roles: ['ADMIN'] }
      },
      {
        path: 'repair',
        name: 'Repair',
        component: () => import('@/views/Repair.vue'),
        meta: { title: '维修记录', roles: ['ADMIN'] }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/Users.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.path === '/login' || to.path === '/register') {
    next()
    return
  }
  
  if (!userStore.isLoggedIn) {
    next('/login')
    return
  }
  
  if (to.meta.roles && !to.meta.roles.includes(userStore.user.role)) {
    next('/dashboard')
    return
  }
  
  next()
})

export default router
