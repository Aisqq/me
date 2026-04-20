import request from '@/utils/request'

export const globalSearch = (params) => request.get('/search/global', { params })
export const getRecentSearch = (userId, limit = 8) => request.get('/search/recent', { params: { userId, limit } })
export const rebuildSearchIndex = () => request.post('/search/index/rebuild')
