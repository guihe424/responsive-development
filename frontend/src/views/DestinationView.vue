<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useFilterStore } from '../stores/filter'
import { getDestination, getDestinationByCollege, getStudy, getTrend } from '../api'
import PageBanner from '../components/layout/PageBanner.vue'
import FilterBar from '../components/common/FilterBar.vue'
import StatCards from '../components/common/StatCards.vue'
import BaseChart from '../components/common/BaseChart.vue'
import RankList from '../components/common/RankList.vue'
import InsightGrid from '../components/common/InsightGrid.vue'
import DataNote from '../components/common/DataNote.vue'
import { axisTooltip, baseGrid, CHART_COLORS } from '../utils/echarts'

const store = useFilterStore()
const { college, year } = storeToRefs(store)

const dest = ref(null)
const trend = ref(null)
const byCollege = ref(null)
const study = ref(null)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const [d, t, b, s] = await Promise.all([
      getDestination(college.value, year.value),
      getTrend(college.value),
      getDestinationByCollege(year.value),
      getStudy()
    ])
    dest.value = d
    trend.value = t
    byCollege.value = b
    study.value = s
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  store.loadMeta().then(load)
})
watch([college, year], load)

const destOption = computed(() => {
  const d = dest.value
  if (!d) return {}
  return {
    color: CHART_COLORS,
    tooltip: { trigger: 'item', formatter: '{b}<br/>{c}%（{d}%）', confine: true },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
    series: [{
      type: 'pie', radius: ['40%', '66%'], center: ['50%', '44%'],
      label: { formatter: '{b}\n{c}%', fontSize: 11 },
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      data: d.labels.map((name, i) => ({ name, value: d.values[i] }))
    }]
  }
})

const rateOption = computed(() => {
  const t = trend.value
  if (!t) return {}
  return {
    tooltip: axisTooltip({ formatter: p => `${p.name}<br/>去向落实率：${p.value}%` }),
    grid: baseGrid({ top: 30 }),
    xAxis: { type: 'category', data: t.years.map(y => `${y} 届`), axisTick: false },
    yAxis: { type: 'value', min: 78, max: 96, axisLabel: { formatter: '{value}%' } },
    series: [{
      name: '落实率', type: 'line', smooth: true, symbolSize: 8, lineStyle: { width: 3 },
      areaStyle: { opacity: 0.12 },
      label: { show: true, fontSize: 11, formatter: '{c}%' },
      data: t.rates
    }]
  }
})

// 各学院去向构成：堆叠柱状图（支持下钻视角）
const collegeOption = computed(() => {
  const b = byCollege.value
  if (!b) return {}
  return {
    color: CHART_COLORS,
    tooltip: axisTooltip({ formatter: p => `${p.name}<br/>${p.seriesName}：${p.value}%` }),
    legend: { top: 4, textStyle: { fontSize: 11 }, itemWidth: 12, itemHeight: 12 },
    grid: baseGrid({ top: 52 }),
    xAxis: { type: 'category', data: b.colleges, axisTick: false, axisLabel: { interval: 0, fontSize: 11 } },
    yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
    series: b.labels.map((label, i) => ({
      name: label, type: 'bar', stack: 'total', barWidth: '52%',
      data: b.series[i],
      itemStyle: { borderRadius: i === b.labels.length - 1 ? [4, 4, 0, 0] : 0 }
    }))
  }
})

const insights = [
  { title: '协议就业仍是主体', text: '协议与合同就业占比 <strong>52.5%</strong>，是毕业生最主要的去向，电气、机械等工科学院协议就业比例均超过 58%。' },
  { title: '升学比例持续走高', text: '全校深造率 <strong>28.4%</strong>，理学院深造率超过 <strong>50%</strong>，材料、计算机学院均超过 35%，学历竞争持续升温。' },
  { title: '待就业比例逐年下降', text: '暂未落实比例较 2021 届累计下降 <strong>2.6 个百分点</strong>，就业指导与岗位推荐工作成效显现。' }
]
</script>

<template>
  <PageBanner title="就业去向分析" subtitle="协议与合同就业、灵活就业、国内升学、出国（境）深造与暂未落实的构成与变化" />

  <section class="container">
    <FilterBar />
    <StatCards />
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>去向构成总览</h2>
      <p>左侧为当前筛选范围的去向占比，右侧为落实率年度变化</p>
    </div>
    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">毕业去向构成</h3>
        <p class="card-desc">按当前筛选的年份与学院统计</p>
        <BaseChart :option="destOption" :loading="loading" />
      </div>
      <div class="card">
        <h3 class="card-title">去向落实率趋势</h3>
        <p class="card-desc">近五年落实率变化</p>
        <BaseChart :option="rateOption" :loading="loading" />
      </div>
    </div>
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>各学院去向对比</h2>
      <p>八个学院五类去向的构成对比（当年口径）</p>
    </div>
    <div class="card">
      <BaseChart :option="collegeOption" :height="400" :loading="loading" />
    </div>
  </section>

  <section class="container section">
    <div class="section-head"><h2>核心洞察</h2></div>
    <InsightGrid :insights="insights" />
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>深造去向明细</h2>
      <p>国内升学与出国（境）深造的主要流向</p>
    </div>
    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">国内升学主要去向</h3>
        <p class="card-desc">占国内升学人数比例</p>
        <RankList :items="study?.domestic ?? []" />
      </div>
      <div class="card">
        <h3 class="card-title">出国（境）深造分布</h3>
        <p class="card-desc">按留学目的地统计</p>
        <RankList :items="study?.abroad ?? []" />
      </div>
    </div>
  </section>

  <div class="container"><DataNote /></div>
</template>
