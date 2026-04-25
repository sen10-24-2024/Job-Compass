import http from '@/api/http'

export const addFavorite = jobId => http.post(`/favorites/jobs/${jobId}`)

export const removeFavorite = jobId => http.delete(`/favorites/jobs/${jobId}`)

export const getFavoriteList = params => http.get('/favorites/jobs', { params })

