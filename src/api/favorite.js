import request from '@/utils/request'

export const addFavorite = (data) => request.post('/favorites/add', data)
export const removeFavorite = (data) => request.post('/favorites/remove', data)
export const getFavoritePage = (params) => request.get('/favorites/page', { params })
