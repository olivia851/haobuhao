<template>
  <div class="page-container">
    <div class="card-container">
      <h2 style="margin-bottom: var(--spacing-md); color: var(--color-text-main); font-weight: var(--font-weight-bold);">系统对比</h2>

      <el-row :gutter="16" style="margin-bottom: var(--spacing-md);">
        <el-col :span="6">
          <el-select v-model="periodId" placeholder="选择期次" style="width: 100%;">
            <el-option v-for="p in periods" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-col>
        <el-col :span="12">
          <el-select v-model="selectedSystemIds" multiple placeholder="选择系统（至少2个）" style="width: 100%;">
            <el-option v-for="s in systems" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" :loading="loading" :disabled="!periodId || selectedSystemIds.length < 2" @click="loadComparison">
            开始对比
          </el-button>
        </el-col>
      </el-row>

      <div v-if="!comparisonData">
        <el-empty description="请选择期次和至少2个系统进行对比" />
      </div>
      <div v-else>
        <!-- 雷达图 -->
        <div style="margin-bottom: var(--spacing-lg);">
          <radar-chart v-if="radarDimensions.length" :dimensions="radarDimensions" :all-series="radarSeries" :multi="true" />
        </div>

        <!-- 总分对比 -->
        <div style="display: flex; gap: 16px; margin-bottom: var(--spacing-lg);">
          <div v-for="sys in comparisonData.systems" :key="sys.systemId"
            style="flex: 1; text-align: center; padding: var(--spacing-md); border: 1px solid var(--color-border-base); border-radius: 4px;">
            <div style="font-size: var(--font-size-sm); color: var(--color-text-tip); margin-bottom: var(--spacing-xs);">{{ sys.systemName }}</div>
            <div style="font-size: 36px; font-weight: var(--font-weight-bold); color: var(--color-primary);">{{ sys.totalScore }}</div>
          </div>
        </div>

        <!-- 对比明细表 -->
        <div v-for="dimGroup in comparisonData.dimensions" :key="dimGroup.dimensionId" style="margin-bottom: var(--spacing-lg);">
          <h3 style="margin-bottom: var(--spacing-sm);">{{ dimGroup.dimensionName }}</h3>
          <el-table :data="dimGroup.indicators" stripe border size="small"
            :header-cell-style="{ background: 'var(--table-header-bg)' }">
            <el-table-column prop="indicatorName" label="指标名称" min-width="180" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column label="指标性质" width="90">
              <template slot-scope="{ row }">
                {{ row.polarity === 'POSITIVE' ? '正向↑' : '负向↓' }}
              </template>
            </el-table-column>
            <el-table-column label="权重" width="60" align="right">
              <template slot-scope="{ row }">{{ row.weight }}%</template>
            </el-table-column>
            <template v-for="sys in comparisonData.systems">
              <el-table-column :key="'val_' + sys.systemId" :label="sys.systemName + ' 原始值'" width="120" align="right">
                <template slot-scope="{ row }">{{ row.actualValues[sys.systemId] != null ? row.actualValues[sys.systemId] : '-' }}</template>
              </el-table-column>
              <el-table-column :key="'score_' + sys.systemId" :label="sys.systemName + ' 得分'" width="110" align="right">
                <template slot-scope="{ row }">{{ row.scores[sys.systemId] != null ? row.scores[sys.systemId] : '-' }}</template>
              </el-table-column>
            </template>
          </el-table>
          <!-- 维度小计 -->
          <div style="display: flex; gap: 16px; margin-top: var(--spacing-xs); padding: var(--spacing-xs) var(--spacing-sm); background: var(--color-bg-page); border-radius: 4px;">
            <span style="font-weight: var(--font-weight-medium);">{{ dimGroup.dimensionName }} 维度得分：</span>
            <span v-for="sys in comparisonData.systems" :key="sys.systemId" style="margin-right: var(--spacing-md);">
              {{ sys.systemName }}: <strong>{{ dimGroup.dimensionScores[sys.systemId] }}</strong>
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getSystems } from '@/api/system'
import { getPeriods } from '@/api/period'
import { getComparison } from '@/api/score'
import RadarChart from '@/components/RadarChart.vue'

export default {
  name: 'SystemComparison',
  components: { RadarChart },
  data() {
    return {
      systems: [],
      periods: [],
      periodId: null,
      selectedSystemIds: [],
      comparisonData: null,
      loading: false
    }
  },
  computed: {
    radarDimensions() {
      if (!this.comparisonData) return []
      return this.comparisonData.dimensions.map(d => ({ name: d.dimensionName }))
    },
    radarSeries() {
      if (!this.comparisonData) return []
      return this.comparisonData.systems.map(sys => ({
        name: sys.systemName,
        values: this.comparisonData.dimensions.map(d => d.dimensionScores[sys.systemId] || 0)
      }))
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
    async loadComparison() {
      if (!this.periodId || this.selectedSystemIds.length < 2) return
      this.loading = true
      try {
        const res = await getComparison({
          periodId: this.periodId,
          systemIds: this.selectedSystemIds.join(',')
        })
        this.comparisonData = res.data
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
