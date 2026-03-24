import Vue from 'vue'
import VueRouter from 'vue-router'
// import store from '../store' // 不再需要直接导入store，改为使用sessionStorage

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../components/AppLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '综合评价' }
      },
      {
        path: 'system-comparison',
        name: 'SystemComparison',
        component: () => import('../views/SystemComparison.vue'),
        meta: { title: '系统对比' }
      },
      {
        path: 'data-entry',
        name: 'DataEntry',
        component: () => import('../views/DataEntry.vue'),
        meta: { title: '数据录入' }
      },
      {
        path: 'score-detail',
        name: 'ScoreDetail',
        component: () => import('../views/ScoreDetail.vue'),
        meta: { title: '指标明细' }
      },
      {
        path: 'dimension-weight-config',
        name: 'DimensionWeightConfig',
        component: () => import('../views/DimensionWeightConfig.vue'),
        meta: { title: '维度权重配置' }
      },
      {
        path: 'indicator-weight-config',  // 保持原路径以兼容现有链接
        name: 'IndicatorWeightConfig',
        component: () => import('../views/WeightConfig.vue'),
        meta: { title: '指标权重配置' }
      },
      // 兼容旧路由
      {
        path: 'weight-config',
        redirect: '/indicator-weight-config'
      },
      // {
      //   path: 'weight-history',
      //   name: 'WeightHistory',
      //   component: () => import('../views/WeightHistory.vue'),
      //   meta: { title: '变更历史' }
      // },
      {
        path: 'indicator-manage',
        name: 'IndicatorManage',
        component: () => import('../views/IndicatorManage.vue'),
        meta: { title: '指标管理' }
      },
      {
        path: 'category-manage',
        name: 'CategoryManage',
        component: () => import('../views/CategoryManage.vue'),
        meta: { title: '类别管理' }
      },
      {
        path: 'system-manage',
        name: 'SystemManage',
        component: () => import('../views/SystemManage.vue'),
        meta: { title: '系统管理' }
      },
      {
        path: 'period-manage',
        name: 'PeriodManage',
        component: () => import('../views/PeriodManage.vue'),
        meta: { title: '期次管理' }
      }
    ]
  }
]

const router = new VueRouter({
  routes
})

// Navigation guard: redirect to login if not authenticated
router.beforeEach((to, from, next) => {
  // 检查认证状态（优先使用sessionStorage以确保准确性）
  const isAuthenticated = !!sessionStorage.getItem('username')
  
  // 避免在相同路径间无限循环
  if (to.path === from.path) {
    return next(false)
  }
  
  // 特殊处理：登录页逻辑
  if (to.path === '/login') {
    if (isAuthenticated) {
      // 已登录用户访问登录页，直接跳转到仪表板
      next('/dashboard')
    } else {
      // 未登录用户正常访问登录页
      next()
    }
  } else {
    // 其他页面都需要认证
    if (!isAuthenticated) {
      next('/login')
    } else {
      next()
    }
  }
})

export default router
