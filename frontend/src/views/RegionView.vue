<script setup>
import { computed, onMounted, ref } from 'vue'
import { getRegion } from '../api'
import PageBanner from '../components/layout/PageBanner.vue'
import FilterBar from '../components/common/FilterBar.vue'
import StatCards from '../components/common/StatCards.vue'
import BaseChart from '../components/common/BaseChart.vue'
import InsightGrid from '../components/common/InsightGrid.vue'
import DataNote from '../components/common/DataNote.vue'
import { axisTooltip, baseGrid, horizontalGradient } from '../utils/echarts'

// 地域流向为全校口径数据
const region = ref(null)
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    region.value = await getRegion()
  } finally {
    loading.value = false
  }
})

const provinceOption = computed(() => {
  const list = region.value?.provinces?.slice().reverse() ?? []
  if (!list.length) return {}
  return {
    tooltip: axisTooltip({ formatter: p => `${p.name}<br/>流向占比：${p.value}%` }),
    grid: baseGrid(),
    xAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
    yAxis: { type: 'category', data: list.map(r => r.name), axisTick: false },
    series: [{
      type: 'bar', barWidth: '55%', data: list.map(r => r.share),
      label: { show: true, position: 'right', formatter: '{c}%', fontSize: 10 },
      itemStyle: {
        borderRadius: [0, 6, 6, 0],
        color: p => (p.dataIndex >= list.length - 3 ? horizontalGradient('#2563eb', '#0d9488') : '#93c5fd')
      }
    }]
  }
})

const tierOption = computed(() => {
  const t = region.value?.cityTiers ?? []
  if (!t.length) return {}
  return {
    color: ['#2563eb', '#0d9488', '#f59e0b', '#8b5cf6'],
    tooltip: { trigger: 'item', formatter: '{b}<br/>{c}%（{d}%）', confine: true },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
    series: [{
      type: 'pie', radius: ['40%', '66%'], center: ['50%', '44%'],
      label: { formatter: '{b}\n{c}%', fontSize: 11 },
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      data: t.map(x => ({ name: x.name, value: x.share }))
    }]
  }
})

const retentionOption = computed(() => {
  const r = region.value
  if (!r) return {}
  return {
    tooltip: axisTooltip({ formatter: p => `${p.name}<br/>本省就业占比：${p.value}%` }),
    grid: baseGrid({ top: 30 }),
    xAxis: { type: 'category', data: r.years.map(y => `${y} 届`), axisTick: false },
    yAxis: { type: 'value', min: 15, max: 22, axisLabel: { formatter: '{value}%' } },
    series: [{
      name: '本省就业占比', type: 'line', smooth: true, symbolSize: 8, lineStyle: { width: 3 },
      areaStyle: { opacity: 0.12 }, label: { show: true, fontSize: 11, formatter: '{c}%' },
      data: r.retention
    }]
  }
})

const insights = [
  { title: '广东省内是就业主阵地', text: '<strong>18.6%</strong> 的毕业生选择留在广东省，深圳、广州两地吸纳了其中的六成以上。' },
  { title: '头部城市吸引力强', text: '一线及新一线城市合计吸纳 <strong>60%</strong> 的就业毕业生，杭州、成都等新一线城市占比逐年上升。' },
  { title: '流向更加多元', text: '本省就业占比五年下降 <strong>1.6 个百分点</strong>，长三角与成渝地区对毕业生的吸引力持续增强。' }
]
</script>

<template>
  <PageBanner title="地域流向分析" subtitle="主要流向省市、城市层级结构与本省就业留存趋势（全校口径）" />

  <section class="container">
    <FilterBar />
    <StatCards />
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>省市流向与城市层级</h2>
      <p>毕业生就业的主要去向省市与所在城市层级分布</p>
    </div>
    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">主要流向省份 TOP10</h3>
        <p class="card-desc">按就业人数占比排序</p>
        <BaseChart :option="provinceOption" :height="400" :loading="loading" />
      </div>
      <div class="card">
        <h3 class="card-title">就业城市层级分布</h3>
        <p class="card-desc">一线、新一线、二线与三线及以下城市占比</p>
        <BaseChart :option="tierOption" :height="400" :loading="loading" />
      </div>
    </div>
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>本省就业留存趋势</h2>
      <p>在本省（学校所在省份）就业的毕业生占比变化</p>
    </div>
    <div class="card">
      <BaseChart :option="retentionOption" :loading="loading" />
    </div>
  </section>

  <section class="container section">
    <div class="section-head"><h2>核心洞察</h2></div>
    <InsightGrid :insights="insights" />
  </section>

  <div class="container"><DataNote /></div>
</template>
