<template>
  <footer class="site-footer">
    <div class="container footer-grid">
      <div>
        <h3>就业洞察 · 高校就业分析平台</h3>
        <p>
          面向学生、学院与管理部门的毕业生去向数据分析平台，覆盖就业去向、行业分布、
          薪资水平、地域流向与企业类型五大分析维度。
        </p>
      </div>
      <div>
        <h4>数据分析</h4>
        <ul>
          <li><router-link to="/destination">就业去向</router-link></li>
          <li><router-link to="/industry">行业分布</router-link></li>
          <li><router-link to="/salary">薪资水平</router-link></li>
          <li><router-link to="/region">地域流向</router-link></li>
          <li><router-link to="/enterprise">企业类型</router-link></li>
        </ul>
      </div>
      <div>
        <h4>数据说明</h4>
        <p>
          本站所有统计数据均为教学演示用途的模拟数据。前端基于 Vue3 + ECharts + Element Plus，
          后端基于 Spring Boot 提供 REST API。
        </p>
      </div>
    </div>
    <div class="footer-bottom">© 2026 就业洞察 · 《响应式开发》课程开放作业</div>
  </footer>
</template>
