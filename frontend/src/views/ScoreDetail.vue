<template>
  <div class="page-container">
    <div class="card-container">
      <h2 class="page-title">指标明细</h2>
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
          <el-select v-model="dimensionId" placeholder="全部维度" clearable style="width: 100%;" @change="loadDetail">
            <el-option v-for="d in dimensionOptions" :key="d.id" :label="d.name" :value="d.id" />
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
        <el-table-column prop="category" label="类别" width="120" />
        <el-table-column prop="subCategory" label="小类" width="120" />
        <el-table-column prop="actualValue" label="原始值" width="100" align="right" />
        <el-table-column prop="score" label="得分" width="80" align="right" />
        <el-table-column label="权重" width="80" align="right">
          <template slot-scope="{ row }">
            {{ row.weight != null ? row.weight + '%' : '-' }}
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="请选择系统和期次查看明细" />
    </div>
  </div>
</template>

<script>
import { getSystems } from '@/api/system'
import { getPeriods } from '@/api/period'
import { getScoreDetail, exportScores } from '@/api/score'
import { getDimensions } from '@/api/dimension'

export default {
  name: 'ScoreDetail',
  data() {
    return {
      systems: [],
      periods: [],
      systemId: null,
      periodId: null,
      dimensionId: null,
      details: [],
      dimensionOptions: [],
      exporting: false
    }
  },
  created() {
    this.loadSelectors()
  },
  methods: {
    async loadSelectors() {
      const [sysRes, periodRes, dimRes] = await Promise.all([
        getSystems(), getPeriods(), getDimensions()
      ])
      this.systems = sysRes.data
      this.periods = periodRes.data
      this.dimensionOptions = dimRes.data
    },
    async loadDetail() {
      if (!this.systemId || !this.periodId) return
      const params = { systemId: this.systemId, periodId: this.periodId }
      if (this.dimensionId) params.dimensionId = this.dimensionId
      const res = await getScoreDetail(params)
      this.details = res.data
    },
    async handleExport() {
      if (this.exporting) return
      
      this.exporting = true
      try {
        const params = { systemId: this.systemId, periodId: this.periodId }
        if (this.dimensionId) params.dimensionId = this.dimensionId
        await exportScores(params)
        this.$message.success('导出成功')
      } catch (error) {
        this.$message.error('导出失败: ' + (error.message || '未知错误'))
      } finally {
        this.exporting = false
      }
    }
  }
}
</script>

<style scoped>
.page-container {
  padding: 24px;
}

.page-title {
  margin-bottom: 24px;
  color: #303133;
  font-weight: 600;
  font-size: 24px;
}
</style>
