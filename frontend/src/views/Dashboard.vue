<template>
  <div class="page-container">
    <div class="card-container">
      <h2 class="page-title">综合评价</h2>
      <el-row :gutter="16" style="margin-bottom: var(--spacing-md);">
        <el-col :span="8">
          <el-select v-model="systemId" placeholder="选择系统" style="width: 100%;" @change="loadAll">
            <el-option v-for="s in systems" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-select v-model="periodId" placeholder="选择期次" style="width: 100%;" @change="loadAll">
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
            <div class="score-card">
              <div class="score-label">综合总分</div>
              <div class="score-value">{{ radarData.totalScore }}</div>
            </div>
            <div v-for="dim in radarData.dimensions" :key="dim.name" class="dimension-score">
              <span class="dimension-name">{{ dim.name }}</span>
              <span class="score-text">{{ dim.score }}</span>
            </div>
          </el-col>
        </el-row>

        <!-- 原始值明细表 -->
        <div v-if="details.length" class="details-section">
          <h3>指标原始值</h3>
          <el-table :data="details" stripe>
            <el-table-column prop="indicatorName" label="指标名称" min-width="180" />
            <el-table-column label="维度" width="80">
              <template slot-scope="{ row }">
                <span class="entity-dimension">{{ row.dimension }}</span>
              </template>
            </el-table-column>
            <el-table-column label="类别" width="120">
              <template slot-scope="{ row }">
                <span class="entity-category">{{ row.category }}</span>
              </template>
            </el-table-column>
            <el-table-column label="小类" width="120">
              <template slot-scope="{ row }">
                <span class="entity-subcategory">{{ row.subCategory }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="actualValue" label="原始值" width="120" align="right" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="score" label="得分" width="80" align="right" />
            <el-table-column label="权重" width="80" align="right">
              <template slot-scope="{ row }">
                {{ row.weight != null ? row.weight + '%' : '-' }}
              </template>
            </el-table-column>
          </el-table>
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

.score-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.score-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 12px;
}

.score-value {
  font-size: 48px;
  font-weight: 700;
  color: white;
  line-height: 1;
}

.dimension-score {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  align-items: center;
}

.dimension-name {
  color: #606266;
  font-weight: 500;
}

.score-text {
  font-weight: 600;
  color: #667eea;
  font-size: 18px;
}

.details-section {
  margin-top: 24px;
}

.details-section h3 {
  color: #303133;
  font-weight: 600;
  margin-bottom: 16px;
  font-size: 16px;
}
</style>

<script>
import '@/styles/entity-styles.css'
import { getSystems } from '@/api/system'
import { getPeriods } from '@/api/period'
import { getRadarData, getScoreDetail } from '@/api/score'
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
      radarData: null,
      details: []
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
    async loadAll() {
      if (!this.systemId || !this.periodId) return
      const [radarRes, detailRes] = await Promise.all([
        getRadarData({ systemId: this.systemId, periodId: this.periodId }),
        getScoreDetail({ systemId: this.systemId, periodId: this.periodId })
      ])
      this.radarData = radarRes.data
      this.details = detailRes.data
    }
  }
}
</script>
