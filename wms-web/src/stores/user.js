import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: JSON.parse(sessionStorage.getItem('user') || 'null'),
    menus: JSON.parse(sessionStorage.getItem('menus') || '[]')
  }),
  actions: {
    setUser(user) {
      this.user = user
      sessionStorage.setItem('user', JSON.stringify(user))
    },
    setMenus(menus) {
      this.menus = menus
      sessionStorage.setItem('menus', JSON.stringify(menus))
    },
    logout() {
      this.user = null
      this.menus = []
      sessionStorage.clear()
    }
  }
})
