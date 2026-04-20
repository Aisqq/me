import axios from 'axios'
import { ElMessage } from 'element-plus'

const TOKEN_KEY = 'law-promo-token'
const USER_KEY = 'law-promo-user'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const isAuthApi = config.url?.includes('/auth/')
  const token = localStorage.getItem(TOKEN_KEY)
  if (!isAuthApi && token) {
    config.headers.Authorization = token.startsWith('Bearer ') ? token : `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (typeof res?.code !== 'undefined' && res.code !== 200) {
      const message = res.message || '请求失败'
      ElMessage.error(message)
      return Promise.reject(new Error(message))
    }
    return res?.data ?? res
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络异常，请稍后重试'

    if (status === 401) {
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
      if (window.location.pathname !== '/login') {
        ElMessage.error('登录状态已失效，请重新登录')
        window.location.href = '/login'
      }
    } else if (status === 403) {
      ElMessage.error(error.response?.data?.message || '你没有权限执行该操作')
    } else {
      ElMessage.error(message)
    }

    return Promise.reject(error)
  }
)

export default request
