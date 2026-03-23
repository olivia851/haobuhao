<template>
  <div class="page-container">
    <div class="card-container">
      <h2 style="margin-bottom: var(--spacing-md); color: var(--color-text-main); font-weight: var(--font-weight-bold);">数据录入</h2>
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
        <div v-for="dim in dimensions" :key="dim" style="margin-bottom: var(--spacing-lg);">
          <h3 style="margin-bottom: var(--spacing-sm); color: var(--color-text-main); font-weight: var(--font-weight-medium);">{{ dim }}</h3>
          <el-table :data="groupedIndicators[dim]" stripe border size="small"
            :header-cell-style="{ background: 'var(--table-header-bg)' }">
            <el-table-column prop="name" label="指标名称" min-width="200" />
            <el-table-column prop="unit" label="单位" width="100" />
            <el-table-column label="数据值" min-width="200">
              <template slot-scope="{ row }">
                <el-input-number v-if="row.polarity !== 'NEUTRAL'"
                  v-model="formData[row.id]"
                  :precision="4" :controls="false" size="small"
                  style="width: 160px;" placeholder="请输入" />
                <el-select v-else v-model="qualData[row.id]" size="small"
                  style="width: 160px;" placeholder="请选择">
                  <el-option v-for="opt in parseOptions(row.qualitativeOptions)" :key="opt" :label="opt" :value="opt" />
                </el-select>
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

export default {
  name: 'DataEntry',
  data() {
    return {
      systems: [],
      periods: [],
      indicators: [],
      systemId: null,
      periodId: null,
      formData: {},
      qualData: {},
      saving: false,
      importing: false
    }
  },
  computed: {
    dimensions() {
      const dims = ['安全', '稳定', '实用', '好用', '智能']
      return dims.filter(d => this.indicators.some(i => i.dimension === d))
    },
    groupedIndicators() {
      const groups = {}
      for (const ind of this.indicators) {
        if (!groups[ind.dimension]) groups[ind.dimension] = []
        groups[ind.dimension].push(ind)
      }
      return groups
    }
  },
  created() {
    this.loadSelectors()
  },
  methods: {
    async loadSelectors() {
      const [sysRes, periodRes, indRes] = await Promise.all([
        getSystems(), getPeriods(), getIndicators()
      ])
      this.systems = sysRes.data
      this.periods = periodRes.data
      this.indicators = indRes.data
    },
    async loadData() {
      if (!this.systemId || !this.periodId) return
      const res = await getIndicatorData({ systemId: this.systemId, periodId: this.periodId })
      this.formData = {}
      this.qualData = {}
      for (const item of res.data) {
        if (item.actualValue !== null) {
          this.formData = { ...this.formData, [item.indicatorId]: item.actualValue }
        }
        if (item.qualitativeValue) {
          this.qualData = { ...this.qualData, [item.indicatorId]: item.qualitativeValue }
        }
      }
    },
    parseOptions(json) {
      try { return JSON.parse(json) } catch { return [] }
    },
    async handleSave() {
      const items = this.indicators.map(ind => {
        const item = { indicatorId: ind.id }
        if (ind.polarity === 'NEUTRAL') {
          item.qualitativeValue = this.qualData[ind.id] || null
        } else {
          item.actualValue = this.formData[ind.id] !== undefined ? this.formData[ind.id] : null
        }
        return item
      }).filter(item => item.actualValue != null || item.qualitativeValue != null)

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
