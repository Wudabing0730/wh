<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>借出还库管理</span>
          <el-button type="primary" @click="openDialog()">新建借出登记</el-button>
        </div>
      </template>
      <div class="search-bar">
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 140px" @change="loadData">
          <el-option label="借出中" :value="0" />
          <el-option label="已归还" :value="1" />
          <el-option label="部分归还" :value="2" />
        </el-select>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="recordId" label="ID" width="60" />
        <el-table-column prop="recordNo" label="借条编号" width="180" />
        <el-table-column label="产品" width="120">
          <template #default="{ row }">{{ getProductName(row.productId) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="借出数量" width="100" />
        <el-table-column prop="borrower" label="借用人" width="120" />
        <el-table-column prop="borrowDate" label="借出日期" width="110" />
        <el-table-column prop="expectedReturnDate" label="预计归还" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small">
              {{ row.status === 1 ? '已归还' : row.status === 2 ? '部分归还' : '借出中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button v-if="row.status !== 1" size="small" type="success" @click="openReturnDialog(row)">归还</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.recordId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total"
          layout="total, prev, pager, next" @current-change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新建借出登记" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="产品">
          <el-select v-model="form.productId" placeholder="选择产品" filterable>
            <el-option v-for="p in products" :key="p.productId" :label="p.productName + ' (' + p.productCode + ')'" :value="p.productId" />
          </el-select>
        </el-form-item>
        <el-form-item label="借出数量">
          <el-input-number v-model="form.quantity" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="借用人/部门">
          <el-input v-model="form.borrower" />
        </el-form-item>
        <el-form-item label="预计归还日期">
          <el-date-picker v-model="form.expectedReturnDate" type="date" value-format="YYYY-MM-DD" />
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

    <el-dialog v-model="returnDialogVisible" title="归还登记" width="400px">
      <el-form :model="returnForm" label-width="100px">
        <el-form-item label="待归还数量">
          <span>{{ stillOwedQty }}</span>
        </el-form-item>
        <el-form-item label="归还数量">
          <el-input-number v-model="returnForm.returnQuantity" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="returnDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReturn">确定归还</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { borrowList, borrowSave, borrowReturn, borrowDelete } from '@/api/stock'
import { productAll } from '@/api/base'
import { useUserStore } from '@/stores/user'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const statusFilter = ref(null)
const dialogVisible = ref(false)
const returnDialogVisible = ref(false)
const products = ref([])
const userStore = useUserStore()
const form = reactive({ productId: null, quantity: 0, borrower: '', expectedReturnDate: '', remark: '' })
const returnForm = reactive({ recordId: null, returnQuantity: 0 })
const stillOwedQty = ref(0)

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
  const params = { page: page.value, size: size.value }
  if (statusFilter.value !== null && statusFilter.value !== '') params.status = statusFilter.value
  const res = await borrowList(params)
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

const openDialog = () => {
  Object.assign(form, { productId: null, quantity: 0, borrower: '', expectedReturnDate: '', remark: '' })
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    await borrowSave({ ...form, operatorId: userStore.user.userId })
    ElMessage.success('借出登记成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '保存失败')
  }
}

const openReturnDialog = (row) => {
  returnForm.recordId = row.recordId
  const returned = row.returnQuantity ? Number(row.returnQuantity) : 0
  const owed = Number(row.quantity) - returned
  stillOwedQty.value = owed
  returnForm.returnQuantity = owed > 0 ? owed : 0
  returnDialogVisible.value = true
}

const handleReturn = async () => {
  try {
    await borrowReturn(returnForm.recordId, { returnQuantity: returnForm.returnQuantity })
    ElMessage.success('归还成功')
    returnDialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '归还失败')
  }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
  try {
    await borrowDelete(id)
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
