<template>
  <div class="page">
    <el-card>
      <template #header><span>权限分配</span></template>
      <p class="tip">在「角色管理」中为每个角色分配权限即可，此页面仅供查看所有权限定义。</p>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="permissionId" label="ID" width="80" />
        <el-table-column prop="permissionCode" label="权限编码" width="200" />
        <el-table-column prop="permissionName" label="权限名称" width="180" />
        <el-table-column prop="resourceType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.resourceType === 'menu' ? 'primary' : 'info'">{{ row.resourceType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="parentId" label="父ID" width="80" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { permissionList } from '@/api/system'

const tableData = ref([])
onMounted(async () => { const res = await permissionList(); tableData.value = res.data })
</script>

<style scoped>
.tip { color: var(--text-muted); font-size: 13px; margin-bottom: 16px; }
</style>
