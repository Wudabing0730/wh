<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>库位管理</span>
          <el-button type="primary" @click="openDialog()">新增库位</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="locationId" label="ID" width="80" />
        <el-table-column prop="locationCode" label="库位编码" />
        <el-table-column prop="locationName" label="库位名称" />
        <el-table-column prop="zone" label="区域" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.locationId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑库位' : '新增库位'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="库位编码">
          <el-input v-model="form.locationCode" />
        </el-form-item>
        <el-form-item label="库位名称">
          <el-input v-model="form.locationName" />
        </el-form-item>
        <el-form-item label="区域">
          <el-input v-model="form.zone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { locationList, locationSave, locationUpdate, locationDelete } from '@/api/base'

const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)
const form = reactive({ locationCode: '', locationName: '', zone: '' })

onMounted(() => loadData())

const loadData = async () => {
  const res = await locationList()
  tableData.value = res.data
}

const openDialog = (row) => {
  if (row) {
    isEdit.value = true
    currentId.value = row.locationId
    Object.assign(form, { locationCode: row.locationCode, locationName: row.locationName, zone: row.zone })
  } else {
    isEdit.value = false
    currentId.value = null
    Object.assign(form, { locationCode: '', locationName: '', zone: '' })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (isEdit.value) {
      await locationUpdate({ locationId: currentId.value, ...form, status: 1 })
    } else {
      await locationSave({ ...form, status: 1 })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '保存失败')
  }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
  try {
    await locationDelete(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '删除失败')
  }
}
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-header span { font-size: 15px; font-weight: 600; color: var(--text-primary); }
</style>
