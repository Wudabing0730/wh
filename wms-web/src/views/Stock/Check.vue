<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>盘点管理</span>
          <el-button type="primary" @click="openDialog()">新建盘点</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="checkId" label="ID" width="60" />
        <el-table-column prop="checkNo" label="盘点单号" width="160" />
        <el-table-column label="产品" width="120">
          <template #default="{ row }">{{ getProductName(row.productId) }}</template>
        </el-table-column>
        <el-table-column prop="bookQuantity" label="账面数量" width="100" />
        <el-table-column prop="actualQuantity" label="实盘数量" width="100" />
        <el-table-column label="盈亏" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.diffQuantity > 0 ? 'green' : row.diffQuantity < 0 ? 'red' : '' }">
              {{ row.diffQuantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="checkDate" label="盘点日期" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'info' : 'warning'" size="small">
              {{ row.status === 1 ? '已调整' : row.status === 2 ? '已取消' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="success" @click="handleProcess(row.checkId)">盈亏处理</el-button>
            <el-button v-if="row.status === 0" size="small" type="info" @click="handleCancel(row.checkId)">取消</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.checkId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total"
          layout="total, prev, pager, next" @current-change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新建盘点" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="产品">
          <el-select v-model="form.productId" placeholder="选择产品" filterable>
            <el-option v-for="p in products" :key="p.productId" :label="p.productName + ' (' + p.productCode + ')'" :value="p.productId" />
          </el-select>
        </el-form-item>
        <el-form-item label="实盘数量">
          <el-input-number v-model="form.actualQuantity" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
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
import { checkList, checkSave, checkProcess, checkCancel, checkDelete } from '@/api/stock'
import { productAll } from '@/api/base'
import { useUserStore } from '@/stores/user'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const products = ref([])
const userStore = useUserStore()
const form = reactive({ productId: null, actualQuantity: 0, remark: '' })

onMounted(async () => { await Promise.all([loadData(), loadProducts()]) })

const loadProducts = async () => {
  const res = await productAll()
  products.value = res.data
}

const getProductName = (id) => {
  const p = products.value.find(x => x.productId === id)
  return p ? p.productName : ''
}

const loadData = async () => {
  loading.value = true
  const res = await checkList({ page: page.value, size: size.value })
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

const openDialog = () => {
  Object.assign(form, { productId: null, actualQuantity: 0, remark: '' })
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    await checkSave({ ...form, operatorId: userStore.user.userId })
    ElMessage.success('盘点创建成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '创建失败')
  }
}

const handleProcess = async (id) => {
  await ElMessageBox.confirm('确认执行盈亏处理？将以实盘数量更新库存', '提示', { type: 'warning' })
  try {
    await checkProcess(id)
    ElMessage.success('盈亏处理完成')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '处理失败')
  }
}

const handleCancel = async (id) => {
  await ElMessageBox.confirm('确认取消该盘点？', '提示', { type: 'warning' })
  try {
    await checkCancel(id)
    ElMessage.success('已取消')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '操作失败')
  }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
  try {
    await checkDelete(id)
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
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
