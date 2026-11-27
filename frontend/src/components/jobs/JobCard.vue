<script setup>
defineProps({
  job: { type: Object, required: true }
})
</script>

<template>
  <article class="job-card">
    <div class="job-top">
      <h3>{{ job.title }}</h3>
      <span class="job-salary">{{ job.salaryMin }}-{{ job.salaryMax }} 元/月</span>
    </div>
    <p class="job-company">{{ job.company }}</p>
    <div class="job-tags">
      <span>{{ job.city }}</span>
      <span>{{ job.industry }}</span>
      <span>{{ job.degree }}</span>
      <span class="hot">{{ job.type }}</span>
    </div>
    <div class="job-foot">
      <span>发布于 {{ job.date }}</span>
      <span class="job-apply">查看详情 →</span>
    </div>
  </article>
</template>
