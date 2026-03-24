<template>
  <v-chart :option="chartOption" autoresize style="width: 100%; height: 400px;" />
</template>

<script>
export default {
  name: 'RadarChart',
  props: {
    dimensions: { type: Array, default: () => [] },
    systemName: { type: String, default: '' },
    allSeries: { type: Array, default: () => [] },
    multi: { type: Boolean, default: false }
  },
  computed: {
    chartOption() {
      const dims = this.dimensions
      if (!dims || dims.length === 0) return {}

      // 维度颜色映射（粉色渐变）
      const dimColor = '#f5576c'

      const indicators = dims.map(d => ({
        name: d.name,
        max: 100
      }))

      let seriesData = []
      let legendData = []

      if (this.multi && this.allSeries.length > 0) {
        // 多系统对比模式
        const colors = ['#667eea', '#764ba2', '#4facfe', '#00f2fe', '#f5576c']
        seriesData = this.allSeries.map((item, index) => ({
          value: item.values,
          name: item.name,
          areaStyle: { opacity: 0.3 },
          lineStyle: { width: 2, color: colors[index % colors.length] }
        }))
        legendData = this.allSeries.map(item => item.name)
      } else {
        // 单系统模式
        seriesData = [
          {
            value: dims.map(d => d.score),
            name: this.systemName,
            areaStyle: { opacity: 0.3 },
            lineStyle: { width: 2 }
          }
        ]
        legendData = [this.systemName]

        // 如果有部门平均数据则显示
        if (dims.some(d => d.departmentAvg != null)) {
          seriesData.push({
            value: dims.map(d => d.departmentAvg),
            name: '部门平均',
            areaStyle: { opacity: 0.1 },
            lineStyle: { type: 'dashed', width: 2 }
          })
          legendData.push('部门平均')
        }
      }

      return {
        tooltip: {},
        legend: {
          data: legendData,
          bottom: 0
        },
        radar: {
          indicator: indicators,
          shape: 'polygon',
          splitNumber: 5,
          name: {
            textStyle: {
              color: dimColor,
              fontSize: 13,
              fontWeight: 'bold'
            }
          }
        },
        series: [{
          type: 'radar',
          data: seriesData
        }]
      }
    }
  }
}
</script>
