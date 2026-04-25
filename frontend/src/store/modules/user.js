import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { login as loginApi, logout as logoutApi } from '@/api/auth'

const TOKEN_KEY = 'job_compass_token'

const resolveErrorMessage = error => {
  const message = String(error?.message || '').toLowerCase()
  if (error?.code === 'ECONNABORTED' || message.includes('timeout')) {
    return '网络连接超时请检查网络后重试'
  }
  return error?.message || '请求失败，请稍后重试'
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    profile: null
  }),
  getters: {
    isLoggedIn: state => Boolean(state.token)
  },
  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem(TOKEN_KEY, token)
    },
    clearAuth() {
      this.token = ''
      this.profile = null
      localStorage.removeItem(TOKEN_KEY)
    },
    setProfile(profile) {
      this.profile = profile
    },
    async login({ phone, password }) {
      try {
        const response = await loginApi({ phone, password })
        const accessToken = response?.data?.accessToken
        if (!accessToken) {
          throw new Error('登录失败：缺少令牌信息')
        }
        this.setToken(accessToken)
        this.setProfile(response?.data?.userInfo || null)
        return true
      } catch (error) {
        ElMessage.error(resolveErrorMessage(error))
        return false
      }
    },
    async logout() {
      try {
        await logoutApi()
      } catch (error) {
        // ignore logout API errors and continue local cleanup
      } finally {
        this.clearAuth()
        router.push('/login')
      }
    }
  }
})
