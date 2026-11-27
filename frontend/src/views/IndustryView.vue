<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useFilterStore } from '../stores/filter'
import { getIndustries, getIndustryTrend } from '../api'
import PageBanner from '../components/layout/PageBanner.vue'
import FilterBar from '../components/common/FilterBar.vue'
import StatCards from '../components/common/StatCards.vue'
import BaseChart from '../components/common/BaseChart.vue'
import InsightGrid from '../components/common/InsightGrid.vue'
import DataNote from '../components/common/DataNote.vue'
import { axisTooltip, baseGrid, verticalGradient } from '../utils/echarts'

const store = useFilterStore()
const { college, year } = storeToRefs(store)

const industries = ref([])
const trend = ref(null)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const [i, t] = await Promise.all([
      getIndustries(college.value, year.value),
      getIndustryTrend()
    ])
    industries.value = i
    trend.value = t
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  store.loadMeta().then(load)
})
watch([college, year], load)

const industryOption = computed(() => {
  const list = industries.value
  if (!list.length) return {}
  return {
    tooltip: axisTooltip({ formatter: p => `${p.name}<br/>占比：${p.value}%` }),
    grid: baseGrid({ top: 30, left: 20 }),
    xAxis: {
      type: 'category', data: list.map(i => i.name), axisTick: false,
      axisLabel: { interval: 0, fontSize: 10, rotate: 32, color: '#64748b' }
    },
    yAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
    series: [{
      type: 'bar', barWidth: '55%', data: list.map(i => i.share),
      label: { show: true, position: 'top', formatter: '{c}%', fontSize: 10 },
      itemStyle: { borderRadius: [6, 6, 0, 0], color: verticalGradient('#3b82f6', '#1e40af') }
    }]
  }
})

const salaryOption = computed(() => {
  const tops = industries.value.slice(0, 8).reverse()
  if (!tops.length) return {}
  return {
    tooltip: axisTooltip({ formatter: p => `${p.name}<br/>平均起薪：¥${p.value.toLocaleString()}/月` }),
    grid: baseGrid(),
    xAxis: { type: 'value', axisLabel: { formatter: v => `${v / 1000}k` } },
    yAxis: { type: 'category', data: tops.map(i => i.name), axisTick: false },
    series: [{
      type: 'bar', barWidth: '55%', data: tops.map(i => i.salary),
      label: { show: true, position: 'right', fontSize: 10, formatter: p => `¥${(p.value / 1000).toFixed(1)}k` },
      itemStyle: { borderRadius: [0, 6, 6, 0], color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0, colorStops: [{ offset: 0, color: '#0d9488' }, { offset: 1, color: '#14b8a6' }] } }
    }]
  }
})

const trendOption = computed(() => {
  const t = trend.value
  if (!t) return {}
  const colors = ['#2563eb', '#0d9488', '#f59e0b', '#ef4444', '#8b5cf6']
  return {
    color: colors,
    tooltip: axisTooltip({ valueFormatter: v => `${v}%` }),
    legend: { top: 4, textStyle: { fontSize: 11 }, itemWidth: 14 },
    grid: baseGrid({ top: 56 }),
    xAxis: { type: 'category', data: t.years.map(y => `${y} 届`), axisTick: false },
    yAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
    series: Object.entries(t.series).map(([name, data]) => ({
      name, type: 'line', smooth: true, symbolSize: 7, lineStyle: { width: 2.5 }, data
    }))
  }
})

const insights = [
  { title: '信息技术行业蝉联第一', text: '信息技术/互联网吸纳 <strong>24.6%</strong> 的就业毕业生，占比五年提升 <strong>3.6 个百分点</strong>，是增长最快的行业。' },
  { title: '制造业保持基本盘', text: '制造业吸纳 <strong>15.8%</strong>，是机械、材料等工科学院毕业生的主要去处，占工科就业的三成以上。' },
  { title: '金融业起薪位居前列', text: '金融业平均起薪 <strong>¥10,500/月</strong>，仅次于信息技术行业，经管学院毕业生中有约四分之一进入金融业。' }
]
</script>

<template>
  <PageBanner title="行业分布分析" subtitle="毕业生就业行业结构、各行业平均起薪与重点行业占比的年度变化" />

  <section class="container">
    <FilterBar />
    <StatCards />
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>就业行业结构</h2>
      <p>十一大行业吸纳就业人数占比（随学院筛选联动）</p>
    </div>
    <div class="card">
      <BaseChart :option="industryOption" :height="400" :loading="loading" />
    </div>
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>行业起薪与趋势</h2>
      <p>主要行业平均起薪对比，以及重点行业占比的五年变化</p>
    </div>
    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">主要行业平均起薪 TOP8</h3>
        <p class="card-desc">按当前筛选的年份与学院折算</p>
        <BaseChart :option="salaryOption" :loading="loading" />
      </div>
      <div class="card">
        <h3 class="card-title">重点行业占比年度变化</h3>
        <p class="card-desc">近五年五大重点行业占比走势（全校口径）</p>
        <BaseChart :option="trendOption" :loading="loading" />
      </div>
    </div>
  </section>

  <section class="container section">
    <div class="section-head"><h2>核心洞察</h2></div>
    <InsightGrid :insights="insights" />
  </section>

  <div class="container"><DataNote /></div>
</template>
