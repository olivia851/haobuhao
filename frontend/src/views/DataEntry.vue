<template>
  <div class="page-container">
    <div class="card-container">
      <h2 class="page-title">数据录入</h2>
      <el-row :gutter="16" style="margin-bottom: var(--spacing-md);">
        <el-col :span="6">
          <el-select v-model="systemId" placeholder="选择系统" style="width: 100%;" @change="loadData">
            <el-option v-for="s in systems" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="periodId" placeholder="选择期次" style="width: 100%;" @change="loadData">
            <el-option v-for="p in periods" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-col>
        <el-col :span="12" style="text-align: right;">
          <el-button type="primary" :loading="saving" :disabled="!systemId || !periodId" @click="handleSave">
            保存
          </el-button>
          <el-button icon="el-icon-download" @click="handleDownloadTemplate">
            导入模板
          </el-button>
          <el-upload
            style="display: inline-block; margin-left: 10px;"
            action=""
            :http-request="handleImport"
            :show-file-list="false"
            :disabled="!systemId || !periodId"
            accept=".xlsx,.xls">
            <el-button type="warning" icon="el-icon-upload2" :loading="importing" :disabled="!systemId || !periodId">
              导入
            </el-button>
          </el-upload>
          <el-button type="success" icon="el-icon-download" :disabled="!systemId || !periodId" @click="handleExport" style="margin-left: 10px;">
            导出
          </el-button>
        </el-col>
      </el-row>

      <div v-if="!systemId || !periodId">
        <el-empty description="请选择系统和期次" />
      </div>
      <div v-else>
        <div v-for="dim in dimensionList" :key="dim.id" style="margin-bottom: var(--spacing-lg);">
          <h3 v-if="groupedIndicators[dim.id] && groupedIndicators[dim.id].length"
            class="section-title">{{ dim.name }}</h3>
          <el-table v-if="groupedIndicators[dim.id] && groupedIndicators[dim.id].length"
            :data="groupedIndicators[dim.id]" stripe border size="small"
            :header-cell-style="{ background: 'var(--table-header-bg)' }">
            <el-table-column prop="name" label="指标名称" min-width="180" />
            <el-table-column label="类别" width="100">
              <template slot-scope="{ row }">
                <span class="tag-category">{{ getCategoryName(row.subCategoryId) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="小类" width="100">
              <template slot-scope="{ row }">
                <span class="tag-subcategory">{{ getSubCategoryName(row.subCategoryId) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="formulaDesc" label="计算公式" min-width="200" />
            <el-table-column label="权重" width="80" align="center">
              <template slot-scope="{ row }">
                {{ getIndicatorWeight(row.id) }}%
              </template>
            </el-table-column>
            <el-table-column label="数据值" min-width="200">
              <template slot-scope="{ row }">
                <el-input-number
                  v-model="formData[row.id]"
                  :precision="0" :controls="false" size="small"
                  style="width: 160px;" placeholder="请输入" />
                <span style="margin-left: 8px; color: var(--color-text-tip);">{{ row.unit }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getSystems } from '@/api/system'
import { getPeriods } from '@/api/period'
import { getIndicators, getIndicatorData, saveIndicatorData, downloadTemplate, importIndicatorData, exportIndicatorData } from '@/api/indicator'
import { getDimensions } from '@/api/dimension'

export default {
  name: 'DataEntry',
  data() {
    return {
      systems: [],
      periods: [],
      indicators: [],
      dimensionList: [],
      categoryMap: {},  // 类别映射
      subCategoryMap: {},  // 小类映射
      indicatorWeights: {},  // 指标权重映射
      systemId: null,
      periodId: null,
      formData: {},
      saving: false,
      importing: false
    }
  },
  computed: {
    groupedIndicators() {
      const groups = {}
      for (const ind of this.indicators) {
        const dimId = ind.dimensionId || 'unclassified'
        if (!groups[dimId]) groups[dimId] = []
        groups[dimId].push(ind)
      }
      return groups
    }
  },
  created() {
    this.loadSelectors()
  },
  methods: {
    async loadSelectors() {
      const [sysRes, periodRes, indRes, dimRes] = await Promise.all([
        getSystems(), getPeriods(), getIndicators(), getDimensions()
      ])
      this.systems = sysRes.data
      this.periods = periodRes.data
      this.indicators = indRes.data
      this.dimensionList = dimRes.data
      
      // 构建映射和加载权重
      this.buildCategoryMaps()
      await this.loadWeights()
    },
    buildCategoryMaps() {
      // 简化处理：从 indicators 构建映射
      const categoryMap = {}
      const subCategoryMap = {}
      
      for (const ind of this.indicators) {
        if (ind.subCategoryId) {
          categoryMap[ind.subCategoryId] = ind.category || '未知类别'
          subCategoryMap[ind.subCategoryId] = ind.subCategory || '未知小类'
        }
      }
      
      this.categoryMap = categoryMap
      this.subCategoryMap = subCategoryMap
    },
    async loadWeights() {
      try {
        const { getWeights } = await import('@/api/weight')
        const weightRes = await getWeights()
        const weights = weightRes.data || []
        const weightMap = {}
        for (const w of weights) {
          if (w.targetType === 'INDICATOR') {
            weightMap[w.targetId] = w.weight
          }
        }
        this.indicatorWeights = weightMap
      } catch (e) {
        console.warn('加载权重失败:', e)
      }
    },
    getCategoryName(subCategoryId) {
      return this.categoryMap[subCategoryId] || '未知'
    },
    getSubCategoryName(subCategoryId) {
      return this.subCategoryMap[subCategoryId] || '未知'
    },
    getIndicatorWeight(indicatorId) {
      return this.indicatorWeights[indicatorId] || 0
    },
    async loadData() {
      if (!this.systemId || !this.periodId) return
      const res = await getIndicatorData({ systemId: this.systemId, periodId: this.periodId })
      this.formData = {}
      for (const item of res.data) {
        if (item.actualValue !== null) {
          this.formData = { ...this.formData, [item.indicatorId]: item.actualValue }
        }
      }
    },
    async handleSave() {
      const items = this.indicators.map(ind => ({
        indicatorId: ind.id,
        actualValue: this.formData[ind.id] !== undefined ? this.formData[ind.id] : null
      })).filter(item => item.actualValue != null)

      if (items.length === 0) {
        this.$message.warning('请至少填写一项指标数据')
        return
      }

      this.saving = true
      try {
        await saveIndicatorData({
          systemId: this.systemId,
          periodId: this.periodId,
          items
        })
        this.$message.success('保存成功')
      } finally {
        this.saving = false
      }
    },
    handleDownloadTemplate() {
      downloadTemplate()
    },
    async handleImport({ file }) {
      this.importing = true
      try {
        const res = await importIndicatorData(this.systemId, this.periodId, file)
        this.$message.success(res.data || '导入成功')
        await this.loadData()
      } catch (e) {
        // error handled by request interceptor
      } finally {
        this.importing = false
      }
    },
    handleExport() {
      exportIndicatorData({ systemId: this.systemId, periodId: this.periodId })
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

.section-title {
  color: #303133;
  font-weight: 600;
  font-size: 16px;
  margin-bottom: 12px;
}
</style>
