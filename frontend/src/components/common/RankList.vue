<script setup>
defineProps({
  items: { type: Array, required: true } // [{ name, share }]
})
</script>

<template>
  <ul class="rank-list">
    <li v-for="(it, i) in items" :key="it.name" class="rank-item">
      <span class="rank-no">{{ i + 1 }}</span>
      <span class="rank-name">{{ it.name }}</span>
      <span class="rank-val">{{ it.share }}%</span>
      <span class="rank-track"><span class="rank-bar" :style="{ width: it.share + '%' }"></span></span>
    </li>
  </ul>
</template>
