<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="openDialog()">新增角色</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="roleId" label="ID" width="60" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleDesc" label="描述" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="warning" @click="openPermDialog(row)">权限</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.roleId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="角色名称">
          <el-input v-model="form.roleName" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.roleDesc" type="textarea" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="permDialogVisible" title="分配权限" width="600px">
      <el-tree
        ref="permTreeRef"
        :data="permTree"
        show-checkbox
        node-key="permissionId"
        :props="{ label: 'permissionName', children: 'children' }"
        :default-checked-keys="checkedPermIds" />
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePerms">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { roleList, roleSave, roleUpdate, roleDelete, rolePermissions, roleSetPermissions, permissionList } from '@/api/system'

const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({ roleName: '', roleDesc: '', status: 1 })
const currentRoleId = ref(null)
const permDialogVisible = ref(false)
const permTree = ref([])
const checkedPermIds = ref([])
const permTreeRef = ref(null)

onMounted(() => { loadData() })

const loadData = async () => {
  const res = await roleList()
  tableData.value = res.data
}

const openDialog = (row) => {
  if (row) {
    isEdit.value = true
    currentRoleId.value = row.roleId
    Object.assign(form, { roleName: row.roleName, roleDesc: row.roleDesc, status: row.status })
  } else {
    isEdit.value = false
    currentRoleId.value = null
    Object.assign(form, { roleName: '', roleDesc: '', status: 1 })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (isEdit.value) {
    await roleUpdate({ roleId: currentRoleId.value, ...form })
  } else {
    await roleSave({ ...form })
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除该角色？', '提示', { type: 'warning' })
  await roleDelete(id)
  ElMessage.success('删除成功')
  loadData()
}

const openPermDialog = async (row) => {
  currentRoleId.value = row.roleId
  const [permRes, rolePermRes] = await Promise.all([permissionList(), rolePermissions(row.roleId)])
  const allPerms = permRes.data
  const menuPerms = allPerms.filter(p => p.resourceType === 'menu')
  const buildTree = (items, parentId) => {
    return items
      .filter(i => !parentId ? !i.parentId : i.parentId === parentId)
      .map(i => ({ ...i, children: buildTree(items, i.permissionId) }))
  }
  permTree.value = buildTree(menuPerms, null)
  checkedPermIds.value = rolePermRes.data
  permDialogVisible.value = true
}

const handleSavePerms = async () => {
  const keys = permTreeRef.value.getCheckedKeys()
  const halfKeys = permTreeRef.value.getHalfCheckedKeys()
  await roleSetPermissions(currentRoleId.value, [...keys, ...halfKeys])
  ElMessage.success('权限保存成功')
  permDialogVisible.value = false
}
</script>

<style scoped>
.page { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
