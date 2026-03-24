<template>
  <div class="page-container">
    <div class="card-container">
      <h2 class="page-title">指标管理</h2>

      <!-- 维度管理区域 -->
      <div class="section-box">
        <div class="section-header">
          <h3 class="section-title">维度</h3>
          <el-button type="primary" size="small" icon="el-icon-plus" @click="showDimDialog(null)">新增维度</el-button>
        </div>
        <div class="tags-container">
          <el-tag v-for="dim in dimensions" :key="dim.id" size="medium" closable
            @close="handleDeleteDim(dim)" @click="showDimDialog(dim)"
            class="dimension-tag">
            {{ dim.name }}
          </el-tag>
          <span v-if="!dimensions.length" class="empty-text">暂无维度</span>
        </div>
      </div>

      <!-- 指标列表 -->
      <div class="section-header" style="margin-top: 24px;">
        <h3 class="section-title">指标列表</h3>
        <div>
          <el-select v-model="filterDimensionId" placeholder="全部维度" clearable size="small" style="width: 140px; margin-right: 8px;" @change="loadIndicators">
            <el-option v-for="d in dimensions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
          <el-button type="primary" size="small" icon="el-icon-plus" @click="showIndDialog(null)">新增指标</el-button>
        </div>
      </div>

      <el-table :data="indicators" stripe>
        <el-table-column prop="name" label="指标名称" min-width="180" />
        <el-table-column label="维度" width="70">
          <template slot-scope="{ row }">
            <span class="entity-dimension">{{ row.dimension }}</span>
          </template>
        </el-table-column>
        <el-table-column label="类别" width="80">
          <template slot-scope="{ row }">
            <span class="entity-category">{{ row.category }}</span>
          </template>
        </el-table-column>
        <el-table-column label="小类" width="100">
          <template slot-scope="{ row }">
            <span class="entity-subcategory">{{ row.subCategory }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="formulaDesc" label="计算公式" min-width="200" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column label="指标性质" width="100">
          <template slot-scope="{ row }">
            {{ row.polarity === 'POSITIVE' ? '正向指标↑' : '负向指标↓' }}
          </template>
        </el-table-column>
        <el-table-column prop="extractionMethod" label="提取方式" width="80" />
        <el-table-column prop="sortOrder" label="排序" width="55" align="center" />
        <el-table-column label="操作" width="110" align="center">
          <template slot-scope="{ row }">
            <el-button type="text" size="small" @click="showIndDialog(row)">编辑</el-button>
            <el-button type="text" size="small" style="color: #f56c6c;" @click="handleDeleteInd(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 维度弹窗 -->
      <el-dialog
        :title="dimForm.id ? '编辑维度' : '新增维度'"
        :visible.sync="dimDialogVisible"
        width="400px"
        :modal-append-to-body="true"
        :append-to-body="true"
        :destroy-on-close="true">
        <el-form :model="dimForm" label-width="60px" size="small">
          <el-form-item label="名称">
            <el-input v-model="dimForm.name" placeholder="请输入维度名称" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="dimForm.sortOrder" :min="0" />
          </el-form-item>
        </el-form>
        <div slot="footer">
          <el-button size="small" @click="dimDialogVisible = false">取消</el-button>
          <el-button type="primary" size="small" :loading="saving" @click="handleSaveDim">确定</el-button>
        </div>
      </el-dialog>

      <!-- 指标弹窗 -->
      <el-dialog
        :title="indForm.id ? '编辑指标' : '新增指标'"
        :visible.sync="indDialogVisible"
        width="600px"
        :modal-append-to-body="true"
        :append-to-body="true"
        :destroy-on-close="true">
        <el-form :model="indForm" label-width="80px" size="small">
          <el-form-item label="指标名称">
            <el-input v-model="indForm.name" placeholder="请输入指标名称" />
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="维度">
                <el-select v-model="indForm.dimensionId" placeholder="选择维度" style="width: 100%;">
                  <el-option v-for="d in dimensions" :key="d.id" :label="d.name" :value="d.id" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="小类">
                <el-select v-model="indForm.subCategoryId" placeholder="选择小类" clearable style="width: 100%;">
                  <el-option-group v-for="cat in allCategories" :key="cat.id" :label="cat.name">
                    <el-option v-for="sub in cat.subCategories" :key="sub.id" :label="sub.name" :value="sub.id" />
                  </el-option-group>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="计算公式">
            <el-input v-model="indForm.formulaDesc" type="textarea" :rows="2" placeholder="请输入计算公式说明" />
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="单位">
                <el-select v-model="indForm.unit" placeholder="选择单位" style="width: 100%;">
                  <el-option v-for="u in unitOptions" :key="u" :label="u" :value="u" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="指标性质">
                <el-select v-model="indForm.polarity" placeholder="选择" style="width: 100%;">
                  <el-option label="正向指标" value="POSITIVE" />
                  <el-option label="负向指标" value="NEGATIVE" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="提取方式">
                <el-select v-model="indForm.extractionMethod" placeholder="选择" style="width: 100%;">
                  <el-option label="自动" value="自动" />
                  <el-option label="人工" value="人工" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="数据来源">
            <el-input v-model="indForm.dataSource" placeholder="请输入数据来源" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="indForm.sortOrder" :min="0" />
          </el-form-item>
        </el-form>
        <div slot="footer">
          <el-button size="small" @click="indDialogVisible = false">取消</el-button>
          <el-button type="primary" size="small" :loading="saving" @click="handleSaveInd">确定</el-button>
        </div>
      </el-dialog>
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

.section-box {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  padding: 20px;
  border-radius: 12px;
  border: 1px solid rgba(102, 126, 234, 0.2);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  margin: 0;
  color: #303133;
  font-weight: 600;
  font-size: 16px;
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 40px;
}

.dimension-tag {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  border: none;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.dimension-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(102, 126, 234, 0.3);
}

.empty-text {
  color: #909399;
  font-size: 14px;
}
</style>

<script>
import { getDimensions, createDimension, updateDimension, deleteDimension } from '@/api/dimension'
import { getIndicators, createIndicator, updateIndicator, deleteIndicator } from '@/api/indicator'
import { getCategories } from '@/api/category'

export default {
  name: 'IndicatorManage',
  data() {
    return {
      dimensions: [],
      indicators: [],
      allCategories: [],
      filterDimensionId: null,
      saving: false,
      dimDialogVisible: false,
      indDialogVisible: false,
      dimForm: { id: null, name: '', sortOrder: 0 },
      indForm: {
        id: null, name: '', dimensionId: null, subCategoryId: null,
        formulaDesc: '', unit: '', polarity: '', dataSource: '',
        extractionMethod: '人工', sortOrder: 0
      },
      unitOptions: ['个', '%', '次', '小时', '人日']
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const [dimRes, catRes] = await Promise.all([getDimensions(), getCategories()])
      this.dimensions = dimRes.data
      this.allCategories = catRes.data
      await this.loadIndicators()
    },
    async loadIndicators() {
      const params = {}
      if (this.filterDimensionId) params.dimensionId = this.filterDimensionId
      const res = await getIndicators(params)
      this.indicators = res.data
    },
    // 维度操作
    showDimDialog(dim) {
      if (dim) {
        this.dimForm = { id: dim.id, name: dim.name, sortOrder: dim.sortOrder }
      } else {
        this.dimForm = { id: null, name: '', sortOrder: 0 }
      }
      this.dimDialogVisible = true
    },
    async handleSaveDim() {
      if (!this.dimForm.name) return this.$message.warning('请输入维度名称')
      this.saving = true
      try {
        if (this.dimForm.id) {
          await updateDimension(this.dimForm.id, this.dimForm)
        } else {
          await createDimension(this.dimForm)
        }
        this.dimDialogVisible = false
        this.$message.success('保存成功')
        await this.loadData()
      } finally {
        this.saving = false
      }
    },
    async handleDeleteDim(dim) {
      try {
        await this.$confirm('确定删除维度「' + dim.name + '」？', '确认删除', { type: 'warning' })
        await deleteDimension(dim.id)
        this.$message.success('删除成功')
        await this.loadData()
      } catch (e) { /* cancelled */ }
    },
    // 指标操作
    showIndDialog(row) {
      if (row) {
        this.indForm = {
          id: row.id, name: row.name, dimensionId: row.dimensionId,
          subCategoryId: row.subCategoryId, formulaDesc: row.formulaDesc,
          unit: row.unit, polarity: row.polarity, dataSource: row.dataSource,
          extractionMethod: row.extractionMethod, sortOrder: row.sortOrder
        }
      } else {
        this.indForm = {
          id: null, name: '', dimensionId: null, subCategoryId: null,
          formulaDesc: '', unit: '', polarity: '', dataSource: '',
          extractionMethod: '人工', sortOrder: 0
        }
      }
      this.indDialogVisible = true
    },
    async handleSaveInd() {
      if (!this.indForm.name) return this.$message.warning('请输入指标名称')
      if (!this.indForm.dimensionId) return this.$message.warning('请选择维度')
      if (!this.indForm.polarity) return this.$message.warning('请选择指标性质')
      this.saving = true
      try {
        if (this.indForm.id) {
          await updateIndicator(this.indForm.id, this.indForm)
        } else {
          await createIndicator(this.indForm)
        }
        this.indDialogVisible = false
        this.$message.success('保存成功')
        await this.loadIndicators()
      } finally {
        this.saving = false
      }
    },
    async handleDeleteInd(row) {
      try {
        await this.$confirm('确定删除指标「' + row.name + '」？删除后相关数据和得分也会清除。', '确认删除', { type: 'warning' })
        await deleteIndicator(row.id)
        this.$message.success('删除成功')
        await this.loadIndicators()
      } catch (e) { /* cancelled */ }
    }
  }
}
</script>
