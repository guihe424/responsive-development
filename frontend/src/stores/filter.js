import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getMeta } from '../api'

/**
 * 全局筛选状态：毕业年份 + 学院
 * 所有分析页面共享，切换后各页面图表联动刷新
 */
export const useFilterStore = defineStore('filter', () => {
  const college = ref('全校')
  const year = ref(2025)
  const colleges = ref([])
  const years = ref([])
  const metaLoaded = ref(false)

  /** 加载元数据（仅首次） */
  async function loadMeta() {
    if (metaLoaded.value) return
    const meta = await getMeta()
    years.value = meta.years
    colleges.value = meta.colleges
    year.value = meta.currentYear
    metaLoaded.value = true
  }

  return { college, year, colleges, years, metaLoaded, loadMeta }
})
