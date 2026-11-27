/** ECharts 通用配置工具 */

export const CHART_COLORS = [
  '#2563eb', '#0d9488', '#f59e0b', '#ef4444', '#8b5cf6',
  '#0284c7', '#65a30d', '#db2777', '#64748b', '#ea580c', '#14b8a6'
]

/** 通用 grid（留出坐标轴标签空间） */
export function baseGrid(extra = {}) {
  return Object.assign({ top: 44, left: 6, right: 18, bottom: 4, containLabel: true }, extra)
}

/** 通用 tooltip */
export function axisTooltip(extra = {}) {
  return Object.assign({ trigger: 'axis', confine: true }, extra)
}

/** 柱状图渐变色（自上而下） */
export function verticalGradient(from, to) {
  return {
    type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
    colorStops: [{ offset: 0, color: from }, { offset: 1, color: to }]
  }
}

/** 横向柱状图渐变色（自左向右） */
export function horizontalGradient(from, to) {
  return {
    type: 'linear', x: 0, y: 0, x2: 1, y2: 0,
    colorStops: [{ offset: 0, color: from }, { offset: 1, color: to }]
  }
}
