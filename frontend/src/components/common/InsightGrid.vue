<script setup>
defineProps({
  insights: { type: Array, required: true } // [{ title, text }]
})
</script>

<template>
  <div class="insight-grid">
    <article v-for="it in insights" :key="it.title" class="insight-card">
      <h3>{{ it.title }}</h3>
      <p v-html="it.text"></p>
    </article>
  </div>
</template>
