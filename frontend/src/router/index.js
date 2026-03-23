import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '../store'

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
        path: 'weight-config',
        name: 'WeightConfig',
        component: () => import('../views/WeightConfig.vue'),
        meta: { title: '权重配置' }
      },
      {
        path: 'weight-history',
        name: 'WeightHistory',
        component: () => import('../views/WeightHistory.vue'),
        meta: { title: '变更历史' }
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
  const isAuthenticated = store.state.auth.authenticated
  if (to.path !== '/login' && !isAuthenticated) {
    next('/login')
  } else {
    next()
  }
})

export default router
