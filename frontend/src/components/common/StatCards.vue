<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useFilterStore } from '../../stores/filter'
import { getSummary } from '../../api'

// 指标卡：毕业生总数 / 落实率 / 平均起薪 / 深造率（含同比）
const store = useFilterStore()
const { college, year } = storeToRefs(store)

const summary = ref(null)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    summary.value = await getSummary(college.value, year.value)
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch([college, year], load)

const cards = computed(() => {
  const s = summary.value
  if (!s) return []
  return [
    {
      label: '毕业生总数',
      value: s.graduates.toLocaleString('zh-CN'),
      unit: '人',
      delta: pct(s.graduates, s.prevGraduates)
    },
    {
      label: '去向落实率',
      value: s.rate,
      unit: '%',
      delta: pp(s.rate, s.prevRate)
    },
    {
      label: '平均起薪',
      value: s.salary.toLocaleString('zh-CN'),
      unit: '元/月',
      delta: pct(s.salary, s.prevSalary)
    },
    {
      label: '深造率',
      value: s.further,
      unit: '%',
      delta: pp(s.further, s.prevFurther)
    }
  ]
})

function pct(cur, prev) {
  if (!prev) return '—'
  const d = ((cur - prev) / prev) * 100
  return `较 ${year.value - 1} 届 ${d >= 0 ? '+' : ''}${d.toFixed(1)}%`
}

function pp(cur, prev) {
  const d = +(cur - prev).toFixed(1)
  return `较 ${year.value - 1} 届 ${d >= 0 ? '+' : ''}${d} 个百分点`
}
</script>

<template>
  <div class="stats-grid" v-loading="loading">
    <article v-for="c in cards" :key="c.label" class="stat-card">
      <span class="stat-label">{{ c.label }}</span>
      <strong class="stat-value">{{ c.value }}<small>{{ c.unit }}</small></strong>
      <span class="stat-delta">{{ c.delta }}</span>
    </article>
  </div>
</template>
