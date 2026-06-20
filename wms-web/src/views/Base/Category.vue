<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>产品类别管理</span>
          <el-button type="primary" @click="openDialog()">新增类别</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe row-key="categoryId" default-expand-all>
        <el-table-column prop="categoryId" label="ID" width="80" />
        <el-table-column prop="categoryName" label="类别名称" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.categoryId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑类别' : '新增类别'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="类别名称">
          <el-input v-model="form.categoryName" />
        </el-form-item>
        <el-form-item label="父类别">
          <el-select v-model="form.parentId" clearable placeholder="顶级类别">
            <el-option v-for="c in tableData" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { categoryList, categorySave, categoryUpdate, categoryDelete } from '@/api/base'

const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)
const form = reactive({ categoryName: '', parentId: null, sortOrder: 0 })

onMounted(() => loadData())

const loadData = async () => {
  const res = await categoryList()
  tableData.value = res.data
}

const openDialog = (row) => {
  if (row) {
    isEdit.value = true
    currentId.value = row.categoryId
    Object.assign(form, { categoryName: row.categoryName, parentId: row.parentId, sortOrder: row.sortOrder || 0 })
  } else {
    isEdit.value = false
    currentId.value = null
    Object.assign(form, { categoryName: '', parentId: null, sortOrder: 0 })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (isEdit.value) {
      await categoryUpdate({ categoryId: currentId.value, ...form, status: 1 })
    } else {
      await categorySave({ ...form, status: 1 })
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
    await categoryDelete(id)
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
