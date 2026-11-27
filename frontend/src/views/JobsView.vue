<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getJobFilters, getJobs } from '../api'
import PageBanner from '../components/layout/PageBanner.vue'
import JobCard from '../components/jobs/JobCard.vue'
import DataNote from '../components/common/DataNote.vue'

// 招聘信息检索：关键词 + 行业 / 城市 / 类型，条件变化即时请求后端
const filters = reactive({ keyword: '', industry: '', city: '', type: '' })
const options = ref({ industries: [], cities: [], types: [] })
const jobs = ref([])
const loading = ref(false)

async function loadJobs() {
  loading.value = true
  try {
    jobs.value = await getJobs({
      keyword: filters.keyword || undefined,
      industry: filters.industry || undefined,
      city: filters.city || undefined,
      type: filters.type || undefined
    })
  } finally {
    loading.value = false
  }
}

function reset() {
  filters.keyword = ''
  filters.industry = ''
  filters.city = ''
  filters.type = ''
  loadJobs()
}

onMounted(async () => {
  options.value = await getJobFilters()
  loadJobs()
})
</script>

<template>
  <PageBanner title="招聘信息" subtitle="来自合作企业的校园招聘岗位，支持按关键词、行业、城市与岗位类型筛选" />

  <section class="container section" style="margin-top: 26px">
    <div class="jobs-toolbar">
      <el-input
        v-model="filters.keyword"
        placeholder="搜索职位名称或公司，如：前端、腾讯…"
        clearable
        @input="loadJobs"
      />
      <el-select v-model="filters.industry" placeholder="全部行业" clearable style="width: 160px" @change="loadJobs">
        <el-option v-for="i in options.industries" :key="i" :value="i" :label="i" />
      </el-select>
      <el-select v-model="filters.city" placeholder="全部城市" clearable style="width: 140px" @change="loadJobs">
        <el-option v-for="c in options.cities" :key="c" :value="c" :label="c" />
      </el-select>
      <el-select v-model="filters.type" placeholder="全部类型" clearable style="width: 130px" @change="loadJobs">
        <el-option v-for="t in options.types" :key="t" :value="t" :label="t" />
      </el-select>
      <el-button @click="reset">重置</el-button>
    </div>
    <p class="jobs-count">共 {{ jobs.length }} 条招聘信息</p>
    <div class="jobs-grid" v-loading="loading">
      <el-empty v-if="!jobs.length && !loading" description="没有符合条件的招聘信息，试试调整筛选条件" class="jobs-empty" />
      <JobCard v-for="j in jobs" :key="j.id" :job="j" />
    </div>
  </section>

  <div class="container"><DataNote /></div>
</template>
