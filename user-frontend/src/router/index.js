import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'booking',
        name: 'Booking',
        component: () => import('@/views/Booking.vue'),
        meta: { title: '场地预约', requiresAuth: true }
      },
      {
        path: 'my-bookings',
        name: 'MyBookings',
        component: () => import('@/views/MyBookings.vue'),
        meta: { title: '我的预约', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'profile/delete-account',
        name: 'AccountDeletion',
        component: () => import('@/views/AccountDeletion.vue'),
        meta: { title: '账号注销', requiresAuth: true }
      },
      {
        path: 'stringing',
        name: 'StringingHome',
        component: () => import('@/views/stringing/StringingHome.vue'),
        meta: { title: '穿线服务' }
      },
      {
        path: 'stringing/order',
        name: 'StringingOrder',
        component: () => import('@/views/stringing/StringingOrder.vue'),
        meta: { title: '穿线预约', requiresAuth: true }
      },
      {
        path: 'stringing/my-orders',
        name: 'MyStringingOrders',
        component: () => import('@/views/stringing/MyStringingOrders.vue'),
        meta: { title: '我的穿线订单', requiresAuth: true }
      },
      {
        path: 'stringing/orders/:id',
        name: 'StringingOrderDetail',
        component: () => import('@/views/stringing/StringingOrderDetail.vue'),
        meta: { title: '穿线订单详情', requiresAuth: true }
      },
      {
        path: 'coaches',
        name: 'Coaches',
        component: () => import('@/views/coach/CoachList.vue'),
        meta: { title: '教练团队' }
      },
      {
        path: 'lobby',
        name: 'MatchmakingLobby',
        component: () => import('@/views/MatchmakingLobby.vue'),
        meta: { title: '战局大厅' }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/AuthPage.vue'),
    meta: { title: '登录', mode: 'login' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/AuthPage.vue'),
    meta: { title: '注册', mode: 'register' }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 羽林·Smash` : '羽林·Smash | 极致竞技羽毛球空间'
  
  // 检查是否需要登录
  if (to.meta.requiresAuth) {
    const userStore = useUserStore()
    if (!userStore.isLoggedIn) {
      // 尝试获取用户信息
      try {
        await userStore.fetchUserInfo()
        next()
      } catch (error) {
        next({ name: 'Login', query: { redirect: to.fullPath } })
      }
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
