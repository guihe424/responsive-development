# 就业洞察 · 高校就业信息与去向分析平台

基于 **Vue3 + ECharts + Spring Boot** 的数据可视化分析平台，面向毕业生就业去向场景，覆盖 **就业去向、行业分布、薪资水平、地域流向、企业类型** 五大分析维度，并附带可筛选检索的招聘信息模块。

> 《响应式开发》课程开放性作业——“洞察·可视”数据可视化系统前端开发实战（命题五：高校学生就业信息与去向分析平台）。
> ⚠️ 全站数据均为教学演示用途的**模拟数据**，不代表任何真实高校的统计结果。

## 一、项目概述

- **首页**：核心指标卡（毕业生总数 / 去向落实率 / 平均起薪 / 深造率，含同比）+ 近五年趋势双轴图 + 去向构成环形图 + 热门行业 TOP6 + 最新招聘
- **就业去向**：去向构成饼图、落实率趋势、各学院堆叠对比、国内升学 / 出国深造排行
- **行业分布**：十一大行业占比柱状图、行业起薪 TOP8、重点行业五年占比折线
- **薪资水平**：薪资区间分布、学院起薪对比（选中高亮）、五年趋势、学历薪资差异
- **地域流向**：省份流向 TOP10、城市层级饼图、本省留存趋势
- **企业类型**：单位性质饼图、企业规模、各学院 500 强占比、知名雇主
- **招聘信息**：关键词搜索 + 行业 / 城市 / 类型多条件筛选
- 全局支持 **毕业年份 + 学院** 双维度筛选，所有页面图表联动刷新（Pinia 共享状态）

## 二、技术栈

| 层次 | 技术 | 说明 |
|------|------|------|
| 前端框架 | Vue 3.5（组合式 API + `<script setup>`） | 组件化开发 |
| 构建工具 | Vite 5 | 开发热更新、生产构建 |
| 可视化 | ECharts 5 | 柱状图 / 饼图 / 折线图 / 双轴图 |
| UI 组件库 | Element Plus（中文语言包） | 选择器、输入框、加载、空状态 |
| 状态管理 | Pinia | 全局年份 / 学院筛选状态 |
| 路由 | Vue Router 4 | 7 个页面 SPA 路由、懒加载 |
| 网络请求 | Axios | 统一实例、拦截器、错误处理 |
| 后端 | Spring Boot 3.3（Java 17） | 提供 REST 模拟数据 API |
| 响应式 | 原生 CSS Grid / Flexbox / clamp() / 媒体查询 | 4 档断点（1024 / 860 / 600 / 440px） |

## 三、项目结构

```
employment-insight/
├── backend/                    # Spring Boot 后端
│   └── src/main/java/com/insight/employment/
│       ├── EmploymentApplication.java   # 启动类
│       ├── config/WebConfig.java        # CORS 跨域配置
│       ├── controller/                  # REST 控制器
│       ├── service/                     # 数据计算服务
│       └── dto/                         # record 数据传输对象
├── frontend/                   # Vue3 前端
│   └── src/
│       ├── api/                 # axios 封装
│       ├── stores/              # Pinia 全局筛选状态
│       ├── router/              # 路由配置
│       ├── utils/               # ECharts 公共配置
│       ├── components/
│       │   ├── layout/          # 头部 / 底部 / 横幅
│       │   ├── common/          # 图表封装 / 指标卡 / 筛选栏等
│       │   └── jobs/            # 招聘卡片
│       ├── views/               # 7 个页面视图
│       └── assets/styles/       # 全站响应式样式
└── docs/                       # 设计文档与原型图
```

## 四、运行指南

### 环境要求

- Node.js ≥ 18，npm ≥ 9
- JDK 17，Maven 3.8+

### 1. 启动后端（端口 8080）

```bash
cd backend
mvn spring-boot:run
# 或打包后运行
mvn package -DskipTests
java -jar target/employment-analytics-1.0.0.jar
```

### 2. 启动前端（端口 5173）

```bash
cd frontend
npm install
npm run dev
```

打开 <http://localhost:5173>。开发模式下 Vite 已将 `/api` 代理到后端 8080 端口，无需额外配置。

### 3. 生产构建

```bash
cd frontend
npm run build     # 产物输出至 dist/
npm run preview   # 本地预览构建产物
```

## 五、部署说明

- **前端**：`npm run build` 后将 `dist/` 目录部署至任意静态服务器（Nginx / Vercel / Gitee Pages）。Nginx 需配置 SPA 回退：`try_files $uri $uri/ /index.html;`
- **后端**：`mvn package` 生成可执行 jar，服务器上 `java -jar` 运行即可（内嵌 Tomcat，端口 8080）。
- **联调**：生产环境建议由 Nginx 统一入口，将 `/api` 反向代理到后端，前端走同源请求避免跨域；开发环境已通过 Vite proxy 解决。

## 六、API 一览

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/meta | 年份 / 学院元数据 |
| GET | /api/summary | 指标卡（含同比） |
| GET | /api/trend | 近五年落实率与起薪趋势 |
| GET | /api/destination | 毕业去向构成 |
| GET | /api/destination/colleges | 各学院去向堆叠数据 |
| GET | /api/industries | 行业分布 |
| GET | /api/industries/trend | 行业占比年度趋势 |
| GET | /api/salary/distribution | 薪资区间分布 |
| GET | /api/salary/college | 各学院平均起薪 |
| GET | /api/salary/degree | 各学历平均起薪 |
| GET | /api/region | 地域流向 |
| GET | /api/enterprise | 企业类型 |
| GET | /api/study | 深造去向 |
| GET | /api/jobs | 招聘岗位条件检索 |
| GET | /api/jobs/filters | 招聘筛选项 |

## 七、设计文档

- [DESIGN.md](docs/DESIGN.md)：系统架构图、组件结构图、数据流设计说明
- [REFLECTION.md](docs/REFLECTION.md)：个人总结与 AI 工具使用记录
- [prototype.html](docs/prototype.html)：低保真原型图
