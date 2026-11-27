# DESIGN · 系统设计说明

## 一、系统架构图

前后端分离架构：Vue3 SPA 通过 Vite 代理（开发）/ Nginx 反向代理（生产）访问 Spring Boot REST API。

```mermaid
flowchart LR
    subgraph Client["浏览器（多端响应式）"]
        SPA["Vue3 单页应用<br/>Router + Pinia + ECharts"]
    end

    subgraph Dev["开发环境"]
        Vite["Vite Dev Server :5173<br/>/api 反向代理"]
    end

    subgraph Server["后端 Spring Boot :8080"]
        Controller["Controller 层<br/>AnalyticsController / JobController"]
        Service["Service 层<br/>AnalyticsService（统计口径计算）"]
        Data["内存模拟数据集<br/>8 学院 × 5 年 × 5 维度"]
    end

    SPA -- "axios (JSON)" --> Vite
    Vite -- "proxy /api" --> Controller
    Controller --> Service --> Data
```

## 二、组件结构图

```mermaid
flowchart TD
    App["App.vue"]
    App --> Header["SiteHeader（响应式导航）"]
    App --> RouterView["router-view（7 个视图）"]
    App --> Footer["SiteFooter"]

    RouterView --> Home["HomeView 首页"]
    RouterView --> Dest["DestinationView 就业去向"]
    RouterView --> Industry["IndustryView 行业分布"]
    RouterView --> Salary["SalaryView 薪资水平"]
    RouterView --> Region["RegionView 地域流向"]
    RouterView --> Ent["EnterpriseView 企业类型"]
    RouterView --> Jobs["JobsView 招聘信息"]

    Home & Dest & Industry & Salary & Region & Ent --> FilterBar["FilterBar 筛选栏"]
    Home & Dest & Industry & Salary & Region & Ent --> StatCards["StatCards 指标卡"]
    Home & Dest & Industry & Salary & Region & Ent --> BaseChart["BaseChart 图表封装"]
    Home & Jobs --> JobCard["JobCard 招聘卡片"]
    Dest --> RankList["RankList 排行列表"]
    Dest & Industry & Salary & Region & Ent --> InsightGrid["InsightGrid 洞察卡片"]
```

### 核心组件说明

| 组件 | 职责 | 复用性 |
|------|------|--------|
| `BaseChart` | ECharts 实例生命周期管理：初始化、option 深度监听更新、ResizeObserver 自适应、卸载 dispose | 12 处图表全部复用 |
| `StatCards` | 请求 /api/summary，渲染 4 个指标卡与同比 | 6 个分析页复用 |
| `FilterBar` | 年份 / 学院选择器，状态写入 Pinia | 6 个分析页复用 |
| `PageBanner` | 内页标题横幅 | 6 个内页复用 |
| `RankList` / `InsightGrid` / `JobCard` / `DataNote` | 展示型小组件 | 多页复用 |

## 三、状态管理设计（Pinia）

全局唯一 `filter` store，管理跨页面共享的筛选状态：

```js
// stores/filter.js
const college = ref('全校')      // 学院维度
const year = ref(2025)           // 年份维度
const colleges / years / metaLoaded   // /api/meta 加载的元数据
```

- `FilterBar` 修改 store → 各视图 `watch([college, year])` 触发重新请求 → `computed` 重新生成 ECharts option → `BaseChart` 自动 setOption。
- 好处：筛选状态在路由切换后保留；任何页面修改筛选，其余页面进入时自动按最新状态请求。

## 四、数据流设计

```mermaid
sequenceDiagram
    participant U as 用户
    participant V as 视图组件
    participant S as Pinia Store
    participant A as api/index.js (axios)
    participant B as Spring Boot

    U->>V: 进入页面 / 切换筛选
    V->>S: 读取 college / year（loadMeta 首次拉取元数据）
    V->>A: 并发请求 summary / trend / destination ...
    A->>B: GET /api/**（Vite proxy 转发）
    B-->>A: JSON（record DTO）
    A-->>V: 拦截器统一返回 data
    V->>V: computed 生成 ECharts option
    V->>U: BaseChart 渲染 / 更新（loading 遮罩）
```

关键设计点：

1. **并发请求**：每个视图使用 `Promise.all` 并行拉取所需数据，减少白屏时间。
2. **声明式图表**：图表配置全部由 `computed` 从原始数据派生，数据变化即自动重绘，避免命令式更新遗漏。
3. **防泄漏**：`BaseChart` 在 `onBeforeUnmount` 中 `dispose` 并移除 resize 监听；对 resize 做了防抖节流。
4. **错误处理**：axios 响应拦截器统一记录错误并透传，组件用 `v-loading` 呈现加载态。

## 五、响应式布局方案

| 断点 | 布局变化 |
|------|----------|
| > 1024px | 指标卡 4 列、图表双栏、导航横向完整展示 |
| ≤ 1024px | 指标卡 2 列，导航字号收紧 |
| ≤ 860px | 导航折叠为汉堡抽屉菜单；图表全部单栏堆叠 |
| ≤ 600px | 招聘卡片单列、筛选器全宽换行 |
| ≤ 440px | 图表高度进一步压缩，防止溢出 |

技术手段：CSS Grid + Flexbox + `clamp()` 流式字号 + 媒体查询；ECharts 通过 `window.resize` 监听自适应容器。

## 六、路由设计

| 路径 | 页面 | 懒加载 |
|------|------|--------|
| / | 首页 | ✔ |
| /destination | 就业去向 | ✔ |
| /industry | 行业分布 | ✔ |
| /salary | 薪资水平 | ✔ |
| /region | 地域流向 | ✔ |
| /enterprise | 企业类型 | ✔ |
| /jobs | 招聘信息 | ✔ |

所有视图按路由懒加载拆包（构建产物中每个视图独立 chunk），`afterEach` 同步 `document.title`。
