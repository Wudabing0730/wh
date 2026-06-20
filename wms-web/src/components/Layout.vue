<template>
  <el-container class="layout">
    <el-aside class="sidebar">
      <div class="logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
            <path d="M3 9l9-7 9 7v11a2 2 0 01-2 2H5a2 2 0 01-2-2z"/>
            <polyline points="9 22 9 12 15 12 15 22"/>
          </svg>
        </div>
        <div class="logo-info">
          <span class="logo-title">WMS</span>
          <span class="logo-sub">仓库管理系统</span>
        </div>
      </div>

      <div class="menu-wrapper">
        <el-menu
          :default-active="activeMenu"
          background-color="transparent"
          text-color="#6b7a90"
          active-text-color="#f0a500"
          router
        >
          <el-menu-item
            v-for="item in menuItems"
            :key="item.path"
            :index="item.path"
            class="sidebar-menu-item"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </el-menu>
      </div>

      <div class="sidebar-footer">
        <button class="theme-btn" @click="themeStore.toggleTheme()">
          <el-icon size="16"><component :is="themeStore.isDark ? 'Sunny' : 'Moon'" /></el-icon>
          <span>{{ themeStore.isDark ? '亮色模式' : '暗色模式' }}</span>
        </button>
      </div>
    </el-aside>

    <el-container class="main-area">
      <div
        v-if="userStore.isRoleSwitched && userStore.currentRole !== '系统管理员'"
        class="role-banner"
      >
        <el-icon><Warning /></el-icon>
        <span>您正在以「{{ userStore.currentRole }}」角色查看系统</span>
        <el-button type="primary" text size="small" @click="restoreRole">恢复默认</el-button>
      </div>

      <el-header class="header">
        <div class="header-left">
          <span class="breadcrumb-hint">{{ route.meta.title || '' }}</span>
        </div>
        <div class="header-right">
          <el-select
            v-if="userStore.user?.roles?.includes('系统管理员')"
            v-model="selectedRoleId"
            placeholder="切换角色"
            size="small"
            style="width: 140px"
            @change="handleRoleSwitch"
          >
            <el-option
              v-for="role in roleOptions"
              :key="role.roleId"
              :label="role.roleName"
              :value="role.roleId"
            />
          </el-select>
          <span class="user-info" v-if="userStore.user">
            <el-icon><User /></el-icon>
            {{ userStore.user.realName || userStore.user.username }}
          </span>
          <el-button type="danger" text size="small" @click="logout">退出</el-button>
        </div>
      </el-header>

      <el-main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import { roleList, switchRole as switchRoleApi } from '@/api/system'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()

const menuIconMap = {
  '/dashboard': 'DataAnalysis',
  '/system/user': 'User',
  '/system/role': 'Avatar',
  '/base/category': 'Collection',
  '/base/location': 'Location',
  '/base/product': 'Goods',
  '/inbound/order': 'Download',
  '/outbound/order': 'Upload',
  '/stock/current': 'List',
  '/stock/borrow': 'Share',
  '/stock/check': 'Checked'
}

const activeMenu = computed(() => route.path)

const menuItems = computed(() => {
  const menus = userStore.menus || []
  return router.getRoutes()
    .filter(r => r.meta.menu && r.path.startsWith('/'))
    .filter(r => {
      if (!r.meta.perm) return true
      return menus.includes(r.meta.perm)
    })
    .map(r => ({
      path: r.path,
      title: r.meta.title,
      icon: menuIconMap[r.path] || 'Menu'
    }))
    .sort((a, b) => {
      const order = ['/dashboard', '/inbound/order', '/outbound/order',
        '/stock/current', '/stock/borrow', '/stock/check',
        '/base/category', '/base/product', '/base/location',
        '/system/user', '/system/role']
      const ia = order.indexOf(a.path)
      const ib = order.indexOf(b.path)
      return (ia === -1 ? 99 : ia) - (ib === -1 ? 99 : ib)
    })
})

const roleOptions = ref([])
const selectedRoleId = ref(null)

onMounted(async () => {
  try {
    const res = await roleList()
    const isAdmin = userStore.user?.roles?.includes('系统管理员')
    roleOptions.value = isAdmin ? (res.data || [])
      : (res.data || []).filter(r => userStore.user?.roles?.includes(r.roleName))
  } catch (e) {
    // ignore
  }
  if (userStore.isRoleSwitched) {
    const saved = sessionStorage.getItem('selectedRoleId')
    if (saved) {
      selectedRoleId.value = Number(saved)
    }
  }
})

watch(() => userStore.isRoleSwitched, (val) => {
  if (!val) {
    selectedRoleId.value = null
    sessionStorage.removeItem('selectedRoleId')
  }
})

const handleRoleSwitch = async (roleId) => {
  if (!roleId) {
    restoreRole()
    return
  }
  try {
    const res = await switchRoleApi(roleId)
    const { roleName, menus } = res.data
    userStore.switchRole(roleName, menus)
    selectedRoleId.value = roleId
    sessionStorage.setItem('selectedRoleId', String(roleId))
    ElMessage.success(`已切换到「${roleName}」角色`)
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '角色切换失败')
    selectedRoleId.value = null
    sessionStorage.removeItem('selectedRoleId')
  }
}

const restoreRole = () => {
  const prevRole = userStore.currentRole
  userStore.restoreRole()
  selectedRoleId.value = null
  sessionStorage.removeItem('selectedRoleId')
  if (prevRole) {
    ElMessage.info(`已恢复默认角色`)
  }
}

const logout = () => {
  userStore.logout()
  sessionStorage.removeItem('selectedRoleId')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
  font-family: var(--font-body);
}

/* ========== Sidebar ========== */
.sidebar {
  width: var(--sidebar-width) !important;
  background: var(--bg-sidebar);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-right: 1px solid rgba(255, 255, 255, 0.04);
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.logo-icon {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--accent);
  flex-shrink: 0;
}

.logo-icon svg {
  width: 100%;
  height: 100%;
}

.logo-info {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.logo-title {
  font-size: 16px;
  font-weight: 700;
  color: #e8ecf1;
  letter-spacing: 2px;
  font-family: var(--font-mono);
}

.logo-sub {
  font-size: 11px;
  color: #6b7a90;
  letter-spacing: 1px;
}

/* ========== Menu ========== */
.menu-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

.menu-wrapper :deep(.el-menu) {
  border-right: none;
}

.menu-wrapper :deep(.el-menu-item) {
  height: 40px;
  line-height: 40px;
  font-size: 13px;
  padding-left: 20px !important;
  margin: 2px 8px;
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
  position: relative;
  border-left: 3px solid transparent;
}

.menu-wrapper :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.04) !important;
}

.menu-wrapper :deep(.el-menu-item.is-active) {
  background: rgba(240, 165, 0, 0.1) !important;
  border-left-color: var(--accent);
}

.menu-wrapper :deep(.el-menu-item .el-icon) {
  font-size: 16px;
  margin-right: 8px;
}

/* ========== Sidebar Footer ========== */
.sidebar-footer {
  padding: 10px 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.theme-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 8px 10px;
  border: none;
  border-radius: var(--radius-sm);
  background: rgba(255, 255, 255, 0.03);
  color: #6b7a90;
  font-size: 12px;
  font-family: var(--font-body);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.theme-btn:hover {
  background: rgba(255, 255, 255, 0.06);
  color: #8895a7;
}

/* ========== Main Area ========== */
.main-area {
  background: var(--bg-primary);
}

/* ========== Role Banner ========== */
.role-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 20px;
  background: var(--warning-light);
  border-bottom: 1px solid rgba(240, 165, 0, 0.15);
  color: var(--warning);
  font-size: 13px;
  flex-shrink: 0;
}

.role-banner .el-button {
  margin-left: auto;
}

/* ========== Header ========== */
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 48px;
  background: var(--bg-header);
  border-bottom: 1px solid var(--border);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
}

.breadcrumb-hint {
  font-size: 13px;
  color: var(--text-muted);
  letter-spacing: 0.3px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--text-secondary);
}

/* ========== Content ========== */
.content {
  padding: 24px;
  background: var(--bg-primary);
  overflow-y: auto;
}

/* ========== Page Transitions ========== */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(6px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
</style>
