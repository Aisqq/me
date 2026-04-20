import request from '@/utils/request'

export const generateExam = (data) => request.post('/exams/generate', data)
export const submitExam = (data) => request.post('/exams/submit', data)
export const getExamDetail = (id) => request.get(`/exams/${id}`)
export const getExamPage = (params) => request.get('/exams/page', { params })
