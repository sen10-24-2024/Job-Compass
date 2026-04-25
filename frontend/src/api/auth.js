import http from '@/api/http'

export const register = params => http.post('/auth/register', params)

export const login = params => http.post('/auth/login', params)

export const logout = () => http.post('/auth/logout')

export const getMe = () => http.get('/auth/me')

