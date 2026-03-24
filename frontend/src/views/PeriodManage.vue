<template>
  <div class="page-container">
    <div class="card-container">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--spacing-md);">
        <h2 style="color: var(--color-text-main); font-weight: var(--font-weight-bold);">期次管理</h2>
        <el-button type="primary" icon="el-icon-plus" @click="dialogVisible = true">新增期次</el-button>
      </div>

      <el-table v-if="periods.length" :data="periods" stripe border size="small"
        :header-cell-style="{ background: 'var(--table-header-bg)' }">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="期次名称" min-width="150" />
        <el-table-column prop="startDate" label="开始日期" width="140" />
        <el-table-column prop="endDate" label="结束日期" width="140" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
      </el-table>
      <el-empty v-else description="暂无期次" />

      <el-dialog
        title="新增期次"
        :visible.sync="dialogVisible"
        width="480px"
        :modal-append-to-body="true"
        :append-to-body="true"
        :destroy-on-close="true">
        <el-form ref="form" :model="form" :rules="rules" label-width="80px">
          <el-form-item label="名称" prop="name">
            <el-input v-model="form.name" placeholder="如: 2026-Q1" />
          </el-form-item>
          <el-form-item label="开始日期">
            <el-date-picker v-model="form.startDate" type="date" value-format="yyyy-MM-dd" style="width: 100%;" />
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker v-model="form.endDate" type="date" value-format="yyyy-MM-dd" style="width: 100%;" />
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
  name: 'PeriodManage',
  data() {
    return {
      periods: [],
      dialogVisible: false,
      form: { name: '', startDate: '', endDate: '' },
      rules: { name: [{ required: true, message: '请输入期次名称', trigger: 'blur' }] },
      saving: false
    }
  },
  created() {
    this.loadPeriods()
  },
  methods: {
    async loadPeriods() {
      const res = await request.get('/periods')
      this.periods = res.data
    },
    handleSave() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.saving = true
        try {
          await request.post('/periods', this.form)
          this.$message.success('创建成功')
          this.dialogVisible = false
          this.form = { name: '', startDate: '', endDate: '' }
          this.loadPeriods()
        } finally {
          this.saving = false
        }
      })
    }
  }
}
</script>
