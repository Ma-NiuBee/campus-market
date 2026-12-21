<template>
  <div>
    <div v-if="error" class="card">
      <div class="alert alert-error">{{ error }}</div>
      <button class="btn btn-sm" @click="load">重试</button>
    </div>
    <template v-else>
      <div class="stat-grid">
        <div class="card stat-card" v-for="c in cards" :key="c.label">
          <div class="stat-label">{{ c.label }}</div>
          <div class="stat-value" :style="{ color: c.color }">{{ c.value }}</div>
          <div class="stat-hint">{{ c.hint }}</div>
        </div>
      </div>

      <div class="chart-grid">
        <div class="card chart-card">
          <div class="chart-head">
            <div>
              <h3>各分类商品数量</h3>
              <p class="muted">柱状图 · 统计全部已发布商品（含审核中）</p>
            </div>
          </div>
          <div ref="categoryRef" class="chart-box"></div>
        </div>

        <div class="card chart-card">
          <div class="chart-head">
            <div>
              <h3>商品状态分布</h3>
              <p class="muted">环形图 · 在售 / 待审核 / 已售出占比</p>
            </div>
          </div>
          <div ref="statusRef" class="chart-box"></div>
        </div>

        <div class="card chart-card">
          <div class="chart-head">
            <div>
              <h3>订单状态分布</h3>
              <p class="muted">饼图 · 待确认 / 已完成 / 已取消</p>
            </div>
          </div>
          <div ref="orderRef" class="chart-box"></div>
        </div>

        <div class="card chart-card">
          <div class="chart-head">
            <div>
              <h3>待审核与在售对比</h3>
              <p class="muted">柱状图 · 当前待审核数量 vs 在售数量</p>
            </div>
          </div>
          <div ref="auditRef" class="chart-box"></div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { adminGetStats } from '../../api/modules'

const stats = ref(null)
const error = ref('')
const categoryRef = ref(null)
const statusRef = ref(null)
const orderRef = ref(null)
const auditRef = ref(null)
let charts = []

const cards = computed(() => {
  const s = stats.value
  if (!s) return []
  return [
    { label: '用户总数', value: s.userCount, color: '#4f46e5', hint: '普通用户 + 管理员' },
    { label: '商品总数', value: s.productCount, color: '#0f172a', hint: `其中在售 ${s.onSaleCount} 件` },
    { label: '订单总数', value: s.orderCount, color: '#0ea5e9', hint: '含待确认 / 已完成 / 已取消' },
    { label: '待审核商品', value: s.pendingAuditCount, color: '#ef4444', hint: '需要在「商品审核」中处理' }
  ]
})

const PALETTE = ['#6366f1', '#22c55e', '#f59e0b', '#ef4444', '#0ea5e9', '#8b5cf6', '#ec4899', '#14b8a6', '#64748b']

function initChart(el, option) {
  if (!el) return null
  const chart = echarts.init(el)
  chart.setOption(option)
  charts.push(chart)
  return chart
}

function render() {
  const s = stats.value
  if (!s) return
  const cats = s.categoryStats || []
  const prodStatus = s.productStatusStats || []
  const orderStatus = s.orderStatusStats || []

  initChart(categoryRef.value, {
    color: ['#6366f1'],
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 18, top: 28, bottom: 34 },
    xAxis: { type: 'category', data: cats.map((c) => c.name), axisLabel: { fontSize: 11, interval: 0 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'bar',
      data: cats.map((c) => c.value),
      barMaxWidth: 34,
      itemStyle: { borderRadius: [6, 6, 0, 0], color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#818cf8' }, { offset: 1, color: '#4f46e5' }]) },
      label: { show: true, position: 'top', fontWeight: 600 }
    }]
  })

  initChart(statusRef.value, {
    color: PALETTE,
    tooltip: { trigger: 'item', formatter: '{b}：{c} 件（{d}%）' },
    legend: { bottom: 0, textStyle: { fontSize: 11 } },
    series: [{
      type: 'pie',
      radius: ['42%', '68%'],
      center: ['50%', '44%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}\n{c} 件', fontSize: 11 },
      data: prodStatus
    }]
  })

  initChart(orderRef.value, {
    color: ['#f59e0b', '#22c55e', '#94a3b8'],
    tooltip: { trigger: 'item', formatter: '{b}：{c} 单（{d}%）' },
    legend: { bottom: 0, textStyle: { fontSize: 11 } },
    series: [{
      type: 'pie',
      radius: ['0%', '62%'],
      center: ['50%', '44%'],
      itemStyle: { borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}\n{c} 单', fontSize: 11 },
      data: orderStatus
    }]
  })

  initChart(auditRef.value, {
    color: ['#ef4444', '#22c55e'],
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 18, top: 28, bottom: 34 },
    xAxis: { type: 'category', data: ['待审核', '在售'], axisLabel: { fontSize: 12 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'bar',
      barMaxWidth: 56,
      data: [
        { value: s.pendingAuditCount, itemStyle: { color: '#ef4444', borderRadius: [6, 6, 0, 0] } },
        { value: s.onSaleCount, itemStyle: { color: '#22c55e', borderRadius: [6, 6, 0, 0] } }
      ],
      label: { show: true, position: 'top', fontWeight: 600 }
    }]
  })
}

async function load() {
  error.value = ''
  try {
    const res = await adminGetStats()
    stats.value = res.data
    await nextTick()
    render()
  } catch (e) {
    error.value = e.message || '统计数据加载失败'
  }
}

function onResize() {
  charts.forEach((c) => c.resize())
}

onMounted(() => {
  load()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  charts.forEach((c) => c.dispose())
  charts = []
})
</script>

<style scoped>
.stat-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 16px; }
.stat-card { padding: 16px 18px; }
.stat-label { font-size: 13px; color: var(--text-secondary); }
.stat-value { font-size: 30px; font-weight: 800; margin: 4px 0 2px; }
.stat-hint { font-size: 12px; color: var(--text-light); }
.chart-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.chart-card { padding: 16px 18px 14px; }
.chart-head h3 { font-size: 15px; margin-bottom: 2px; }
.chart-head p { font-size: 12px; margin-bottom: 8px; }
.chart-box { height: 260px; width: 100%; }
@media (max-width: 1000px) { .stat-grid { grid-template-columns: repeat(2, 1fr); } .chart-grid { grid-template-columns: 1fr; } }
</style>
