<script setup>
import { computed, onMounted, ref } from 'vue'
import { getEnterprise } from '../api'
import PageBanner from '../components/layout/PageBanner.vue'
import FilterBar from '../components/common/FilterBar.vue'
import StatCards from '../components/common/StatCards.vue'
import BaseChart from '../components/common/BaseChart.vue'
import InsightGrid from '../components/common/InsightGrid.vue'
import DataNote from '../components/common/DataNote.vue'
import { CHART_COLORS, verticalGradient } from '../utils/echarts'

// 企业类型为全校口径数据
const ent = ref(null)
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    ent.value = await getEnterprise()
  } finally {
    loading.value = false
  }
})

const typeOption = computed(() => {
  const t = ent.value?.types ?? []
  if (!t.length) return {}
  return {
    color: CHART_COLORS,
    tooltip: { trigger: 'item', formatter: '{b}<br/>{c}%（{d}%）', confine: true },
    legend: { type: 'scroll', bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 11 } },
    series: [{
      type: 'pie', radius: ['38%', '64%'], center: ['50%', '43%'],
      label: { formatter: '{b} {c}%', fontSize: 10 },
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      data: t.map(x => ({ name: x.name, value: x.value }))
    }]
  }
})

const top500Option = computed(() => {
  const list = ent.value?.top500ByCollege ?? []
  if (!list.length) return {}
  return {
    tooltip: { trigger: 'axis', confine: true, formatter: p => `${p[0].name}<br/>500 强企业就业占比：${p[0].value}%` },
    grid: { top: 30, left: 6, right: 18, bottom: 4, containLabel: true },
    xAxis: {
      type: 'category',
      data: list.map(c => c.name),
      axisTick: false, axisLabel: { interval: 0, fontSize: 10, rotate: 28 }
    },
    yAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
    series: [{
      type: 'bar', barWidth: '50%', data: list.map(c => c.value),
      label: { show: true, position: 'top', formatter: '{c}%', fontSize: 10 },
      itemStyle: { borderRadius: [6, 6, 0, 0], color: verticalGradient('#f59e0b', '#ea580c') }
    }]
  }
})

const scaleOption = computed(() => {
  const list = ent.value?.companyScale ?? []
  if (!list.length) return {}
  return {
    tooltip: { trigger: 'axis', confine: true, formatter: p => `${p[0].name}<br/>占比：${p[0].value}%` },
    grid: { top: 30, left: 6, right: 18, bottom: 4, containLabel: true },
    xAxis: {
      type: 'category', data: list.map(s => s.name),
      axisTick: false, axisLabel: { fontSize: 11, interval: 0 }
    },
    yAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
    series: [{
      type: 'bar', barWidth: '40%', data: list.map(s => s.value),
      label: { show: true, position: 'top', formatter: '{c}%', fontSize: 11 },
      itemStyle: { borderRadius: [6, 6, 0, 0], color: verticalGradient('#0d9488', '#14b8a6') }
    }]
  }
})

const insights = [
  { title: '民营企业是最大雇主', text: '民营企业吸纳 <strong>42.4%</strong> 的就业毕业生，国有企业和三资企业分别占 <strong>21.6%</strong> 与 <strong>9.8%</strong>。' },
  { title: '体制内就业占三分之一', text: '国有企业、机关与事业单位合计吸纳 <strong>33.2%</strong>，师范、外语与文科类学院体制内就业比例更高。' },
  { title: '工科 500 强优势明显', text: '计算机学院 <strong>500 强就业占比 28.5%</strong> 位居全校第一，电气、机械学院紧随其后，均超过 22%。' }
]
</script>

<template>
  <PageBanner title="企业类型分析" subtitle="就业单位性质构成、世界 500 强就业占比、企业规模分布与知名雇主（全校口径）" />

  <section class="container">
    <FilterBar />
    <StatCards />
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>单位性质与企业规模</h2>
      <p>就业单位的性质构成与规模分布</p>
    </div>
    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">就业单位性质分布</h3>
        <p class="card-desc">民营企业、国有企业、三资企业、机关事业单位等</p>
        <BaseChart :option="typeOption" :height="400" :loading="loading" />
      </div>
      <div class="card">
        <h3 class="card-title">就业企业规模分布</h3>
        <p class="card-desc">按企业员工人数划分</p>
        <BaseChart :option="scaleOption" :height="400" :loading="loading" />
      </div>
    </div>
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>高质量就业对比</h2>
      <p>各学院进入世界 500 强企业的毕业生占比</p>
    </div>
    <div class="card">
      <BaseChart :option="top500Option" :height="380" :loading="loading" />
    </div>
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>知名雇主（近三年录用人数 TOP10）</h2>
      <p>录用我校毕业生人数最多的用人单位</p>
    </div>
    <div class="card">
      <div class="employer-chips">
        <span v-for="e in ent?.topEmployers ?? []" :key="e">{{ e }}</span>
      </div>
    </div>
  </section>

  <section class="container section">
    <div class="section-head"><h2>核心洞察</h2></div>
    <InsightGrid :insights="insights" />
  </section>

  <div class="container"><DataNote /></div>
</template>
