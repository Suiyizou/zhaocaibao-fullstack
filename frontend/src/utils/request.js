import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 axios 实例
const service = axios.create({
  baseURL: '/api', // 配合 vite.config.js 中的 proxy
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      if (!config.headers) config.headers = {}
      config.headers.token = token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    const res = response.data
    // 约定 code 200 为成功
    if (res.code !== 200) {
      // 统一错误提示
      ElMessage.error(res.message || '操作失败，请稍后再试')
      
      // 处理 401 未登录
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('role')
        window.location.href = '/login'
      }
      
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  (error) => {
    // 处理网络错误
    const message = error.response?.data?.message || '网络错误，请检查您的连接'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default service
