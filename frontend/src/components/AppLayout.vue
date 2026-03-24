<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo-section">
        <div class="logo">
          <svg width="32" height="32" viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="16" cy="16" r="12" fill="var(--color-primary)" opacity="0.1"/>
            <path d="M12 14L15 17L20 13" stroke="var(--color-primary)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <div class="app-info">
          <h2 class="app-title">好不好</h2>
          <p class="app-subtitle">评价指标体系</p>
        </div>
      </div>

      <el-menu
        :default-active="$route.path"
        router
        background-color="#ffffff"
        text-color="#303133"
        active-text-color="#409eff"
        class="nav-menu"
      >
        <el-menu-item index="/dashboard">
          <i class="el-icon-data-analysis"></i>
          <span slot="title">综合评价</span>
        </el-menu-item>
        <el-menu-item index="/system-comparison">
          <i class="el-icon-s-data"></i>
          <span slot="title">系统对比</span>
        </el-menu-item>
        <el-menu-item index="/data-entry">
          <i class="el-icon-edit-outline"></i>
          <span slot="title">数据录入</span>
        </el-menu-item>
        <el-menu-item index="/score-detail">
          <i class="el-icon-document"></i>
          <span slot="title">指标明细</span>
        </el-menu-item>

        <el-submenu index="weights">
          <template slot="title">
            <i class="el-icon-setting"></i>
            <span>权重配置</span>
          </template>
          <el-menu-item index="/dimension-weight-config">
            <i class="el-icon-s-marketing"></i>
            <span slot="title">维度权重配置</span>
          </el-menu-item>
          <el-menu-item index="/indicator-weight-config">
            <i class="el-icon-s-data"></i>
            <span slot="title">指标权重配置</span>
          </el-menu-item>
        </el-submenu>

        <el-submenu index="management">
          <template slot="title">
            <i class="el-icon-s-order"></i>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/indicator-manage">
            <i class="el-icon-menu"></i>
            <span slot="title">指标管理</span>
          </el-menu-item>
          <el-menu-item index="/category-manage">
            <i class="el-icon-files"></i>
            <span slot="title">类别管理</span>
          </el-menu-item>
          <el-menu-item index="/system-manage">
            <i class="el-icon-monitor"></i>
            <span slot="title">系统管理</span>
          </el-menu-item>
          <el-menu-item index="/period-manage">
            <i class="el-icon-date"></i>
            <span slot="title">期次管理</span>
          </el-menu-item>
        </el-submenu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-right">
          <div class="user-info">
            <el-avatar :size="32" icon="el-icon-user" class="user-avatar"></el-avatar>
            <span class="username">{{ username }}</span>
          </div>
          <el-button
            type="text"
            icon="el-icon-switch-button"
            @click="handleLogout"
            class="logout-btn"
          >
            退出登录
          </el-button>
        </div>
      </el-header>

      <el-main class="main-content">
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

<style scoped>
.layout-container {
  height: 100vh;
  display: flex;
}

.sidebar {
  background-color: #ffffff;
  border-right: 1px solid #e4e7ed;
  overflow-y: auto;
  flex-shrink: 0;
}

.logo-section {
  display: flex;
  align-items: center;
  padding: 20px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
}

.logo {
  flex-shrink: 0;
  margin-right: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  backdrop-filter: blur(10px);
}

.logo svg {
  width: 24px;
  height: 24px;
}

.logo svg path {
  stroke: white;
}

.logo svg circle {
  fill: rgba(255, 255, 255, 0.2);
}

.app-info {
  display: flex;
  flex-direction: column;
}

.app-title {
  margin: 0 0 4px 0;
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  line-height: 1.2;
}

.app-subtitle {
  margin: 0;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.2;
}

.nav-menu {
  border: none;
  height: calc(100vh - 120px);
  background: #ffffff;
}

.nav-menu::v-deep .el-menu-item,
.nav-menu::v-deep .el-submenu__title {
  border-radius: 8px;
  margin: 4px 12px;
  height: 44px;
  line-height: 44px;
  padding-left: 16px !important;
  transition: all 0.3s ease;
  color: #303133;
}

.nav-menu::v-deep .el-menu-item:hover,
.nav-menu::v-deep .el-submenu__title:hover {
  background: #f5f7fa;
  color: #409eff;
}

.nav-menu::v-deep .el-menu-item.is-active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #ffffff !important;
  font-weight: 500;
}

.nav-menu::v-deep .el-menu-item.is-active i {
  color: #ffffff !important;
}

.nav-menu::v-deep .el-submenu .el-menu {
  background: #fafafa;
}

.nav-menu::v-deep .el-submenu .el-menu-item {
  margin: 2px 8px;
  padding-left: 36px !important;
  color: #606266;
  font-size: 13px;
  height: 38px;
  line-height: 38px;
}

.nav-menu::v-deep .el-submenu .el-menu-item i {
  font-size: 14px;
}

.nav-menu::v-deep .el-submenu .el-menu-item:hover {
  background: #f5f7fa;
  color: #409eff;
}

.nav-menu::v-deep .el-submenu .el-menu-item.is-active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #ffffff;
}

.nav-menu::v-deep .el-menu-item i,
.nav-menu::v-deep .el-submenu__title i {
  margin-right: 8px;
  font-size: 16px;
}

.header {
  background-color: #ffffff;
  border-bottom: 1px solid #f0f0f0;
  padding: 0 24px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 16px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  border-radius: 20px;
  border: 1px solid #e0e6ed;
}

.username {
  font-size: 14px;
  color: #303133;
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: 2px solid #ffffff;
}

.logout-btn {
  font-size: 14px;
  color: #909399;
}

.logout-btn:hover {
  color: #f56c6c;
}

.main-content {
  background-color: #f5f7fa;
  padding: 0;
  overflow-y: auto;
  border: none !important;
  box-shadow: none !important;
}
</style>
