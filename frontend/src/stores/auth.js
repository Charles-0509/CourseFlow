import { defineStore } from 'pinia'
import router from '../router'

const saved = JSON.parse(localStorage.getItem('course-selection-auth') || 'null')

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: saved?.token || '',
    user: saved?.user || null
  }),
  actions: {
    setSession(payload) {
      this.token = payload.token
      this.user = payload
      localStorage.setItem('course-selection-auth', JSON.stringify({ token: this.token, user: this.user }))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('course-selection-auth')
      router.push('/login')
    }
  }
})
