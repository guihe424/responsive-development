<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useFilterStore } from '../stores/filter'
import { getDestination, getIndustries, getJobs, getTrend } from '../api'
import FilterBar from '../components/common/FilterBar.vue'
import StatCards from '../components/common/StatCards.vue'
import BaseChart from '../components/common/BaseChart.vue'
import JobCard from '../components/jobs/JobCard.vue'
import DataNote from '../components/common/DataNote.vue'
import { axisTooltip, baseGrid, CHART_COLORS, horizontalGradient } from '../utils/echarts'

const store = useFilterStore()
const { college, year } = storeToRefs(store)

const trend = ref(null)
const dest = ref(null)
const industries = ref([])
const jobs = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const [t, d, inds, j] = await Promise.all([
      getTrend(college.value),
      getDestination(college.value, year.value),
      getIndustries(college.value, year.value),
      getJobs({})
    ])
    trend.value = t
    dest.value = d
    industries.value = inds
    jobs.value = j.slice(0, 4)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  store.loadMeta().then(load)
})
watch([college, year], load)

// 近五年趋势：落实率 + 起薪双轴折线
const trendOption = computed(() => {
  const t = trend.value
  if (!t) return {}
  return {
    color: CHART_COLORS,
    tooltip: axisTooltip(),
    legend: { top: 4 },
    grid: baseGrid({ top: 56 }),
    xAxis: { type: 'category', data: t.years.map(y => `${y} 届`), axisTick: false },
    yAxis: [
      { type: 'value', name: '落实率(%)', min: 80, max: 92, splitLine: { lineStyle: { type: 'dashed' } } },
      { type: 'value', name: '平均起薪(元)', splitLine: { show: false } }
    ],
    series: [
      { name: '去向落实率', type: 'line', smooth: true, symbolSize: 8, lineStyle: { width: 3 }, data: t.rates },
      { name: '平均起薪', type: 'line', smooth: true, yAxisIndex: 1, symbolSize: 8, lineStyle: { width: 3 }, data: t.salaries }
    ]
  }
})

// 去向构成环形图
const destOption = computed(() => {
  const d = dest.value
  if (!d) return {}
  return {
    color: CHART_COLORS,
    tooltip: { trigger: 'item', formatter: '{b}<br/>{c}%（{d}%）', confine: true },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
    series: [{
      type: 'pie', radius: ['42%', '68%'], center: ['50%', '44%'],
      label: { formatter: '{b}\n{c}%', fontSize: 11 },
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      data: d.labels.map((name, i) => ({ name, value: d.values[i] }))
    }]
  }
})

// 热门行业 TOP6 横向柱状图
const industryOption = computed(() => {
  const tops = industries.value.slice(0, 6).reverse()
  if (!tops.length) return {}
  return {
    tooltip: axisTooltip({ formatter: p => `${p.name}：${p.value}%` }),
    grid: baseGrid(),
    xAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
    yAxis: { type: 'category', data: tops.map(t => t.name), axisTick: false },
    series: [{
      type: 'bar', barWidth: '55%',
      data: tops.map(t => t.share),
      label: { show: true, position: 'right', formatter: '{c}%', fontSize: 11 },
      itemStyle: { borderRadius: [0, 6, 6, 0], color: horizontalGradient('#2563eb', '#0d9488') }
    }]
  }
})
</script>

<template>
  <section class="hero">
    <div class="container">
      <p class="hero-badge">{{ year }} 届毕业生数据已更新</p>
      <h1>用数据洞察毕业生就业去向</h1>
      <p class="hero-sub">
        汇聚全校毕业生去向落实、行业分布、薪资水平、地域流向与企业类型五大维度数据，
        为学生择业、学院育人与学校决策提供可视化参考。
      </p>
      <div class="hero-actions">
        <router-link class="btn btn-light" to="/destination">开始探索数据</router-link>
        <router-link class="btn btn-outline" to="/jobs">浏览招聘信息</router-link>
      </div>
      <div class="hero-chips">
        <span>去向落实率 87.8%</span>
        <span>平均起薪 ¥9,300/月</span>
        <span>覆盖 8 大学院</span>
        <span>合作企业 2,300+</span>
      </div>
    </div>
  </section>

  <section class="container">
    <FilterBar />
    <StatCards />
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>近五年总体趋势</h2>
      <p>去向落实率与平均起薪变化（随学院筛选联动）</p>
    </div>
    <div class="card">
      <BaseChart :option="trendOption" :height="400" :loading="loading" />
    </div>
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>去向构成与热门行业</h2>
      <p>毕业生去向分布及吸纳人数最多的六大行业</p>
    </div>
    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">毕业去向构成</h3>
        <p class="card-desc">协议就业、灵活就业、升学、出国与待就业占比</p>
        <BaseChart :option="destOption" :loading="loading" />
      </div>
      <div class="card">
        <h3 class="card-title">热门行业 TOP6</h3>
        <p class="card-desc">按就业人数占比排序</p>
        <BaseChart :option="industryOption" :loading="loading" />
      </div>
    </div>
  </section>

  <section class="container section">
    <div class="section-head">
      <h2>最新招聘信息</h2>
      <p>来自合作企业的校园招聘岗位</p>
    </div>
    <div class="jobs-grid">
      <JobCard v-for="j in jobs" :key="j.id" :job="j" />
    </div>
    <p style="margin-top: 16px">
      <router-link class="btn btn-ghost" to="/jobs">查看全部招聘信息 →</router-link>
    </p>
  </section>

  <div class="container">
    <DataNote />
  </div>
</template>
