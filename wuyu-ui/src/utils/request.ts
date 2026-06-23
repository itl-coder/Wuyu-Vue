import axios, { type AxiosInstance, type InternalAxiosRequestConfig } from 'axios'
import { getToken, removeToken } from './auth'
import { ElMessage } from 'element-plus'

/** Axios实例 —— 所有HTTP请求的入口 */
const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

/** 请求拦截器：自动附加Token */
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken()
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

/** 响应拦截器：解包 + 错误处理 */
request.interceptors.response.use(
  (response) => {
    const { code, msg, data } = response.data
    if (code === 200) {
      return data  // 解包：组件直接拿到data
    }
    // 401：Token过期
    if (code === 401) {
      removeToken()
      window.location.href = '/login'
      return Promise.reject(new Error(msg || '请重新登录'))
    }
    ElMessage.error(msg || '请求失败')
    return Promise.reject(new Error(msg))
  },
  (error) => {
    // 网络错误或5xx
    const msg = error.response?.data?.msg || error.message || '网络错误'
    ElMessage.error(msg)
    return Promise.reject(error)
  },
)

export default request
