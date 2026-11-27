<script setup>
import { onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { useFilterStore } from '../../stores/filter'

// 年份 / 学院筛选器：数据来自后端 /api/meta，状态存入 Pinia 全局共享
const store = useFilterStore()
const { college, year, colleges, years } = storeToRefs(store)

onMounted(() => store.loadMeta())
</script>

<template>
  <div class="filter-bar">
    <div class="filter-item">
      <label>毕业年份</label>
      <el-select v-model="year" style="width: 150px">
        <el-option v-for="y in years" :key="y" :value="y" :label="`${y} 届`" />
      </el-select>
    </div>
    <div class="filter-item">
      <label>学院</label>
      <el-select v-model="college" style="width: 200px">
        <el-option value="全校" label="全校" />
        <el-option v-for="c in colleges" :key="c" :value="c" :label="c" />
      </el-select>
    </div>
    <p class="filter-note">数据为教学演示模拟数据</p>
  </div>
</template>
