<template>
  <div class="login-wrapper">
    <!-- 背景装饰元素 -->
    <div class="background-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
      <div class="grid-pattern"></div>
    </div>
    
    <!-- 主要登录容器 -->
    <div class="login-container">
      <div class="login-card">
        <!-- Logo 和标题区域 -->
        <div class="header-section">
          <div class="logo">
            <svg width="48" height="48" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="24" cy="24" r="20" fill="var(--color-primary)" opacity="0.1"/>
              <path d="M16 22L22 28L32 18" stroke="var(--color-primary)" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
              <circle cx="24" cy="24" r="22" stroke="var(--color-primary)" stroke-width="1" opacity="0.3"/>
            </svg>
          </div>
          <h1 class="main-title">好不好评价指标体系</h1>
          <p class="subtitle">智能化系统评估与管理平台</p>
        </div>

        <!-- 登录表单 -->
        <el-form 
          ref="loginForm" 
          :model="form" 
          :rules="rules" 
          @submit.native.prevent="handleLogin"
          class="login-form"
        >
          <el-form-item prop="username">
            <div class="input-wrapper">
              <i class="el-icon-user input-icon"></i>
              <el-input 
                v-model="form.username" 
                placeholder="请输入用户名"
                class="custom-input"
              />
            </div>
          </el-form-item>
          
          <el-form-item prop="password">
            <div class="input-wrapper">
              <i class="el-icon-lock input-icon"></i>
              <el-input 
                v-model="form.password" 
                type="password" 
                placeholder="请输入密码"
                show-password
                class="custom-input"
              />
            </div>
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              :loading="loading" 
              native-type="submit"
              class="login-button"
              size="large"
            >
              <span v-if="!loading">登 录</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 底部信息 -->
        <div class="footer-info">
          <p class="version-info">v2.0.0</p>
          <p class="copyright">© 2024 好不好评价系统</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/auth'

export default {
  name: 'Login',
  data() {
    return {
      form: { username: '', password: '' },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 2, message: '用户名至少2个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码至少6个字符', trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (!valid) return
        
        this.loading = true
        login(this.form)
          .then(res => {
            this.$store.dispatch('auth/login', res.data.username)
            this.$router.push('/dashboard')
          })
          .catch(error => {
            this.$message.error(error.message || '登录失败，请检查用户名和密码')
          })
          .finally(() => {
            this.loading = false
          })
      })
    }
  }
}
</script>

<style scoped>
.login-wrapper {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  overflow: hidden;
}

/* 背景装饰元素 */
.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
  animation: float 6s ease-in-out infinite;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: -50px;
  animation: float 8s ease-in-out infinite reverse;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  right: 10%;
  animation: float 7s ease-in-out infinite;
}

.grid-pattern {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(rgba(255,255,255,0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.05) 1px, transparent 1px);
  background-size: 30px 30px;
  animation: grid-move 20s linear infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(180deg); }
}

@keyframes grid-move {
  0% { transform: translate(0, 0); }
  100% { transform: translate(30px, 30px); }
}

/* 登录容器 */
.login-container {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 420px;
  padding: 20px;
}

.login-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 40px 35px;
  box-shadow: 
    0 25px 50px rgba(0, 0, 0, 0.15),
    0 10px 20px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.login-card:hover {
  transform: translateY(-5px);
  box-shadow: 
    0 35px 60px rgba(0, 0, 0, 0.2),
    0 15px 25px rgba(0, 0, 0, 0.15);
}

/* 头部区域 */
.header-section {
  text-align: center;
  margin-bottom: 35px;
}

.logo {
  margin-bottom: 20px;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.main-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  letter-spacing: 0.5px;
}

.subtitle {
  font-size: 14px;
  color: #666;
  margin: 0;
  font-weight: 400;
}

/* 表单样式 */
.login-form {
  margin-bottom: 25px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 15px;
  color: #909399;
  z-index: 1;
  font-size: 18px;
}

.custom-input ::v-deep .el-input__inner {
  padding-left: 45px;
  padding-right: 20px;
  height: 50px;
  border-radius: 12px;
  border: 2px solid #e4e7ed;
  background: #fafafa;
  font-size: 15px;
  transition: all 0.3s ease;
}

.custom-input ::v-deep .el-input__inner:focus {
  border-color: var(--color-primary);
  background: white;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

.custom-input ::v-deep .el-input__icon {
  line-height: 50px;
  color: #909399;
}

/* 登录按钮 */
.login-button {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 1px;
  background: linear-gradient(135deg, var(--color-primary) 0%, #337ecc 100%);
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3);
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(64, 158, 255, 0.4);
  background: linear-gradient(135deg, #337ecc 0%, var(--color-primary) 100%);
}

.login-button:active {
  transform: translateY(0);
}

/* 底部信息 */
.footer-info {
  text-align: center;
  color: #909399;
  font-size: 12px;
}

.version-info {
  margin: 0 0 5px 0;
  font-weight: 500;
}

.copyright {
  margin: 0;
  opacity: 0.8;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-container {
    padding: 15px;
  }
  
  .login-card {
    padding: 30px 25px;
  }
  
  .main-title {
    font-size: 20px;
  }
  
  .custom-input ::v-deep .el-input__inner {
    height: 45px;
    font-size: 14px;
  }
  
  .login-button {
    height: 45px;
    font-size: 15px;
  }
}

/* 表单动画 */
.el-form-item {
  margin-bottom: 20px;
  opacity: 0;
  animation: fadeInUp 0.5s ease forwards;
}

.el-form-item:nth-child(1) { animation-delay: 0.1s; }
.el-form-item:nth-child(2) { animation-delay: 0.2s; }
.el-form-item:nth-child(3) { animation-delay: 0.3s; }

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>