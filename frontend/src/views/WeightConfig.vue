<template>
  <div class="page-container">
    <div class="card-container">
      <h2 class="page-title">指标权重配置 <span class="tip-text"><i class="el-icon-warning-outline"></i> 所有权重总和必须等于100%</span></h2>

      <div v-if="!selectedDimensionId">
        <el-row :gutter="16" style="margin-bottom: 24px;">
          <el-col :span="8">
            <el-select v-model="selectedDimensionId" placeholder="选择维度" @change="onDimensionChange" style="width: 100%;">
              <el-option v-for="dim in dimensionList" :key="dim.id" :label="dim.name" :value="dim.id" />
            </el-select>
          </el-col>
        </el-row>
        <el-empty description="请选择一个维度进行配置" />
      </div>
      <div v-else>
        <!-- 实时权重总和显示 -->
        <div :class="['weight-alert', indSumWarning ? 'warning' : 'success']">
          <i :class="indSumWarning ? 'el-icon-warning' : 'el-icon-success'"></i>
          <span>{{ indSumWarning ? selectedDimensionName + ' 指标权重合计: ' + indSum + '%（需等于 100%）' : '✓ ' + selectedDimensionName + ' 指标权重合计: ' + indSum + '%（符合要求）' }}</span>
        </div>

        <el-row :gutter="16" style="margin-bottom: 24px;">
          <el-col :span="8">
            <el-select v-model="selectedDimensionId" placeholder="选择维度" @change="onDimensionChange" style="width: 100%;">
              <el-option v-for="dim in dimensionList" :key="dim.id" :label="dim.name" :value="dim.id" />
            </el-select>
          </el-col>
        </el-row>

        <el-table :data="currentIndWeights" stripe>
          <el-table-column label="指标名称" min-width="150">
            <template slot-scope="{ row }">
              <span class="entity-indicator">{{ row.indicatorName }}</span>
            </template>
          </el-table-column>
          <el-table-column label="维度" width="100">
            <template slot-scope="{ row }">
              <span class="tag-dimension">{{ row.dimensionName }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="unit" label="单位" width="100" />
          <el-table-column label="指标性质" width="110">
            <template slot-scope="{ row }">
              {{ row.polarityLabel }}
            </template>
          </el-table-column>
          <el-table-column label="权重(%)" width="250">
            <template slot-scope="{ row }">
              <el-input-number v-model="row.weight" :precision="0" :step="1" :min="0" :max="100" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="权重进度" min-width="200">
            <template slot-scope="{ row }">
              <el-progress :percentage="row.weight" :stroke-width="12" :show-text="true"></el-progress>
            </template>
          </el-table-column>
        </el-table>

        <div class="button-group">
          <el-button type="primary" :loading="saving" @click="handleSave">保存权重</el-button>
          <el-button @click="$router.push('/dimension-weight-config')">配置维度权重</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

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

.tip-text {
  color: #f56c6c;
  font-size: 13px;
  font-weight: 500;
  margin-left: 16px;
}

.tip-text i {
  margin-right: 4px;
}

.weight-alert {
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.weight-alert.warning {
  background: rgba(230, 162, 60, 0.1);
  border: 1px solid rgba(230, 162, 60, 0.3);
  color: #e6a23c;
}

.weight-alert.success {
  background: rgba(103, 194, 58, 0.1);
  border: 1px solid rgba(103, 194, 58, 0.3);
  color: #67c23a;
}

.button-group {
  margin-top: 24px;
  display: flex;
  gap: 12px;
}
</style>

<script>
import { getWeights, updateWeights } from '@/api/weight'
import { getIndicators } from '@/api/indicator'
import { getDimensions } from '@/api/dimension'

const POLARITY_MAP = {
  POSITIVE: '正向指标↑',
  NEGATIVE: '负向指标↓'
}

export default {
  name: 'IndicatorWeightConfig',
  data() {
    return {
      weights: [],
      indicators: [],
      dimensionList: [],
      selectedDimensionId: null,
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
    selectedDimensionName() {
      return this.dimensionNameMap[this.selectedDimensionId] || ''
    },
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
      // 使用localWeights进行实时计算
      const weightsToUse = this.localWeights.length > 0 ? this.localWeights : this.weights
      return weightsToUse
        .filter(w => w.targetType === 'INDICATOR')
        .map(w => {
          const ind = this.indicatorMap[w.targetId] || {}
          return {
            ...w,
            indicatorName: ind.name || w.targetId,
            dimensionId: ind.dimensionId || null,
            dimensionName: this.dimensionNameMap[String(ind.dimensionId)] || '',
            unit: ind.unit || '',
            polarity: ind.polarity || '',
            polarityLabel: POLARITY_MAP[ind.polarity] || ind.polarity || ''
          }
        })
    },
    currentIndWeights() {
      if (!this.selectedDimensionId) return []
      return this.enrichedIndWeights.filter(w => w.dimensionId === this.selectedDimensionId)
    },
    indSum() {
      return this.currentIndWeights.reduce((sum, w) => sum + (w.weight || 0), 0)
    },
    indSumWarning() {
      return this.indSum !== 100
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
      const [weightRes, indRes, dimRes] = await Promise.all([
        getWeights(), getIndicators(), getDimensions()
      ])
      this.weights = weightRes.data
      this.indicators = indRes.data
      this.dimensionList = dimRes.data
      
      // 默认选中第一个维度
      if (this.dimensionList.length > 0) {
        this.selectedDimensionId = this.dimensionList[0].id
      }
    },
    onDimensionChange() {
      // 维度切换时重置滚动位置等
    },
    async handleSave() {
      this.saving = true
      try {
        const items = this.currentIndWeights.map(w => ({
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