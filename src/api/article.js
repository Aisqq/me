import request from '@/utils/request'

export const getArticlePage = (params) => request.get('/articles/page', { params })
export const saveArticle = (data) => request.post('/articles/save', data)
export const deleteArticle = (id) => request.delete(`/articles/${id}`)
export const getArticleDetail = (id, increaseView = true) => request.get(`/articles/${id}`, { params: { increaseView } })
export const likeArticle = (id) => request.post(`/articles/${id}/like`)
