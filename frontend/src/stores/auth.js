import { defineStore } from 'pinia'
import { authApi } from '@/api'
import { USER_TOKEN_KEY, USER_INFO_KEY } from '@/api/http'

function readUser() {
  try {
    const raw = localStorage.getItem(USER_INFO_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem(USER_TOKEN_KEY) || '',
    user: readUser()
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    nickname: (state) => state.user?.nickname || '同学',
    uid: (state) => state.user?.uid || null
  },
  actions: {
    persist() {
      if (this.token) {
        localStorage.setItem(USER_TOKEN_KEY, this.token)
      } else {
        localStorage.removeItem(USER_TOKEN_KEY)
      }
      if (this.user) {
        localStorage.setItem(USER_INFO_KEY, JSON.stringify(this.user))
      } else {
        localStorage.removeItem(USER_INFO_KEY)
      }
    },
    setAuth(data) {
      this.token = data.token
      this.user = data.user
      this.persist()
    },
    setUser(user) {
      this.user = user
      this.persist()
    },
    async fetchMe() {
      if (!this.token) return null
      const user = await authApi.me()
      this.user = user
      this.persist()
      return user
    },
    async logout() {
      try {
        if (this.token) await authApi.logout()
      } catch {
        // 本地退出不依赖服务端结果
      }
      this.token = ''
      this.user = null
      this.persist()
    },
    clear() {
      this.token = ''
      this.user = null
      this.persist()
    }
  }
})
