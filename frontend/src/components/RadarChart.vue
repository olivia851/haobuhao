<template>
  <v-chart :option="chartOption" autoresize style="width: 100%; height: 400px;" />
</template>

<script>
export default {
  name: 'RadarChart',
  props: {
    dimensions: { type: Array, default: () => [] },
    systemName: { type: String, default: '' }
  },
  computed: {
    chartOption() {
      const dims = this.dimensions
      if (!dims || dims.length === 0) return {}

      const indicators = dims.map(d => ({
        name: d.name,
        max: 100
      }))

      const seriesData = [
        {
          value: dims.map(d => d.score),
          name: this.systemName,
          areaStyle: { opacity: 0.3 },
          lineStyle: { width: 2 }
        }
      ]

      const legendData = [this.systemName]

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
              color: '#303133',
              fontSize: 13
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
