<template>
  <div class="page-container">
    <div class="card-container">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--spacing-md);">
        <h2 style="color: var(--color-text-main); font-weight: var(--font-weight-bold);">系统管理</h2>
        <el-button type="primary" icon="el-icon-plus" @click="openDialog(null)">新增系统</el-button>
      </div>

      <el-table v-if="systems.length" :data="systems" stripe border size="small"
        :header-cell-style="{ background: 'var(--table-header-bg)' }">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="系统名称" min-width="150" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="100">
          <template slot-scope="{ row }">
            <el-button type="text" @click="openDialog(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无系统" />

      <el-dialog
        :title="editingId ? '编辑系统' : '新增系统'"
        :visible.sync="dialogVisible"
        width="480px"
        :modal-append-to-body="true"
        :append-to-body="true"
        :destroy-on-close="true">
        <el-form ref="form" :model="form" :rules="rules" label-width="80px">
          <el-form-item label="名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入系统名称" />
          </el-form-item>
          <el-form-item label="描述">
            <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
          </el-form-item>
        </el-form>
        <span slot="footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
        </span>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'SystemManage',
  data() {
    return {
      systems: [],
      dialogVisible: false,
      editingId: null,
      form: { name: '', description: '' },
      rules: { name: [{ required: true, message: '请输入系统名称', trigger: 'blur' }] },
      saving: false
    }
  },
  created() {
    this.loadSystems()
  },
  methods: {
    async loadSystems() {
      const res = await request.get('/systems')
      this.systems = res.data
    },
    openDialog(row) {
      this.editingId = row ? row.id : null
      this.form = row ? { name: row.name, description: row.description || '' } : { name: '', description: '' }
      this.dialogVisible = true
    },
    handleSave() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.saving = true
        try {
          if (this.editingId) {
            await request.put('/systems/' + this.editingId, this.form)
          } else {
            await request.post('/systems', this.form)
          }
          this.$message.success('保存成功')
          this.dialogVisible = false
          this.loadSystems()
        } finally {
          this.saving = false
        }
      })
    }
  }
}
</script>
