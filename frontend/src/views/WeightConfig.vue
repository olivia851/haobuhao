<template>
  <div class="page-container">
    <div class="card-container">
      <h2 style="margin-bottom: var(--spacing-md); color: var(--color-text-main); font-weight: var(--font-weight-bold);">权重配置</h2>

      <el-alert v-if="dimSumWarning" type="warning" :closable="false" style="margin-bottom: var(--spacing-md);">
        维度权重合计: {{ dimSum }}（需等于 1.0000）
      </el-alert>

      <h3 style="margin-bottom: var(--spacing-sm);">维度权重</h3>
      <el-table :data="dimWeights" stripe border size="small"
        :header-cell-style="{ background: 'var(--table-header-bg)' }" style="margin-bottom: var(--spacing-lg);">
        <el-table-column prop="targetId" label="维度" width="120" />
        <el-table-column label="权重" width="200">
          <template slot-scope="{ row }">
            <el-input-number v-model="row.weight" :precision="4" :step="0.01" :min="0" :max="1" size="small" />
          </template>
        </el-table-column>
      </el-table>

      <h3 style="margin-bottom: var(--spacing-sm);">指标权重</h3>
      <el-table :data="indWeights" stripe border size="small"
        :header-cell-style="{ background: 'var(--table-header-bg)' }" style="margin-bottom: var(--spacing-md);">
        <el-table-column prop="targetId" label="指标ID" width="100" />
        <el-table-column label="权重" width="200">
          <template slot-scope="{ row }">
            <el-input-number v-model="row.weight" :precision="4" :step="0.01" :min="0" :max="1" size="small" />
          </template>
        </el-table-column>
      </el-table>

      <el-button type="primary" :loading="saving" @click="handleSave">保存权重</el-button>
    </div>
  </div>
</template>

<script>
import { getWeights, updateWeights } from '@/api/weight'

export default {
  name: 'WeightConfig',
  data() {
    return {
      weights: [],
      saving: false
    }
  },
  computed: {
    dimWeights() {
      return this.weights.filter(w => w.targetType === 'DIMENSION')
    },
    indWeights() {
      return this.weights.filter(w => w.targetType === 'INDICATOR')
    },
    dimSum() {
      return this.dimWeights.reduce((sum, w) => sum + (w.weight || 0), 0).toFixed(4)
    },
    dimSumWarning() {
      return Math.abs(parseFloat(this.dimSum) - 1.0) > 0.0001
    }
  },
  created() {
    this.loadWeights()
  },
  methods: {
    async loadWeights() {
      const res = await getWeights()
      this.weights = res.data
    },
    async handleSave() {
      this.saving = true
      try {
        const items = this.weights.map(w => ({
          targetType: w.targetType,
          targetId: w.targetId,
          weight: w.weight
        }))
        await updateWeights({ items })
        this.$message.success('权重保存成功，得分已重新计算')
      } finally {
        this.saving = false
      }
    }
  }
}
</script>
