<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>库存查询</span>
        </div>
      </template>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="stockId" label="ID" width="60" />
        <el-table-column label="产品" width="120">
          <template #default="{ row }">{{ getProductName(row.productId) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="库存数量" width="120" />
        <el-table-column label="库位" width="150">
          <template #default="{ row }">{{ getLocationName(row.locationId) }}</template>
        </el-table-column>
        <el-table-column prop="lastUpdateTime" label="最后更新时间" width="180" />
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total"
          layout="total, prev, pager, next" @current-change="loadData" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { stockList } from '@/api/stock'
import { productAll, locationList } from '@/api/base'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const products = ref([])
const locations = ref([])

onMounted(async () => {
  const [prodRes, locRes] = await Promise.all([productAll(), locationList()])
  products.value = prodRes.data
  locations.value = locRes.data
  loadData()
})

const loadData = async () => {
  loading.value = true
  const res = await stockList({ page: page.value, size: size.value })
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

const getProductName = (id) => {
  const p = products.value.find(x => x.productId === id)
  return p ? p.productName : ''
}

const getLocationName = (id) => {
  const l = locations.value.find(x => x.locationId === id)
  return l ? l.locationName : ''
}
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-header span { font-size: 15px; font-weight: 600; color: var(--text-primary); }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
