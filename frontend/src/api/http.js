import axios from 'axios'
import { getToken, clearAuth } from '../utils/auth'

// 统一的 Axios 实例：同源 baseURL（由 Vite / Nginx 代理 /api），超时 10s
const http = axios.create({ timeout: 10000 })

// 请求拦截器：自动携带 Bearer Token
http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：解包统一返回结构 { code, message, data }，统一处理 401 与错误信息
http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body.code !== 'undefined' && body.code !== 200) {
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body
  },
  (error) => {
    const res = error.response
    const body = res && res.data
    let message = (body && body.message) || error.message || '网络异常，请稍后重试'
    if (error.code === 'ECONNABORTED') message = '请求超时，请检查后端服务是否已启动'
    if (!res) message = '无法连接服务器，请确认后端已启动'
    if (res && res.status === 401) {
      clearAuth()
      if (!window.location.pathname.startsWith('/login')) {
        window.location.href = '/login?redirect=' + encodeURIComponent(window.location.pathname + window.location.search)
      }
    }
    return Promise.reject(new Error(message))
  }
)

export default http
