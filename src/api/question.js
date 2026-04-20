import request from '@/utils/request'

export const getQuestionPage = (params) => request.get('/questions/page', { params })
export const saveQuestion = (data) => request.post('/questions/save', data)
export const deleteQuestion = (id) => request.delete(`/questions/${id}`)
