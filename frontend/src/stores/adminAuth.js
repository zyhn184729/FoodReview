import { defineStore } from 'pinia'
import { adminApi } from '@/api'
import { ADMIN_TOKEN_KEY, ADMIN_INFO_KEY } from '@/api/http'

function readAdmin() {
  try {
    const raw = localStorage.getItem(ADMIN_INFO_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export const useAdminAuthStore = defineStore('adminAuth', {
  state: () => ({
    token: localStorage.getItem(ADMIN_TOKEN_KEY) || '',
    user: readAdmin()
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    nickname: (state) => state.user?.nickname || '管理员'
  },
  actions: {
    persist() {
      if (this.token) {
        localStorage.setItem(ADMIN_TOKEN_KEY, this.token)
      } else {
        localStorage.removeItem(ADMIN_TOKEN_KEY)
      }
      if (this.user) {
        localStorage.setItem(ADMIN_INFO_KEY, JSON.stringify(this.user))
      } else {
        localStorage.removeItem(ADMIN_INFO_KEY)
      }
    },
    async login(payload) {
      const data = await adminApi.login(payload)
      this.token = data.token
      this.user = data.user
      this.persist()
      return data
    },
    logout() {
      this.token = ''
      this.user = null
      this.persist()
    }
  }
})
