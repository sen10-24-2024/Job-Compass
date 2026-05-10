import http from '@/api/http'

export const getJobList = params => http.get('/jobs', { params })

export const getJobDetail = jobId => http.get(`/jobs/${jobId}`)

export const getMetaEnums = () => http.get('/meta/enums')

