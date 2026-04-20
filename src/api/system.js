import request from '@/utils/request'

export const getUserDetail = (id) => request.get(`/users/${id}`)
export const getUserPage = (params) => request.get('/users/page', { params })
export const updateUserProfile = (data) => request.put('/users/profile', data)
export const updateUserStatus = (data) => request.put('/users/status', data)
export const getCategoryPage = (params) => request.get('/categories/page', { params })
export const saveCategory = (data) => request.post('/categories/save', data)
export const deleteCategory = (id) => request.delete(`/categories/${id}`)
export const getCategoryTree = (params) => request.get('/categories/tree', { params })
export const getRoleList = () => request.get('/roles/list')
export const saveRole = (data) => request.post('/roles/save', data)
export const assignRoles = (data) => request.post('/roles/assign', data)
