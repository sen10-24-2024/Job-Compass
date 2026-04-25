import http from '@/api/http'

export const getSkillsHeat = params => http.get('/insights/skills-heat', { params })

export const getSalaryDistribution = params => http.get('/insights/salary-distribution', { params })

export const getJobTrend = params => http.get('/insights/job-trend', { params })

