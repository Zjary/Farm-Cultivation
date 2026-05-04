import axios from 'axios'
import type { InternalAxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

/**
 * 创建 axios 实例，统一配置基础路径和超时时间
 */
const service = axios.create({
  // 根据环境变量获取 API 基础路径，开发环境下通过 vite.config.ts 代理
  baseURL: import.meta.env.VITE_APP_BASE_API || '/api',
  timeout: 10000, // 设置请求超时时间为 10s
})

/**
 * 请求拦截器：在发送请求之前，为请求头添加 JWT Token
 */
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 输出请求数据到控制台
    console.log('API Request:', {
      url: config.url,
      method: config.method,
      params: config.params,
      data: config.data,
      headers: {
        ...config.headers,
        // 隐藏token信息，避免安全风险
        authorization: config.headers['Authorization'] ? 'Bearer ***' : undefined
      }
    })
    
    const userStore = useUserStore()
    // 如果本地存储中存在 Token，则将其添加到请求头的 Authorization 字段中
    if (userStore.token) {
      // 按照 JWT 规范，通常使用 Bearer 前缀
      config.headers['Authorization'] = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器：统一处理后端返回的状态码和错误提示
 */
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    
    // 输出API响应数据到控制台
    console.log('API Response:', {
      url: response.config.url,
      method: response.config.method,
      status: response.status,
      data: res
    })

    // 约定：code 为 200 表示业务处理成功
    if (res.code !== 200) {
      if (!(response.config as any).silentError) {
        ElMessage({
          message: res.msg || res.message || '系统异常',
          type: 'error',
          duration: 5 * 1000,
        })
      }

      // 处理 Token 失效或鉴权失败的情况
      if (res.code === 401 || res.code === 403) {
        // 提示用户重新登录，并清除本地 Token
        ElMessageBox.confirm('登录状态已过期，请重新登录', '提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning',
        }).then(() => {
          const userStore = useUserStore()
          userStore.logout().then(() => {
            location.reload() // 刷新页面，触发路由守卫跳转到登录页
          })
        })
      }
      return Promise.reject(new Error(res.msg || res.message || 'Error'))
    } else {
      // 输出成功响应的数据到控制台（更详细）
      console.log('API Success Data:', {
        url: response.config.url,
        data: res.data || res
      })
      // 返回业务数据部分
      return res.data || res
    }
  },
  (error) => {
    // 输出错误信息到控制台
    console.error('API Error:', {
      url: error.config?.url,
      method: error.config?.method,
      message: error.message,
      status: error.response?.status,
      data: error.response?.data
    })
    
    let message = error.message
    if (message === 'Network Error') {
      message = '后端服务连接异常'
    } else if (message.includes('timeout')) {
      message = '请求服务超时'
    } else if (message.includes('Request failed with status code')) {
      message = '系统接口异常'
    }
    if (!(error.config as any)?.silentError) {
      ElMessage({
        message: message,
        type: 'error',
        duration: 5 * 1000,
      })
    }
    return Promise.reject(error)
  }
)

export default service