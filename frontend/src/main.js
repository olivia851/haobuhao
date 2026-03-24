import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'

// Element UI
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
Vue.use(ElementUI, { size: 'medium' })

// vue-echarts
import ECharts from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { RadarChart, BarChart, LineChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  RadarComponent,
  GridComponent
} from 'echarts/components'

use([
  CanvasRenderer,
  RadarChart,
  BarChart,
  LineChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  RadarComponent,
  GridComponent
])
Vue.component('v-chart', ECharts)

// Theme styles
import './styles/theme.css'
import './styles/entity-styles.css'

Vue.config.productionTip = false

// 应用初始化时同步认证状态
store.dispatch('auth/initAuth')

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
