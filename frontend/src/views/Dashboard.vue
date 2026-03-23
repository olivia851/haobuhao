<template>
  <div class="page-container">
    <div class="card-container">
      <h2 style="margin-bottom: var(--spacing-md); color: var(--color-text-main); font-weight: var(--font-weight-bold);">综合评价</h2>
      <el-row :gutter="16" style="margin-bottom: var(--spacing-md);">
        <el-col :span="8">
          <el-select v-model="systemId" placeholder="选择系统" style="width: 100%;" @change="loadRadar">
            <el-option v-for="s in systems" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-select v-model="periodId" placeholder="选择期次" style="width: 100%;" @change="loadRadar">
            <el-option v-for="p in periods" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-col>
      </el-row>

      <div v-if="!radarData">
        <el-empty description="请选择系统和期次查看评价结果" />
      </div>
      <div v-else>
        <el-row :gutter="24">
          <el-col :span="16">
            <radar-chart :dimensions="radarData.dimensions" :system-name="radarData.systemName" />
          </el-col>
          <el-col :span="8">
            <div class="card-container" style="text-align: center;">
              <div style="font-size: var(--font-size-sm); color: var(--color-text-tip); margin-bottom: var(--spacing-xs);">综合总分</div>
              <div style="font-size: 48px; font-weight: var(--font-weight-bold); color: var(--color-primary);">
                {{ radarData.totalScore }}
              </div>
            </div>
            <div v-for="dim in radarData.dimensions" :key="dim.name"
              style="display: flex; justify-content: space-between; padding: var(--spacing-sm) 0; border-bottom: 1px solid var(--color-border-base);">
              <span style="color: var(--color-text-base);">{{ dim.name }}</span>
              <span style="font-weight: var(--font-weight-medium);">{{ dim.score }} <span style="color: var(--color-text-tip); font-size: var(--font-size-sm);">/ 平均 {{ dim.departmentAvg }}</span></span>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script>
import { getSystems } from '@/api/system'
import { getPeriods } from '@/api/period'
import { getRadarData } from '@/api/score'
import RadarChart from '@/components/RadarChart.vue'

export default {
  name: 'Dashboard',
  components: { RadarChart },
  data() {
    return {
      systems: [],
      periods: [],
      systemId: null,
      periodId: null,
      radarData: null
    }
  },
  created() {
    this.loadSelectors()
  },
  methods: {
    async loadSelectors() {
      const [sysRes, periodRes] = await Promise.all([getSystems(), getPeriods()])
      this.systems = sysRes.data
      this.periods = periodRes.data
    },
    async loadRadar() {
      if (!this.systemId || !this.periodId) return
      const res = await getRadarData({ systemId: this.systemId, periodId: this.periodId })
      this.radarData = res.data
    }
  }
}
</script>
