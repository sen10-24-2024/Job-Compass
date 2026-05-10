import axios from 'axios'

const TOKEN_KEY = 'job_compass_token'

const http = axios.create({
  baseURL: '/api/v1',
  timeout: 20000
})

http.interceptors.request.use(config => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  response => {
    const payload = response.data
    if (payload && payload.code && payload.code !== '0') {
      const err = new Error(payload.message || '请求失败')
      err.requestId = payload.requestId || null
      err.bizCode = payload.code
      return Promise.reject(err)
    }
    return payload
  },
  error => {
    const status = error?.response?.status

    // 从后端响应体提取可读文案，优先级高于 axios 默认消息
    const backendData = error?.response?.data
    if (backendData?.message) {
      error.message = backendData.message
    } else if (error?.code === 'ECONNABORTED' || String(error?.message || '').includes('timeout')) {
      error.message = '网络连接超时，请检查网络后重试'
    } else if (status === 401) {
      error.message = '手机号或密码错误'
    } else if (status === 500) {
      error.message = '服务器内部错误，请稍后重试'
    } else if (status === 403) {
      error.message = '无权限执行此操作'
    } else if (status === 404) {
      error.message = '请求的资源不存在'
    } else if (!error.message) {
      error.message = '请求失败，请稍后重试'
    }
    error.requestId = backendData?.requestId || null

    // 401 时清 token 并跳转，但登录页本身的 401（密码错误）不跳转
    if (status === 401 && window.location.pathname !== '/login') {
      localStorage.removeItem(TOKEN_KEY)
      window.location.href = '/login'
    }

    return Promise.reject(error)
  }
)

export default http

