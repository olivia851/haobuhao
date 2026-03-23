<template>
  <div class="page-container">
    <div class="card-container">
      <h2 style="margin-bottom: var(--spacing-md); color: var(--color-text-main); font-weight: var(--font-weight-bold);">指标明细</h2>
      <el-row :gutter="16" style="margin-bottom: var(--spacing-md);">
        <el-col :span="6">
          <el-select v-model="systemId" placeholder="选择系统" style="width: 100%;" @change="loadDetail">
            <el-option v-for="s in systems" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="periodId" placeholder="选择期次" style="width: 100%;" @change="loadDetail">
            <el-option v-for="p in periods" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="dimension" placeholder="全部维度" clearable style="width: 100%;" @change="loadDetail">
            <el-option v-for="d in dimensionOptions" :key="d" :label="d" :value="d" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="success" icon="el-icon-download" :disabled="!details.length" @click="handleExport">
            导出 Excel
          </el-button>
        </el-col>
      </el-row>

      <el-table v-if="details.length" :data="details" stripe border size="small"
        :header-cell-style="{ background: 'var(--table-header-bg)' }">
        <el-table-column prop="indicatorName" label="指标名称" min-width="180" />
        <el-table-column prop="dimension" label="维度" width="80" />
        <el-table-column prop="subCategory" label="小类" width="120" />
        <el-table-column prop="actualValue" label="原始值" width="100" align="right" />
        <el-table-column prop="qualitativeValue" label="定性值" width="100" />
        <el-table-column prop="score" label="得分" width="80" align="right" />
        <el-table-column prop="departmentAvgScore" label="部门平均" width="100" align="right" />
        <el-table-column prop="weight" label="权重" width="80" align="right" />
      </el-table>
      <el-empty v-else description="请选择系统和期次查看明细" />
    </div>
  </div>
</template>

<script>
import { getSystems } from '@/api/system'
import { getPeriods } from '@/api/period'
import { getScoreDetail, exportScores } from '@/api/score'

export default {
  name: 'ScoreDetail',
  data() {
    return {
      systems: [],
      periods: [],
      systemId: null,
      periodId: null,
      dimension: null,
      details: [],
      dimensionOptions: ['安全', '稳定', '实用', '好用', '智能']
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
    async loadDetail() {
      if (!this.systemId || !this.periodId) return
      const params = { systemId: this.systemId, periodId: this.periodId }
      if (this.dimension) params.dimension = this.dimension
      const res = await getScoreDetail(params)
      this.details = res.data
    },
    handleExport() {
      const params = { systemId: this.systemId, periodId: this.periodId }
      if (this.dimension) params.dimension = this.dimension
      exportScores(params)
    }
  }
}
</script>
