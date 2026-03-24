<template>
  <div class="page-container">
    <div class="card-container">
      <h2 style="margin-bottom: var(--spacing-md); color: var(--color-text-main); font-weight: var(--font-weight-bold);">权重变更历史</h2>
      <el-row :gutter="16" style="margin-bottom: var(--spacing-md);">
        <el-col :span="8">
          <el-select v-model="targetType" placeholder="目标类型" clearable style="width: 100%;" @change="loadHistory">
            <el-option label="DIMENSION" value="DIMENSION" />
            <el-option label="INDICATOR" value="INDICATOR" />
          </el-select>
        </el-col>
      </el-row>

      <el-table v-if="history.length" :data="history" stripe border size="small"
        :header-cell-style="{ background: 'var(--table-header-bg)' }">
        <el-table-column prop="changedAt" label="时间" width="180" />
        <el-table-column label="类型" width="120">
          <template slot-scope="{ row }">
            {{ row.targetType === 'DIMENSION' ? '维度' : '指标' }}
          </template>
        </el-table-column>
        <el-table-column prop="targetId" label="目标" width="120" />
        <el-table-column label="修改前" width="100" align="right">
          <template slot-scope="{ row }">
            {{ row.oldWeight != null ? row.oldWeight + '%' : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="修改后" width="100" align="right">
          <template slot-scope="{ row }">
            {{ row.newWeight != null ? row.newWeight + '%' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="changedBy" label="修改人" width="120" />
        <el-table-column prop="version" label="版本" width="80" align="right" />
      </el-table>
      <el-empty v-else description="暂无变更记录" />
    </div>
  </div>
</template>

<script>
import { getWeightHistory } from '@/api/weight'

export default {
  name: 'WeightHistory',
  data() {
    return {
      targetType: null,
      history: []
    }
  },
  created() {
    this.loadHistory()
  },
  methods: {
    async loadHistory() {
      const params = {}
      if (this.targetType) params.targetType = this.targetType
      const res = await getWeightHistory(params)
      this.history = res.data
    }
  }
}
</script>
