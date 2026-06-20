<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>产品信息管理</span>
          <el-button type="primary" @click="openDialog()">新增产品</el-button>
        </div>
      </template>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索产品名称/编码" style="width: 260px" clearable @clear="loadData" @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="productId" label="ID" width="60" />
        <el-table-column prop="productCode" label="编码" width="120" />
        <el-table-column prop="productName" label="名称" width="150" />
        <el-table-column prop="unit" label="单位" width="60" />
        <el-table-column prop="spec" label="规格" width="140" />
        <el-table-column label="上警戒限" width="100">
          <template #default="{ row }">{{ row.upperLimit }}</template>
        </el-table-column>
        <el-table-column label="下警戒限" width="100">
          <template #default="{ row }">{{ row.lowerLimit }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.productId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑产品' : '新增产品'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="产品编码">
          <el-input v-model="form.productCode" />
        </el-form-item>
        <el-form-item label="产品名称">
          <el-input v-model="form.productName" />
        </el-form-item>
        <el-form-item label="类别">
          <el-select v-model="form.categoryId" placeholder="选择类别">
            <el-option v-for="c in categories" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="计量单位">
          <el-input v-model="form.unit" placeholder="个/箱/件" />
        </el-form-item>
        <el-form-item label="规格型号">
          <el-input v-model="form.spec" />
        </el-form-item>
        <el-form-item label="上警戒限">
          <el-input-number v-model="form.upperLimit" :min="0" />
        </el-form-item>
        <el-form-item label="下警戒限">
          <el-input-number v-model="form.lowerLimit" :min="0" />
        </el-form-item>
        <el-form-item label="默认库位">
          <el-select v-model="form.defaultLocationId" clearable placeholder="选择库位">
            <el-option v-for="l in locations" :key="l.locationId" :label="l.locationName" :value="l.locationId" />
          </el-select>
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
import { productList, productSave, productUpdate, productDelete } from '@/api/base'
import { categoryList } from '@/api/base'
import { locationList } from '@/api/base'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)
const categories = ref([])
const locations = ref([])
const formId = reactive({ productId: null })
const form = reactive({
  productCode: '', productName: '', categoryId: null, unit: '', spec: '',
  upperLimit: null, lowerLimit: null, defaultLocationId: null
})

onMounted(async () => {
  await Promise.all([loadData(), loadCategories(), loadLocations()])
})

const loadData = async () => {
  loading.value = true
  const res = await productList({ page: page.value, size: size.value, keyword: keyword.value })
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

const loadCategories = async () => {
  const res = await categoryList()
  categories.value = res.data
}

const loadLocations = async () => {
  const res = await locationList()
  locations.value = res.data
}

const openDialog = (row) => {
  if (row) {
    isEdit.value = true
    formId.productId = row.productId
    Object.assign(form, {
      productCode: row.productCode, productName: row.productName,
      categoryId: row.categoryId, unit: row.unit, spec: row.spec,
      upperLimit: row.upperLimit, lowerLimit: row.lowerLimit, defaultLocationId: row.defaultLocationId
    })
  } else {
    isEdit.value = false
    formId.productId = null
    Object.assign(form, {
      productCode: '', productName: '', categoryId: null, unit: '', spec: '',
      upperLimit: null, lowerLimit: null, defaultLocationId: null
    })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    const data = { ...form, status: 1 }
    if (isEdit.value) {
      await productUpdate({ ...data, productId: formId.productId })
    } else {
      await productSave(data)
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
    await productDelete(id)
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
.search-bar { margin-bottom: 16px; display: flex; gap: 8px; flex-wrap: wrap; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
