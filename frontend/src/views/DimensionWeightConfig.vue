<template>
  <div class="page-container">
    <div class="card-container">
      <h2 class="page-title">维度权重配置 <span class="tip-text"><i class="el-icon-warning-outline"></i> 所有权重总和必须等于100%</span></h2>

      <!-- 实时权重总和显示 -->
      <div :class="['weight-alert', dimSumWarning ? 'warning' : 'success']">
        <i :class="dimSumWarning ? 'el-icon-warning' : 'el-icon-success'"></i>
        <span>{{ dimSumWarning ? '维度权重合计: ' + dimSum + '%（需等于 100%）' : '✓ 维度权重合计: ' + dimSum + '%（符合要求）' }}</span>
      </div>

      <el-table :data="dimWeights" stripe>
        <el-table-column label="维度" width="150">
          <template slot-scope="{ row }">
            <span class="entity-dimension">{{ dimensionNameMap[row.targetId] || row.targetId }}</span>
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
        <el-button @click="$router.push('/indicator-weight-config')">配置指标权重</el-button>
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

.info-alert {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #667eea;
  font-weight: 500;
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