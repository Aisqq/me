import request from '@/utils/request'

export const getVideoPage = (params) => request.get('/videos/page', { params })
export const saveVideo = (data) => request.post('/videos/save', data)
export const deleteVideo = (id) => request.delete(`/videos/${id}`)
export const getVideoDetail = (id, increasePlay = true) => request.get(`/videos/${id}`, { params: { increasePlay } })
export const saveVideoProgress = (data) => request.post('/videos/progress', data)
export const getVideoProgress = (params) => request.get('/videos/progress', { params })

const uploadFile = (url, file, onUploadProgress) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post(url, formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    onUploadProgress
  })
}

export const uploadVideoCover = (file, onUploadProgress) => uploadFile('/files/upload/image', file, onUploadProgress)
export const uploadVideoFile = (file, onUploadProgress) => uploadFile('/files/upload/video', file, onUploadProgress)
