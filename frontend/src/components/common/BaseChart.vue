<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

/**
 * ECharts 通用封装组件
 * - 传入 option 自动渲染，option 变化自动更新
 * - 容器尺寸变化自动 resize，组件卸载自动 dispose（防止内存泄漏）
 */
const props = defineProps({
  option: { type: Object, required: true },
  height: { type: Number, default: 340 },
  loading: { type: Boolean, default: false }
})

const el = ref(null)
let chart = null

onMounted(() => {
  chart = echarts.init(el.value)
  chart.setOption(props.option)
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (chart) {
    chart.dispose()
    chart = null
  }
})

watch(
  () => props.option,
  opt => chart?.setOption(opt, true),
  { deep: true }
)

function handleResize() {
  chart?.resize()
}
</script>

<template>
  <div ref="el" class="base-chart" :style="{ height: height + 'px' }" v-loading="loading" />
</template>
