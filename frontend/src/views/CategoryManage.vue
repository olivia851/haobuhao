<template>
  <div class="page-container">
    <div class="card-container">
      <h2 class="page-title">类别管理</h2>

      <el-row :gutter="24">
        <!-- 左侧：类别列表 -->
        <el-col :span="10">
          <div class="section-header">
            <h3 class="section-title">类别</h3>
            <el-button type="primary" size="small" icon="el-icon-plus" @click="showCatDialog(null)">新增类别</el-button>
          </div>
          <el-table :data="categories" stripe highlight-current-row
            @current-change="handleCatSelect">
            <el-table-column prop="name" label="类别名称">
              <template slot-scope="{ row }">
                <span class="entity-category">{{ row.name }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="60" align="center" />
            <el-table-column label="操作" width="120" align="center">
              <template slot-scope="{ row }">
                <el-button type="text" size="small" @click.stop="showCatDialog(row)">编辑</el-button>
                <el-button type="text" size="small" style="color: #f56c6c;" @click.stop="handleDeleteCat(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-col>

        <!-- 右侧：小类列表 -->
        <el-col :span="14">
          <div class="section-header">
            <h3 class="section-title">{{ selectedCat ? selectedCat.name + ' - 小类' : '请选择类别' }}</h3>
            <el-button type="primary" size="small" icon="el-icon-plus" :disabled="!selectedCat" @click="showSubDialog(null)">新增小类</el-button>
          </div>
          <el-table :data="currentSubs" stripe>
            <el-table-column prop="name" label="小类名称">
              <template slot-scope="{ row }">
                <span class="entity-subcategory">{{ row.name }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="60" align="center" />
            <el-table-column label="操作" width="120" align="center">
              <template slot-scope="{ row }">
                <el-button type="text" size="small" @click="showSubDialog(row)">编辑</el-button>
                <el-button type="text" size="small" style="color: #f56c6c;" @click="handleDeleteSub(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-col>
      </el-row>

      <!-- 类别弹窗 -->
      <el-dialog
        :title="catForm.id ? '编辑类别' : '新增类别'"
        :visible.sync="catDialogVisible"
        width="400px"
        :modal-append-to-body="true"
        :append-to-body="true"
        :destroy-on-close="true">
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
      <el-dialog
        :title="subForm.id ? '编辑小类' : '新增小类'"
        :visible.sync="subDialogVisible"
        width="400px"
        :modal-append-to-body="true"
        :append-to-body="true"
        :destroy-on-close="true">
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
</style>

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
