import { defineStore } from 'pinia'
import router from '@/router'
import { login as loginApi, logout as logoutApi, getMe } from '@/api/auth'

const TOKEN_KEY = 'job_compass_token'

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
      const response = await loginApi({ phone, password })
      const accessToken = response?.data?.accessToken
      if (!accessToken) {
        throw new Error('登录失败：缺少令牌信息')
      }
      this.setToken(accessToken)
      this.setProfile(response?.data?.userInfo || null)
      return true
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
    },
    // 用当前 token 向后端确认真实身份，token 失效时自动清理
    async syncIdentity() {
      const token = localStorage.getItem(TOKEN_KEY)
      if (!token) {
        this.clearAuth()
        return
      }
      try {
        const res = await getMe()
        const userInfo = res?.data
        if (userInfo) {
          this.token = token
          this.setProfile(userInfo)
        }
      } catch {
        // token 无效或过期，清理本地状态
        this.clearAuth()
        if (window.location.pathname !== '/login') {
          router.push('/login')
        }
      }
    },
    // 监听其他标签页对 localStorage token 的变更
    setupStorageSync() {
      window.addEventListener('storage', async (event) => {
        if (event.key !== TOKEN_KEY) return
        const newToken = event.newValue
        if (!newToken) {
          // 其他标签页退出登录，当前标签页同步退出
          this.clearAuth()
          if (window.location.pathname !== '/login') {
            router.push('/login')
          }
        } else if (newToken !== this.token) {
          // 其他标签页切换了账号，重新拉取当前 token 对应的身份
          this.token = newToken
          await this.syncIdentity()
        }
      })
    }
  }
})
