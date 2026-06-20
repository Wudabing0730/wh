<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h2 class="dashboard-title">数据大屏</h2>
      <span class="dashboard-subtitle">仓库运营概览</span>
    </div>

    <div class="stat-grid">
      <div
        v-for="card in statCards"
        :key="card.key"
        class="stat-card"
        :class="[`stat-card--${card.tone}`, { 'stat-card--clickable': card.link }]"
        @click="card.link && canAccess(card.perm) && $router.push(card.link)"
      >
        <div class="stat-card-badge"></div>
        <div class="stat-card-body">
          <span class="stat-card-label">{{ card.label }}</span>
          <span class="stat-card-value" :ref="el => setStatRef(card.key, el)">
            {{ fmtValue(card.value) }}
          </span>
        </div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="chart-card chart-card--bar">
        <div class="chart-card-header">
          <span class="chart-card-title">出入库统计</span>
        </div>
        <div ref="chart1Ref" class="chart-body"></div>
      </div>
      <div class="chart-card chart-card--pie">
        <div class="chart-card-header">
          <span class="chart-card-title">库存分布</span>
        </div>
        <div ref="chart2Ref" class="chart-body"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { dashboardOverview, dashboardCharts } from '@/api/dashboard'
import { productAll } from '@/api/base'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'

const userStore = useUserStore()
const themeStore = useThemeStore()
const menus = computed(() => userStore.menus || [])
const canAccess = (perm) => menus.value.includes(perm)

const overview = ref({})
const chart1Ref = ref(null)
const chart2Ref = ref(null)
const statRefs = ref({})
let chart1, chart2
let products = []

function setStatRef(key, el) {
  if (el) statRefs.value[key] = el
}

const statCards = computed(() => [
  {
    key: 'totalProducts',
    label: '在库品类数',
    value: overview.value.totalProducts || 0,
    tone: 'accent',
    link: null,
    perm: null
  },
  {
    key: 'totalQuantity',
    label: '库存总件数',
    value: overview.value.totalQuantity || 0,
    tone: 'primary',
    link: null,
    perm: null
  },
  {
    key: 'pendingInbound',
    label: '待审核入库',
    value: overview.value.pendingInbound || 0,
    tone: 'warning',
    link: '/inbound/order',
    perm: 'inbound:order:list'
  },
  {
    key: 'pendingOutbound',
    label: '待审核出库',
    value: overview.value.pendingOutbound || 0,
    tone: 'danger',
    link: '/outbound/order',
    perm: 'outbound:order:list'
  },
  {
    key: 'lowStockCount',
    label: '低于安全库存',
    value: overview.value.lowStockCount || 0,
    tone: 'info',
    link: null,
    perm: null
  },
  {
    key: 'pendingCheck',
    label: '待处理盘点',
    value: overview.value.pendingCheck || 0,
    tone: 'success',
    link: '/stock/check',
    perm: 'check:task:list'
  }
])

const chartColors = computed(() => ({
  text: themeStore.isDark ? '#8895a7' : '#4a5568',
  muted: themeStore.isDark ? '#556070' : '#8895a8',
  border: themeStore.isDark ? '#1e2d3d' : '#dde1e6',
  accent: '#f0a500',
  danger: '#ff5c5c',
  success: '#00c48c',
  info: '#60a5fa',
  bg: 'transparent'
}))

function buildBarOption(chData) {
  const c = chartColors.value
  return {
    tooltip: {
      backgroundColor: themeStore.isDark ? '#1a2736' : '#ffffff',
      borderColor: c.border,
      textStyle: { color: c.text, fontSize: 12 }
    },
    grid: { left: 40, right: 20, top: 20, bottom: 24 },
    xAxis: {
      type: 'category',
      data: ['入库单', '出库单'],
      axisLine: { lineStyle: { color: c.border } },
      axisTick: { show: false },
      axisLabel: { color: c.text, fontSize: 12 },
      nameTextStyle: { color: c.text }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: c.border, type: 'dashed' } },
      axisLabel: { color: c.muted, fontSize: 11 },
      nameTextStyle: { color: c.text }
    },
    series: [{
      type: 'bar',
      barWidth: 48,
      itemStyle: {
        borderRadius: [2, 2, 0, 0],
        color: (p) => p.dataIndex === 0 ? c.accent : c.danger
      },
      emphasis: {
        itemStyle: {
          color: (p) => p.dataIndex === 0 ? '#ffb81c' : '#ff7070'
        }
      },
      data: [
        { value: chData.inboundCount || 0, itemStyle: { color: c.accent } },
        { value: chData.outboundCount || 0, itemStyle: { color: c.danger } }
      ],
      label: {
        show: true,
        position: 'top',
        color: c.text,
        fontSize: 13,
        fontWeight: 600,
        fontFamily: "'JetBrains Mono', monospace"
      }
    }]
  }
}

function buildPieOption(chData) {
  const c = chartColors.value
  const stockData = chData.stockDistribution || []
  const pieColors = ['#f0a500', '#00c48c', '#ff5c5c', '#60a5fa', '#a78bfa', '#f472b6', '#fb923c', '#22d3ee']
  return {
    tooltip: {
      backgroundColor: themeStore.isDark ? '#1a2736' : '#ffffff',
      borderColor: c.border,
      textStyle: { color: c.text, fontSize: 12 },
      formatter: (p) => `${p.name}: ${p.value} 件 (${p.percent}%)`
    },
    legend: {
      bottom: 0,
      textStyle: { color: c.text, fontSize: 11 },
      itemWidth: 8,
      itemHeight: 8,
      itemGap: 12
    },
    series: [{
      type: 'pie',
      radius: ['50%', '78%'],
      center: ['50%', '46%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 2,
        borderColor: themeStore.isDark ? '#0f1923' : '#f5f6f8',
        borderWidth: 2
      },
      label: {
        show: false
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 13,
          fontWeight: 'bold',
          color: c.text
        },
        scaleSize: 8
      },
      data: stockData.map((s, i) => ({
        name: getProductName(s.productId),
        value: s.quantity,
        itemStyle: { color: pieColors[i % pieColors.length] }
      }))
    }]
  }
}

function initCharts(chData) {
  if (chart1Ref.value) {
    if (chart1) chart1.dispose()
    chart1 = echarts.init(chart1Ref.value)
    chart1.setOption(buildBarOption(chData))
  }
  if (chart2Ref.value) {
    if (chart2) chart2.dispose()
    chart2 = echarts.init(chart2Ref.value)
    chart2.setOption(buildPieOption(chData))
  }
}

let chartData = null

onMounted(async () => {
  const [ovRes, chRes, prodRes] = await Promise.all([
    dashboardOverview(), dashboardCharts(), productAll()
  ])
  overview.value = ovRes.data || {}
  products = prodRes.data || []
  chartData = chRes.data || {}

  await nextTick()
  initCharts(chartData)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chart1?.dispose()
  chart2?.dispose()
})

watch(() => themeStore.theme, () => {
  if (chartData) {
    nextTick(() => initCharts(chartData))
  }
})

function getProductName(id) {
  const p = products.find(x => x.productId === id)
  return p ? p.productName : '未知'
}

function fmtValue(val) {
  if (val == null) return '0'
  const n = Number(val)
  return n.toLocaleString()
}

function handleResize() {
  chart1?.resize()
  chart2?.resize()
}
</script>

<style scoped>
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

.dashboard-header {
  margin-bottom: 24px;
}

.dashboard-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 1px;
  margin: 0 0 4px 0;
}

.dashboard-subtitle {
  font-size: 12px;
  color: var(--text-muted);
  letter-spacing: 1.5px;
  text-transform: uppercase;
}

/* ========== Stat Grid ========== */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

@media (max-width: 1200px) {
  .stat-grid { grid-template-columns: repeat(3, 1fr); }
}

/* ========== Stat Card ========== */
.stat-card {
  position: relative;
  background: var(--bg-secondary);
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  padding: 16px 16px 16px 20px;
  transition: all var(--transition-fast);
  overflow: hidden;
  min-height: 80px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.stat-card:hover {
  border-color: var(--border-hover);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stat-card--clickable {
  cursor: pointer;
}

.stat-card-badge {
  position: absolute;
  left: 0;
  top: 8px;
  bottom: 8px;
  width: 3px;
  border-radius: 0 2px 2px 0;
}

.stat-card--accent .stat-card-badge { background: var(--accent); }
.stat-card--primary .stat-card-badge { background: var(--accent); }
.stat-card--warning .stat-card-badge { background: #f0a500; }
.stat-card--danger .stat-card-badge { background: #ff5c5c; }
.stat-card--info .stat-card-badge { background: #60a5fa; }
.stat-card--success .stat-card-badge { background: #00c48c; }

.stat-card-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-card-label {
  font-size: 11px;
  color: var(--text-muted);
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

.stat-card-value {
  font-size: 26px;
  font-weight: 600;
  color: var(--text-primary);
  font-family: var(--font-mono);
  line-height: 1;
  letter-spacing: -0.5px;
}

/* ========== Chart Grid ========== */
.chart-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
}

@media (max-width: 900px) {
  .chart-grid { grid-template-columns: 1fr; }
}

/* ========== Chart Card ========== */
.chart-card {
  background: var(--bg-secondary);
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  padding: 20px;
  min-height: 360px;
  display: flex;
  flex-direction: column;
}

.chart-card-header {
  margin-bottom: 8px;
  flex-shrink: 0;
}

.chart-card-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

.chart-body {
  flex: 1;
  min-height: 300px;
}
</style>
