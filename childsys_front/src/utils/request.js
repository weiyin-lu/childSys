import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from './auth'

const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = 'Bearer ' + token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      // 优先显示后端返回的友好错误消息
      const msg = res.message || '操作失败'
      ElMessage.error(msg)
      if (res.code === 401) {
        clearAuth()
        window.location.href = '/login'
      }
      return Promise.reject(new Error(msg))
    }
    return res.data
  },
  error => {
    // 提取后端返回的错误消息
    let msg = '网络错误'
    if (error.response?.data?.message) {
      msg = error.response.data.message
    } else if (error.response?.data?.error) {
      msg = error.response.data.error
    } else if (error.message) {
      msg = error.message
    }
    // 如果请求配置了 silentError，不弹出错误提示
    if (!error.config?.silentError) {
      ElMessage.error(msg)
    }
    return Promise.reject(new Error(msg))
  }
)

export default request
