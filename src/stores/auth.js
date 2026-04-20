import { defineStore } from 'pinia'

const TOKEN_KEY = 'law-promo-token'
const USER_KEY = 'law-promo-user'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  }),
  getters: {
    username: (state) => state.user?.nickname || state.user?.username || '未登录',
    roleCodes: (state) => (state.user?.roles || []).map((item) => item.code),
    isSuperAdmin() {
      return this.roleCodes.includes('SUPER_ADMIN')
    },
    isAdmin() {
      return this.roleCodes.includes('SUPER_ADMIN') || this.roleCodes.includes('ADMIN')
    },
    isPureAdmin() {
      return this.roleCodes.includes('ADMIN') && !this.roleCodes.includes('SUPER_ADMIN')
    },
    canUsePractice() {
      return this.roleCodes.includes('SUPER_ADMIN') || this.roleCodes.includes('USER')
    },
    primaryRole() {
      if (this.roleCodes.includes('SUPER_ADMIN')) return '超级管理员'
      if (this.roleCodes.includes('ADMIN')) return '管理员'
      return '普通用户'
    }
  },
  actions: {
    setLogin(payload) {
      this.token = payload.token || ''
      this.user = payload.user || null
      localStorage.setItem(TOKEN_KEY, this.token)
      localStorage.setItem(USER_KEY, JSON.stringify(this.user))
    },
    setUserProfile(user) {
      this.user = user || null
      localStorage.setItem(USER_KEY, JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})
