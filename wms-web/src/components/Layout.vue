<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <el-icon size="20"><Box /></el-icon>
        <span>仓库管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router>
        <template v-for="item in menuItems" :key="item.path">
          <el-menu-item :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <div v-if="userStore.isRoleSwitched" class="role-switch-alert">
        <span>您正在以「{{ userStore.currentRole }}」角色查看系统</span>
        <el-button type="primary" text size="small" @click="restoreRole">恢复默认</el-button>
      </div>
      <el-header class="header">
        <div class="header-left">
          <span class="title-sm">WMS 仓库管理系统</span>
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
            <el-tag size="small" type="info" style="margin-left: 6px">
              {{ userStore.isRoleSwitched ? userStore.currentRole : (userStore.user.roles?.[0] || '') }}
            </el-tag>
          </span>
          <el-button type="danger" text @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { roleList, switchRole as switchRoleApi } from '@/api/system'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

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
.layout-container {
  height: 100vh;
}
.aside {
  background-color: #304156;
  overflow-y: auto;
}
.logo {
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  text-align: center;
  padding: 16px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}
.header {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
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
}
.title-sm {
  font-size: 14px;
  color: #666;
}
.role-switch-alert {
  background: #fdf6ec;
  border-bottom: 1px solid #faecd8;
  color: #e6a23c;
  padding: 6px 20px;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>