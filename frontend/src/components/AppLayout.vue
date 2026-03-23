<template>
  <el-container style="min-height: 100vh;">
    <el-aside width="200px" style="background-color: var(--color-white); border-right: 1px solid var(--color-border-base);">
      <div style="padding: var(--spacing-md); font-size: var(--font-size-h2); font-weight: var(--font-weight-bold); color: var(--color-primary);">
        好不好
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="var(--color-white)"
        text-color="var(--color-text-base)"
        active-text-color="var(--color-primary)"
      >
        <el-menu-item index="/dashboard">
          <i class="el-icon-data-analysis"></i>
          <span>综合评价</span>
        </el-menu-item>
        <el-menu-item index="/data-entry">
          <i class="el-icon-edit-outline"></i>
          <span>数据录入</span>
        </el-menu-item>
        <el-menu-item index="/score-detail">
          <i class="el-icon-document"></i>
          <span>指标明细</span>
        </el-menu-item>
        <el-menu-item index="/weight-config">
          <i class="el-icon-setting"></i>
          <span>权重配置</span>
        </el-menu-item>
        <el-menu-item index="/weight-history">
          <i class="el-icon-time"></i>
          <span>变更历史</span>
        </el-menu-item>
        <el-menu-item index="/system-manage">
          <i class="el-icon-monitor"></i>
          <span>系统管理</span>
        </el-menu-item>
        <el-menu-item index="/period-manage">
          <i class="el-icon-date"></i>
          <span>期次管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background-color: var(--color-white); border-bottom: 1px solid var(--color-border-base); display: flex; align-items: center; justify-content: flex-end;">
        <span style="margin-right: var(--spacing-md); color: var(--color-text-tip);">{{ username }}</span>
        <el-button type="text" @click="handleLogout">退出登录</el-button>
      </el-header>
      <el-main style="background-color: var(--color-bg-page); padding: 0;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { logout } from '@/api/auth'

export default {
  name: 'AppLayout',
  computed: {
    username() {
      return this.$store.state.auth.username
    }
  },
  methods: {
    async handleLogout() {
      try {
        await logout()
      } catch (e) {
        // 忽略网络错误，仍然清理前端状态
      }
      this.$store.dispatch('auth/logout')
      this.$router.push('/login')
    }
  }
}
</script>
