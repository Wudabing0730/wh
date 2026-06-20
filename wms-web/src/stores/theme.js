import { defineStore } from 'pinia'

const THEME_KEY = 'wms-theme'

export const useThemeStore = defineStore('theme', {
  state: () => ({
    theme: localStorage.getItem(THEME_KEY) || 'dark'
  }),

  getters: {
    isDark: (state) => state.theme === 'dark',
    nextTheme: (state) => (state.theme === 'dark' ? 'light' : 'dark')
  },

  actions: {
    toggleTheme() {
      this.theme = this.theme === 'dark' ? 'light' : 'dark'
      this.apply()
    },

    setTheme(mode) {
      if (mode !== 'dark' && mode !== 'light') return
      this.theme = mode
      this.apply()
    },

    apply() {
      const root = document.documentElement
      root.setAttribute('data-theme', this.theme)

      if (this.theme === 'dark') {
        root.classList.add('dark')
      } else {
        root.classList.remove('dark')
      }

      localStorage.setItem(THEME_KEY, this.theme)
    },

    init() {
      this.apply()
    }
  }
})
