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

      <div v-for="dim in dimensionOrder" :key="dim" style="margin-bottom: var(--spacing-lg);">
        <h3 style="margin-bottom: var(--spacing-sm);">指标权重 - {{ dim }}</h3>
        <el-alert v-if="indSumWarnings[dim]" type="warning" :closable="false" style="margin-bottom: var(--spacing-xs);">
          {{ dim }} 指标权重合计: {{ indSums[dim] }}（需等于 1.0000）
        </el-alert>
        <el-table :data="groupedIndWeights[dim] || []" stripe border size="small"
          :header-cell-style="{ background: 'var(--table-header-bg)' }">
          <el-table-column prop="indicatorName" label="指标名称" min-width="200" />
          <el-table-column prop="dimension" label="维度" width="80" />
          <el-table-column prop="unit" label="单位" width="100" />
          <el-table-column prop="polarityLabel" label="指标性质" width="110" />
          <el-table-column prop="qualitativeOptions" label="定性选项(参考)" min-width="150">
            <template slot-scope="{ row }">
              {{ row.qualitativeOptions || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="权重" width="180">
            <template slot-scope="{ row }">
              <el-input-number v-model="row.weight" :precision="4" :step="0.01" :min="0" :max="1" size="small" />
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-button type="primary" :loading="saving" @click="handleSave">保存权重</el-button>
    </div>
  </div>
</template>

<script>
import { getWeights, updateWeights } from '@/api/weight'
import { getIndicators } from '@/api/indicator'

const POLARITY_MAP = {
  POSITIVE: '正向指标↑',
  NEGATIVE: '负向指标↓',
  NEUTRAL: '/'
}

export default {
  name: 'WeightConfig',
  data() {
    return {
      weights: [],
      indicators: [],
      saving: false,
      dimensionOrder: ['安全', '稳定', '实用', '好用', '智能']
    }
  },
  computed: {
    dimWeights() {
      return this.weights.filter(w => w.targetType === 'DIMENSION')
    },
    indicatorMap() {
      const map = {}
      for (const ind of this.indicators) {
        map[String(ind.id)] = ind
      }
      return map
    },
    enrichedIndWeights() {
      return this.weights
        .filter(w => w.targetType === 'INDICATOR')
        .map(w => {
          const ind = this.indicatorMap[w.targetId] || {}
          return {
            ...w,
            indicatorName: ind.name || w.targetId,
            dimension: ind.dimension || '',
            unit: ind.unit || '',
            polarity: ind.polarity || '',
            polarityLabel: POLARITY_MAP[ind.polarity] || ind.polarity || '',
            qualitativeOptions: this.formatOptions(ind.qualitativeOptions)
          }
        })
    },
    groupedIndWeights() {
      const groups = {}
      for (const w of this.enrichedIndWeights) {
        const dim = w.dimension || '未分类'
        if (!groups[dim]) groups[dim] = []
        groups[dim].push(w)
      }
      return groups
    },
    indSums() {
      const sums = {}
      for (const dim of this.dimensionOrder) {
        const items = this.groupedIndWeights[dim] || []
        sums[dim] = items.reduce((sum, w) => sum + (w.weight || 0), 0).toFixed(4)
      }
      return sums
    },
    indSumWarnings() {
      const warnings = {}
      for (const dim of this.dimensionOrder) {
        warnings[dim] = Math.abs(parseFloat(this.indSums[dim]) - 1.0) > 0.0001
      }
      return warnings
    },
    dimSum() {
      return this.dimWeights.reduce((sum, w) => sum + (w.weight || 0), 0).toFixed(4)
    },
    dimSumWarning() {
      return Math.abs(parseFloat(this.dimSum) - 1.0) > 0.0001
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const [weightRes, indRes] = await Promise.all([getWeights(), getIndicators()])
      this.weights = weightRes.data
      this.indicators = indRes.data
    },
    formatOptions(json) {
      if (!json) return ''
      try {
        const arr = JSON.parse(json)
        return Array.isArray(arr) ? arr.join('、') : json
      } catch {
        return json
      }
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
