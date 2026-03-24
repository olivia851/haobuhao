<template>
  <div class="page-container">
    <div class="card-container">
      <h2 style="margin-bottom: var(--spacing-md); color: var(--color-text-main); font-weight: var(--font-weight-bold);">维度权重配置</h2>
      
      <!-- 固定提示词 -->
      <el-alert 
        type="info" 
        :closable="false" 
        show-icon
        style="margin-bottom: var(--spacing-md);"
      >
        <strong>所有权重总和必须等于100%</strong>
      </el-alert>

      <!-- 实时权重总和显示 -->
      <el-alert 
        v-if="dimSumWarning" 
        type="warning" 
        :closable="false" 
        style="margin-bottom: var(--spacing-md);"
      >
        维度权重合计: {{ dimSum }}%（需等于 100%）
      </el-alert>
      <el-alert 
        v-else 
        type="success" 
        :closable="false" 
        style="margin-bottom: var(--spacing-md);"
      >
        ✓ 维度权重合计: {{ dimSum }}%（符合要求）
      </el-alert>

      <el-table :data="dimWeights" stripe border size="small"
        :header-cell-style="{ background: 'var(--table-header-bg)' }">
        <el-table-column label="维度" width="120">
          <template slot-scope="{ row }">
            <span class="tag-dimension">{{ dimensionNameMap[row.targetId] || row.targetId }}</span>
          </template>
        </el-table-column>
        <el-table-column label="权重(%)" width="200">
          <template slot-scope="{ row }">
            <el-input-number v-model="row.weight" :precision="0" :step="1" :min="0" :max="100" size="small" />
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: var(--spacing-md);">
        <el-button type="primary" :loading="saving" @click="handleSave">保存权重</el-button>
        <el-button style="margin-left: var(--spacing-sm);" @click="$router.push('/indicator-weight-config')">配置指标权重</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { getWeights, updateWeights } from '@/api/weight'
import { getDimensions } from '@/api/dimension'

export default {
  name: 'DimensionWeightConfig',
  data() {
    return {
      weights: [],
      dimensionList: [],
      saving: false,
      // 添加本地权重数据用于实时计算
      localWeights: []
    }
  },
  computed: {
    dimensionNameMap() {
      const map = {}
      for (const dim of this.dimensionList) {
        map[String(dim.id)] = dim.name
      }
      return map
    },
    dimWeights() {
      // 使用localWeights进行实时计算
      const weightsToUse = this.localWeights.length > 0 ? this.localWeights : this.weights
      return weightsToUse.filter(w => w.targetType === 'DIMENSION')
    },
    dimSum() {
      return this.dimWeights.reduce((sum, w) => sum + (w.weight || 0), 0)
    },
    dimSumWarning() {
      return this.dimSum !== 100
    }
  },
  watch: {
    // 监听权重变化，同步到本地数据
    weights: {
      handler(newWeights) {
        this.localWeights = [...newWeights]
      },
      immediate: true
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const [weightRes, dimRes] = await Promise.all([
        getWeights(), getDimensions()
      ])
      this.weights = weightRes.data
      this.dimensionList = dimRes.data
    },
    async handleSave() {
      this.saving = true
      try {
        const items = this.dimWeights.map(w => ({
          targetType: w.targetType,
          targetId: w.targetId,
          weight: w.weight
        }))
        await updateWeights({ items })
        // 保存成功后更新原始权重数据
        this.weights = this.localWeights
        this.$message.success('权重保存成功，得分已重新计算')
      } finally {
        this.saving = false
      }
    }
  }
}
</script>