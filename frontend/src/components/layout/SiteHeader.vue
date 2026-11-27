<script setup>
import { ref } from 'vue'

// 顶部导航：桌面横向排列，移动端折叠为汉堡菜单
const open = ref(false)

const navs = [
  { path: '/', label: '首页' },
  { path: '/destination', label: '就业去向' },
  { path: '/industry', label: '行业分布' },
  { path: '/salary', label: '薪资水平' },
  { path: '/region', label: '地域流向' },
  { path: '/enterprise', label: '企业类型' },
  { path: '/jobs', label: '招聘信息' }
]
</script>

<template>
  <header class="site-header">
    <div class="container header-inner">
      <router-link class="brand" to="/">
        <span class="brand-logo">就</span>
        <span class="brand-text">就业洞察<small>毕业生去向数据洞察</small></span>
      </router-link>
      <button
        class="nav-toggle"
        :class="{ open }"
        aria-label="打开菜单"
        :aria-expanded="open"
        @click="open = !open"
      >
        <span></span><span></span><span></span>
      </button>
      <nav class="site-nav" :class="{ open }" aria-label="主导航">
        <router-link v-for="n in navs" :key="n.path" :to="n.path" @click="open = false">
          {{ n.label }}
        </router-link>
      </nav>
    </div>
  </header>
</template>
