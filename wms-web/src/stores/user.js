import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: JSON.parse(sessionStorage.getItem('user') || 'null'),
    menus: JSON.parse(sessionStorage.getItem('menus') || '[]'),
    currentRole: JSON.parse(sessionStorage.getItem('currentRole') || 'null'),
    isRoleSwitched: JSON.parse(sessionStorage.getItem('isRoleSwitched') || 'false'),
    originalMenus: JSON.parse(sessionStorage.getItem('originalMenus') || '[]')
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
    switchRole(roleName, menus) {
      if (!this.originalMenus || this.originalMenus.length === 0) {
        this.originalMenus = [...this.menus]
        sessionStorage.setItem('originalMenus', JSON.stringify(this.originalMenus))
      }
      this.currentRole = roleName
      this.isRoleSwitched = true
      this.menus = menus
      sessionStorage.setItem('currentRole', JSON.stringify(roleName))
      sessionStorage.setItem('isRoleSwitched', 'true')
      sessionStorage.setItem('menus', JSON.stringify(menus))
    },
    restoreRole() {
      if (this.originalMenus && this.originalMenus.length > 0) {
        this.menus = [...this.originalMenus]
        sessionStorage.setItem('menus', JSON.stringify(this.menus))
      }
      this.currentRole = null
      this.isRoleSwitched = false
      this.originalMenus = []
      sessionStorage.removeItem('currentRole')
      sessionStorage.setItem('isRoleSwitched', 'false')
      sessionStorage.removeItem('originalMenus')
    },
    logout() {
      this.user = null
      this.menus = []
      this.currentRole = null
      this.isRoleSwitched = false
      this.originalMenus = []
      sessionStorage.clear()
    }
  }
})
