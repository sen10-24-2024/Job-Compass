import http from '@/api/http'

export const createTask = params => http.post('/diagnosis/tasks', params)

export const getTaskStatus = taskNo => http.get(`/diagnosis/tasks/${taskNo}`)

export const cancelTask = taskNo => http.post(`/diagnosis/tasks/${taskNo}/cancel`)

export const retryTask = taskNo => http.post(`/diagnosis/tasks/${taskNo}/retry`)

export const getReportList = params => http.get('/diagnosis/reports', { params })

export const getReportDetail = reportId => http.get(`/diagnosis/reports/${reportId}`)

export const deleteReport = reportId => http.delete(`/diagnosis/reports/${reportId}`)

export const getActionPlan = reportId => http.get(`/diagnosis/reports/${reportId}/action-plan`)

export const updateActionItemStatus = ({ reportId, itemId, status }) =>
  http.patch(`/diagnosis/reports/${reportId}/action-plan/${itemId}`, { status })

export const submitInterviewFeedback = params => http.post('/feedback/interview', params)

