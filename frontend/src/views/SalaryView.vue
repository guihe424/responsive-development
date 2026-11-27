<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useFilterStore } from '../stores/filter'
import { getSalaryByCollege, getSalaryByDegree, getSalaryDistribution, getTrend } from '../api'
import PageBanner from '../components/layout/PageBanner.vue'
import FilterBar from '../components/common/FilterBar.vue'
import StatCards from '../components/common/StatCards.vue'
import BaseChart from '../components/common/BaseChart.vue'
import InsightGrid from '../components/common/InsightGrid.vue'
import DataNote from '../components/common/DataNote.vue'
import { axisTooltip, baseGrid, CHART_COLORS, verticalGradient } from '../utils/echarts'

const store = useFilterStore()
const { college, year } = storeToRefs(store)

const dist = ref(null)
const trend = ref(null)
const byCollege = ref(null)
const byDegree = ref(null)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const [d, t, c, g] = await Promise.all([
      getSalaryDistribution(college.value),
      getTrend(college.value),
      getSalaryByCollege(year.value),
      getSalaryByDegree(year.value)
    ])
    dist.value = d
    trend.value = t
    byCollege.value = c
    byDegree.value = g
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  store.loadMeta().then(load)
})
watch([college, year], load)

const distOption = computed(() => {
  const d = dist.value
  if (!d) return {}
  return {
    tooltip: axisTooltip({ formatter: p => `${p.name}：${p.value}%` }),
    grid: baseGrid({ top: 30 }),
    xAxis: { type: 'category', data: d.buckets, axisTick: false, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
    series: [{
      type: 'bar', barWidth: '55%', data: d.values,
      label: { show: true, position: 'top', formatter: '{c}%', fontSize: 10 },
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: p => (p.dataIndex === 4
          ? verticalGradient('#f59e0b', '#ef4444')
          : verticalGradient('#3b82f6', '#1e40af'))
      }
    }]
  }
})

const trendOption = computed(() => {
  const t = trend.value
  if (!t) return {}
  return {
    color: CHART_COLORS,
    tooltip: axisTooltip({ valueFormatter: v => `¥${v.toLocaleString()}` }),
    legend: { top: 4, textStyle: { fontSize: 12 } },
    grid: baseGrid({ top: 56 }),
    xAxis: { type: 'category', data: t.years.map(y => `${y} 届`), axisTick: false },
    yAxis: { type: 'value', axisLabel: { formatter: v => `${v / 1000}k` } },
    series: [
      { name: '全校平均', type: 'line', smooth: true, symbolSize: 8, lineStyle: { width: 3 }, data: t.salaries },
      { name: college.value, type: 'line', smooth: true, symbolSize: 8, lineStyle: { width: 3 }, data: t.salaries }
    ]
  }
})

const collegeOption = computed(() => {
  const b = byCollege.value
  if (!b) return {}
  return {
    tooltip: axisTooltip({ formatter: p => `${p.name}：¥${p.value.toLocaleString()}/月` }),
    grid: baseGrid({ top: 30 }),
    xAxis: {
      type: 'category', data: b.colleges, axisTick: false,
      axisLabel: { interval: 0, fontSize: 10, rotate: 28 }
    },
    yAxis: { type: 'value', axisLabel: { formatter: v => `${v / 1000}k` } },
    series: [{
      type: 'bar', barWidth: '55%',
      data: b.values.map((v, i) => ({
        value: v,
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: b.colleges[i] === college.value ? '#f59e0b' : '#3b82f6'
        }
      })),
      label: { show: true, position: 'top', fontSize: 10, formatter: p => `${(p.value / 1000).toFixed(1)}k` }
    }]
  }
})

const degreeOption = computed(() => {
  const g = byDegree.value
  if (!g) return {}
  return {
    tooltip: axisTooltip({ formatter: p => `${p.name}：¥${p.value.toLocaleString()}/月` }),
    grid: baseGrid({ top: 30 }),
    xAxis: { type: 'category', data: g.labels, axisTick: false },
    yAxis: { type: 'value', axisLabel: { formatter: v => `${v / 1000}k` } },
    series: [{
      type: 'bar', barWidth: '45%', data: g.values,
      label: { show: true, position: 'top', fontSize: 11, formatter: p => `¥${(p.value / 1000).toFixed(1)}k` },
      itemStyle: { borderRadius: [6, 6, 0, 0], color: verticalGradient('#8b5cf6', '#6d28d9') }
    }]
  }
})

const insights = [
  { title: '全校平均起薪 ¥9,300', text: '近五年累计增长 <strong>17.7%</strong>，年均涨幅保持在 3%-5% 区间，高于同期物价水平。' },
  { title: '计算机学院起薪领跑', text: '计算机学院平均起薪达 <strong>¥12,300/月</strong>，高出全校平均水平 32%，连续五年位居第一。' },
  { title: '学历溢价明显', text: '硕士生平均起薪比本科生高 <strong>37.6%</strong>，博士生比硕士生高 <strong>21.9%</strong>，深造的经济回报持续显现。' }
]
</script>

<template>
  <PageBanner title="薪资水平分析" subtitle="薪资区间分布、各学院平均起薪、五年薪资趋势与学历薪资差异" />

  <section class="container">
    <FilterBar />
    <StatCards />
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>薪资区间与趋势</h2>
      <p>左侧为当前筛选范围的薪资分布，右侧为近五年平均起薪走势</p>
    </div>
    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">月薪区间分布</h3>
        <p class="card-desc">税前月薪，按当前筛选的学院统计</p>
        <BaseChart :option="distOption" :loading="loading" />
      </div>
      <div class="card">
        <h3 class="card-title">平均起薪五年趋势</h3>
        <p class="card-desc">全校平均与当前学院对比</p>
        <BaseChart :option="trendOption" :loading="loading" />
      </div>
    </div>
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>各学院平均起薪对比</h2>
      <p>当前所选学院以橙色高亮</p>
    </div>
    <div class="card">
      <BaseChart :option="collegeOption" :height="400" :loading="loading" />
    </div>
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>学历薪资差异</h2>
      <p>不同学历层次毕业生的平均起薪对比</p>
    </div>
    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">各学历平均起薪</h3>
        <p class="card-desc">按当前筛选的年份统计</p>
        <BaseChart :option="degreeOption" :loading="loading" />
      </div>
      <InsightGrid :insights="insights" style="grid-template-columns: 1fr;" />
    </div>
  </section>

  <div class="container"><DataNote /></div>
</template>
