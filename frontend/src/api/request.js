import axios from 'axios'
import { Message } from 'element-ui'
import store from '../store'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000  // 增加到30秒
})

// 请求取消令牌
let pendingRequests = new Map()

// 需要跳过错误提示的路径
const SKIP_ERROR_PATHS = ['/login']

request.interceptors.request.use(
  config => {
    // 生成请求key
    const requestKey = `${config.method}-${config.url}`
    
    // 如果存在相同请求，取消之前的
    if (pendingRequests.has(requestKey)) {
      const cancel = pendingRequests.get(requestKey)
      cancel && cancel('请求被取消')
    }
    
    // 创建新的取消令牌
    config.cancelToken = new axios.CancelToken(cancel => {
      pendingRequests.set(requestKey, cancel)
    })
    
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    // 请求完成后清除
    const requestKey = `${response.config.method}-${response.config.url}`
    pendingRequests.delete(requestKey)
    
    const res = response.data
    if (res.code !== 200) {
      // 对于登录相关请求，不显示全局错误提示
      if (!SKIP_ERROR_PATHS.includes(response.config.url)) {
        Message.error(res.message || '请求失败')
      }
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  error => {
    // 请求完成后清除
    if (error.config) {
      const requestKey = `${error.config.method}-${error.config.url}`
      pendingRequests.delete(requestKey)
    }
    
    // 处理各种错误情况
    if (axios.isCancel(error)) {
      // 请求被取消，不显示错误提示
      console.log('Request canceled:', error.message)
      return Promise.reject(error)
    } else if (error.code === 'ECONNABORTED') {
      // 超时错误
      if (!SKIP_ERROR_PATHS.includes(error.config?.url)) {
        Message.error('请求超时，请稍后重试')
      }
    } else if (error.response && error.response.status === 401) {
      store.dispatch('auth/logout')
      router.push('/login')
      if (!SKIP_ERROR_PATHS.includes(error.config?.url)) {
        Message.error('会话已过期，请重新登录')
      }
    } else if (error.response && error.response.data) {
      // 展示后端返回的具体错误信息
      const errorMsg = error.response.data.message || error.message || '网络错误'
      if (!SKIP_ERROR_PATHS.includes(error.config?.url)) {
        Message.error(errorMsg)
      }
    } else {
      if (!SKIP_ERROR_PATHS.includes(error.config?.url)) {
        Message.error(error.message || '网络错误')
      }
    }
    return Promise.reject(error)
  }
)

export default request
