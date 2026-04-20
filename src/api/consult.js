import request from '@/utils/request'

export const createTicket = (data) => request.post('/consult/ticket', data)
export const getConsultPage = (params) => request.get('/consult/page', { params })
export const getConsultDetail = (id) => request.get(`/consult/${id}`)
export const assignConsult = (data) => request.post('/consult/assign', data)
export const replyConsult = (data) => request.post('/consult/reply', data)
export const updateConsultStatus = (id, status) => request.put(`/consult/${id}/status`, null, { params: { status } })
export const getConsultStats = () => request.get('/consult/stats')
