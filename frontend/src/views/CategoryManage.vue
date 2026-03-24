<template>
  <div class="page-container">
    <div class="card-container">
      <h2 style="margin-bottom: var(--spacing-md); color: var(--color-text-main); font-weight: var(--font-weight-bold);">类别管理</h2>

      <el-row :gutter="24">
        <!-- 左侧：类别列表 -->
        <el-col :span="10">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--spacing-sm);">
            <h3>类别</h3>
            <el-button type="primary" size="small" icon="el-icon-plus" @click="showCatDialog(null)">新增类别</el-button>
          </div>
          <el-table :data="categories" stripe border size="small" highlight-current-row
            :header-cell-style="{ background: 'var(--table-header-bg)' }"
            @current-change="handleCatSelect">
            <el-table-column prop="name" label="类别名称" />
            <el-table-column prop="sortOrder" label="排序" width="60" align="center" />
            <el-table-column label="操作" width="120" align="center">
              <template slot-scope="{ row }">
                <el-button type="text" size="small" @click.stop="showCatDialog(row)">编辑</el-button>
                <el-button type="text" size="small" style="color: var(--color-danger);" @click.stop="handleDeleteCat(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-col>

        <!-- 右侧：小类列表 -->
        <el-col :span="14">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--spacing-sm);">
            <h3>{{ selectedCat ? selectedCat.name + ' - 小类' : '请选择类别' }}</h3>
            <el-button type="primary" size="small" icon="el-icon-plus" :disabled="!selectedCat" @click="showSubDialog(null)">新增小类</el-button>
          </div>
          <el-table :data="currentSubs" stripe border size="small"
            :header-cell-style="{ background: 'var(--table-header-bg)' }">
            <el-table-column prop="name" label="小类名称" />
            <el-table-column prop="sortOrder" label="排序" width="60" align="center" />
            <el-table-column label="操作" width="120" align="center">
              <template slot-scope="{ row }">
                <el-button type="text" size="small" @click="showSubDialog(row)">编辑</el-button>
                <el-button type="text" size="small" style="color: var(--color-danger);" @click="handleDeleteSub(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-col>
      </el-row>

      <!-- 类别弹窗 -->
      <el-dialog :title="catForm.id ? '编辑类别' : '新增类别'" :visible.sync="catDialogVisible" width="400px">
        <el-form :model="catForm" label-width="80px" size="small">
          <el-form-item label="名称">
            <el-input v-model="catForm.name" placeholder="请输入类别名称" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="catForm.sortOrder" :min="0" />
          </el-form-item>
        </el-form>
        <div slot="footer">
          <el-button size="small" @click="catDialogVisible = false">取消</el-button>
          <el-button type="primary" size="small" :loading="saving" @click="handleSaveCat">确定</el-button>
        </div>
      </el-dialog>

      <!-- 小类弹窗 -->
      <el-dialog :title="subForm.id ? '编辑小类' : '新增小类'" :visible.sync="subDialogVisible" width="400px">
        <el-form :model="subForm" label-width="80px" size="small">
          <el-form-item label="名称">
            <el-input v-model="subForm.name" placeholder="请输入小类名称" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="subForm.sortOrder" :min="0" />
          </el-form-item>
        </el-form>
        <div slot="footer">
          <el-button size="small" @click="subDialogVisible = false">取消</el-button>
          <el-button type="primary" size="small" :loading="saving" @click="handleSaveSub">确定</el-button>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import { getCategories, createCategory, updateCategory, deleteCategory, createSubCategory, updateSubCategory, deleteSubCategory } from '@/api/category'

export default {
  name: 'CategoryManage',
  data() {
    return {
      categories: [],
      selectedCat: null,
      catDialogVisible: false,
      subDialogVisible: false,
      saving: false,
      catForm: { id: null, name: '', sortOrder: 0 },
      subForm: { id: null, name: '', sortOrder: 0 }
    }
  },
  computed: {
    currentSubs() {
      if (!this.selectedCat) return []
      const cat = this.categories.find(c => c.id === this.selectedCat.id)
      return cat ? cat.subCategories : []
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const res = await getCategories()
      this.categories = res.data
    },
    handleCatSelect(row) {
      this.selectedCat = row
    },
    showCatDialog(row) {
      if (row) {
        this.catForm = { id: row.id, name: row.name, sortOrder: row.sortOrder }
      } else {
        this.catForm = { id: null, name: '', sortOrder: 0 }
      }
      this.catDialogVisible = true
    },
    async handleSaveCat() {
      if (!this.catForm.name) return this.$message.warning('请输入类别名称')
      this.saving = true
      try {
        if (this.catForm.id) {
          await updateCategory(this.catForm.id, this.catForm)
        } else {
          await createCategory(this.catForm)
        }
        this.catDialogVisible = false
        this.$message.success('保存成功')
        await this.loadData()
      } finally {
        this.saving = false
      }
    },
    async handleDeleteCat(row) {
      try {
        await this.$confirm('确定删除类别「' + row.name + '」？', '确认删除', { type: 'warning' })
        await deleteCategory(row.id)
        this.$message.success('删除成功')
        if (this.selectedCat && this.selectedCat.id === row.id) this.selectedCat = null
        await this.loadData()
      } catch (e) { /* cancelled */ }
    },
    showSubDialog(row) {
      if (row) {
        this.subForm = { id: row.id, name: row.name, sortOrder: row.sortOrder }
      } else {
        this.subForm = { id: null, name: '', sortOrder: 0 }
      }
      this.subDialogVisible = true
    },
    async handleSaveSub() {
      if (!this.subForm.name) return this.$message.warning('请输入小类名称')
      this.saving = true
      try {
        if (this.subForm.id) {
          await updateSubCategory(this.subForm.id, this.subForm)
        } else {
          await createSubCategory(this.selectedCat.id, this.subForm)
        }
        this.subDialogVisible = false
        this.$message.success('保存成功')
        await this.loadData()
      } finally {
        this.saving = false
      }
    },
    async handleDeleteSub(row) {
      try {
        await this.$confirm('确定删除小类「' + row.name + '」？', '确认删除', { type: 'warning' })
        await deleteSubCategory(row.id)
        this.$message.success('删除成功')
        await this.loadData()
      } catch (e) { /* cancelled */ }
    }
  }
}
</script>
