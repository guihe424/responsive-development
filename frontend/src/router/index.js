import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue'), meta: { title: '首页' } },
  { path: '/destination', name: 'destination', component: () => import('../views/DestinationView.vue'), meta: { title: '就业去向' } },
  { path: '/industry', name: 'industry', component: () => import('../views/IndustryView.vue'), meta: { title: '行业分布' } },
  { path: '/salary', name: 'salary', component: () => import('../views/SalaryView.vue'), meta: { title: '薪资水平' } },
  { path: '/region', name: 'region', component: () => import('../views/RegionView.vue'), meta: { title: '地域流向' } },
  { path: '/enterprise', name: 'enterprise', component: () => import('../views/EnterpriseView.vue'), meta: { title: '企业类型' } },
  { path: '/jobs', name: 'jobs', component: () => import('../views/JobsView.vue'), meta: { title: '招聘信息' } }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 路由切换时同步页面标题
router.afterEach(to => {
  const base = '就业洞察 - 高校就业信息与去向分析平台'
  document.title = to.meta.title ? `${to.meta.title} · ${base}` : base
})

export default router
