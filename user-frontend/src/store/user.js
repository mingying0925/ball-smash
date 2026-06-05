import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo as getUserInfoApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const userInfo = ref(null)
  const token = ref(localStorage.getItem('token') || '')

  // 计算属性
  const isLoggedIn = computed(() => !!userInfo.value && !!token.value)
  const username = computed(() => userInfo.value?.username || '')
  const memberLevel = computed(() => userInfo.value?.memberLevel || 0)
  const isMember = computed(() => memberLevel.value > 0)

  // 登录
  async function login(credentials) {
    const res = await loginApi(credentials)
    // Phase 4：后端返回结构 { token, user }
    const payload = res.data || {}
    const newToken = payload.token
    const newUser = payload.user
    if (newToken) {
      token.value = newToken
      localStorage.setItem('token', newToken)
    }
    if (newUser) {
      userInfo.value = newUser
    }
    return res
  }

  // 退出登录 - 先调后端写黑名单（失败不阻塞本地清理，避免已失效 token 卡死登出）
  async function logout() {
    try {
      await logoutApi()
    } catch (error) {
      console.warn('后端登出请求失败，本地状态仍会清理:', error.message)
    } finally {
      userInfo.value = null
      token.value = ''
      localStorage.removeItem('token')
    }
  }

  // 获取用户信息
  async function fetchUserInfo() {
    try {
      const res = await getUserInfoApi()
      userInfo.value = res.data
      return res.data
    } catch (error) {
      userInfo.value = null
      throw error
    }
  }

  // 更新用户信息
  function updateUserInfo(info) {
    if (userInfo.value) {
      userInfo.value = { ...userInfo.value, ...info }
    }
  }

  return {
    userInfo,
    token,
    isLoggedIn,
    username,
    memberLevel,
    isMember,
    login,
    logout,
    fetchUserInfo,
    updateUserInfo
  }
})
