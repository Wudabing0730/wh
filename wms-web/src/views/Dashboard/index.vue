<template>
  <div class="dashboard">
    <h2>数据大屏</h2>
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value primary">{{ overview.totalProducts || 0 }}</div>
          <div class="stat-label">在库品类数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ fmtQuantity(overview.totalQuantity) }}</div>
          <div class="stat-label">库存总件数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card warning"
          :class="{ clickable: canAccess('inbound:order:list') }"
          @click="canAccess('inbound:order:list') && $router.push('/inbound/order')">
          <div class="stat-value">{{ overview.pendingInbound || 0 }}</div>
          <div class="stat-label">待审核入库</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card danger"
          :class="{ clickable: canAccess('outbound:order:list') }"
          @click="canAccess('outbound:order:list') && $router.push('/outbound/order')">
          <div class="stat-value">{{ overview.pendingOutbound || 0 }}</div>
          <div class="stat-label">待审核出库</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card info">
          <div class="stat-value">{{ overview.lowStockCount || 0 }}</div>
          <div class="stat-label">低于安全库存</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card"
          :class="{ clickable: canAccess('check:task:list') }"
          @click="canAccess('check:task:list') && $router.push('/stock/check')">
          <div class="stat-value">{{ overview.pendingCheck || 0 }}</div>
          <div class="stat-label">待处理盘点</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card>
          <template #header><span>出入库统计</span></template>
          <div ref="chart1Ref" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>库存分布</span></template>
          <div ref="chart2Ref" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { dashboardOverview, dashboardCharts } from '@/api/dashboard'
import { productAll } from '@/api/base'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const menus = computed(() => userStore.menus || [])
const canAccess = (perm) => menus.value.includes(perm)

const overview = ref({})
const chart1Ref = ref(null)
const chart2Ref = ref(null)
let chart1, chart2
let products = []

onMounted(async () => {
  const [ovRes, chRes, prodRes] = await Promise.all([
    dashboardOverview(), dashboardCharts(), productAll()
  ])
  overview.value = ovRes.data
  products = prodRes.data

  if (chart1Ref.value) {
    chart1 = echarts.init(chart1Ref.value)
    chart1.setOption({
      tooltip: {},
      xAxis: { type: 'category', data: ['入库单', '出库单'] },
      yAxis: { type: 'value' },
      series: [{
        type: 'bar',
        data: [chRes.data.inboundCount || 0, chRes.data.outboundCount || 0],
        itemStyle: { color: (params) => ['#409EFF', '#F56C6C'][params.dataIndex] }
      }]
    })
  }

  if (chart2Ref.value) {
    chart2 = echarts.init(chart2Ref.value)
    const stockData = chRes.data.stockDistribution || []
    chart2.setOption({
      tooltip: {},
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: stockData.map(s => ({
          name: getProductName(s.productId),
          value: s.quantity
        }))
      }]
    })
  }

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chart1?.dispose()
  chart2?.dispose()
})

const getProductName = (id) => {
  const p = products.find(x => x.productId === id)
  return p ? p.productName : '未知'
}

const fmtQuantity = (val) => {
  if (val == null) return '0'
  const n = Number(val)
  if (n >= 10000) return (n / 10000).toFixed(1) + '万'
  return n.toLocaleString()
}

const handleResize = () => { chart1?.resize(); chart2?.resize() }
</script>

<style scoped>
.dashboard { padding: 0; }
.dashboard h2 { margin-bottom: 16px; }
.stats-row { margin-bottom: 0; }
.stat-card { text-align: center; cursor: default; }
.stat-card.clickable { cursor: pointer; }
.stat-card.warning { background: #fdf6ec; }
.stat-card.danger { background: #fef0f0; }
.stat-card.info { background: #f4f4f5; }
.stat-card .el-card__body { padding: 16px; }
.stat-value { font-size: 32px; font-weight: bold; color: #303133; }
.stat-value.primary { color: #409EFF; }
.stat-label { font-size: 13px; color: #909399; margin-top: 6px; }
</style>