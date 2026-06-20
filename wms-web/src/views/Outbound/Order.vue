<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>出库管理</span>
          <el-button type="primary" @click="openDialog()">新建出库单</el-button>
        </div>
      </template>
      <div class="search-bar">
        <el-select v-model="statusFilter" placeholder="审核状态" clearable style="width: 140px" @change="loadData">
          <el-option label="待审核" :value="0" />
          <el-option label="已审核" :value="1" />
          <el-option label="已拒绝" :value="2" />
        </el-select>
        <el-input v-model="keyword" placeholder="搜索单号" style="width: 200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="orderId" label="ID" width="60" />
        <el-table-column prop="orderNo" label="出库单号" width="170" />
        <el-table-column label="产品" width="120">
          <template #default="{ row }">{{ getProductName(row.productId) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="department" label="领用部门" width="120" />
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'warning'" size="small">
              {{ row.status === 1 ? '已审核' : row.status === 2 ? '已拒绝' : '待审核' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="success" @click="handleConfirm(row)">审核通过</el-button>
            <el-button v-if="row.status === 0" size="small" type="warning" @click="handleReject(row)">拒绝</el-button>
            <el-button v-if="row.status !== 1" size="small" type="danger" @click="handleDelete(row.orderId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total"
          layout="total, prev, pager, next" @current-change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新建出库单" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="产品">
          <el-select v-model="form.productId" placeholder="选择产品" filterable>
            <el-option v-for="p in products" :key="p.productId" :label="p.productName + ' (' + p.productCode + ')'" :value="p.productId" />
          </el-select>
        </el-form-item>
        <el-form-item label="出库数量">
          <el-input-number v-model="form.quantity" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="单价">
          <el-input-number v-model="form.unitPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="领用部门">
          <el-input v-model="form.department" />
        </el-form-item>
        <el-form-item label="申请人">
          <el-input v-model="form.applicant" />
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
import { outboundList, outboundSave, outboundConfirm, outboundReject, outboundDelete } from '@/api/outbound'
import { productAll } from '@/api/base'
import { useUserStore } from '@/stores/user'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')
const statusFilter = ref(null)
const dialogVisible = ref(false)
const products = ref([])
const userStore = useUserStore()
const form = reactive({ productId: null, quantity: 0, unitPrice: null, department: '', applicant: '', remark: '' })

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
  if (keyword.value) params.keyword = keyword.value
  const res = await outboundList(params)
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

const openDialog = () => {
  Object.assign(form, { productId: null, quantity: 0, unitPrice: null, department: '', applicant: '', remark: '' })
  dialogVisible.value = true
}

const handleSave = async () => {
  await outboundSave({ ...form, operatorId: userStore.user.userId })
  ElMessage.success('出库单创建成功')
  dialogVisible.value = false
  loadData()
}

const handleConfirm = async (row) => {
  await ElMessageBox.confirm('确认审核通过？审核后将扣减库存', '提示', { type: 'warning' })
  try {
    await outboundConfirm(row.orderId, { operatorId: userStore.user.userId })
    ElMessage.success('审核通过')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '审核失败')
  }
}

const handleReject = async (row) => {
  await ElMessageBox.confirm('确认拒绝？', '提示', { type: 'warning' })
  try {
    await outboundReject(row.orderId, { operatorId: userStore.user.userId })
    ElMessage.success('已拒绝')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '操作失败')
  }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
  try {
    await outboundDelete(id)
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
