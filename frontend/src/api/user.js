import http from '@/api/http'

export const getProfile = () => http.get('/users/profile')

export const updateProfile = params => http.put('/users/profile', params)

export const getPreferences = () => http.get('/users/preferences')

export const updatePreferences = params => http.put('/users/preferences', params)

