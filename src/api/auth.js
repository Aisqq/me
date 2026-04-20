import request from '@/utils/request'

export const sendEmailCode = (data) => request.post('/auth/email-code', data)
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
