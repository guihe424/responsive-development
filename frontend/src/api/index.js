import axios from 'axios'

// 统一 axios 实例：开发环境由 Vite 代理 /api 到 Spring Boot
const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 响应拦截：直接返回 data，统一错误提示
http.interceptors.response.use(
  res => res.data,
  err => {
    console.error('[API 请求失败]', err.config?.url, err.message)
    return Promise.reject(err)
  }
)

/** 元数据（年份 / 学院列表） */
export const getMeta = () => http.get('/meta')

/** 首页指标卡（含同比） */
export const getSummary = (college, year) =>
  http.get('/summary', { params: { college, year } })

/** 近五年趋势：落实率 + 起薪 */
export const getTrend = college => http.get('/trend', { params: { college } })

/** 毕业去向构成 */
export const getDestination = (college, year) =>
  http.get('/destination', { params: { college, year } })

/** 各学院去向构成 */
export const getDestinationByCollege = year =>
  http.get('/destination/colleges', { params: { year } })

/** 行业分布 */
export const getIndustries = (college, year) =>
  http.get('/industries', { params: { college, year } })

/** 重点行业占比年度趋势 */
export const getIndustryTrend = () => http.get('/industries/trend')

/** 薪资区间分布 */
export const getSalaryDistribution = college =>
  http.get('/salary/distribution', { params: { college } })

/** 各学院平均起薪 */
export const getSalaryByCollege = year => http.get('/salary/college', { params: { year } })

/** 各学历平均起薪 */
export const getSalaryByDegree = year => http.get('/salary/degree', { params: { year } })

/** 地域流向 */
export const getRegion = () => http.get('/region')

/** 企业类型 */
export const getEnterprise = () => http.get('/enterprise')

/** 深造去向 */
export const getStudy = () => http.get('/study')

/** 招聘筛选项 */
export const getJobFilters = () => http.get('/jobs/filters')

/** 招聘岗位检索 */
export const getJobs = params => http.get('/jobs', { params })
