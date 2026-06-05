import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '@/router'

const API_CONFIG = {
  baseURL: '/api',
  timeout: 15000,
  withCredentials: false,
  retryCount: 2,
  retryDelay: 1000
}

/**
 * 获取 DevOps 运维 Token（用于调用后端受限的 dev 接口，如一键清库）.
 * <p>从 Vite 注入的环境变量 {@code VITE_DEV_OPS_TOKEN} 读取，
 * 与后端 {@code app.dev.ops-token} 配置项保持一致。prod 环境应留空.</p>
 * @returns {string} 运维 Token（prod 可能为空字符串）
 */
export function getDevOpsToken() {
  return import.meta.env.VITE_DEV_OPS_TOKEN || ''
}

const request = axios.create({
  baseURL: API_CONFIG.baseURL,
  timeout: API_CONFIG.timeout,
  withCredentials: API_CONFIG.withCredentials,
  headers: {
    'Content-Type': 'application/json'
  }
})

const pendingRequests = new Map()

function generateRequestKey(config) {
  const { method, url, params, data } = config
  return `${method}-${url}-${JSON.stringify(params)}-${JSON.stringify(data)}`
}

function removePendingRequest(config) {
  const requestKey = generateRequestKey(config)
  if (pendingRequests.has(requestKey)) {
    const cancel = pendingRequests.get(requestKey)
    cancel('Duplicate request cancelled')
    pendingRequests.delete(requestKey)
  }
}

let isRedirecting = false

request.interceptors.request.use(
  config => {
    config.metadata = { startTime: new Date() }

    // 注入 JWT Bearer 头（Phase 4：完全替代 cookie session）
    const token = localStorage.getItem('token')
    if (token && !config.headers.Authorization) {
      config.headers.Authorization = `Bearer ${token}`
    }

    return config
  },
  error => {
    console.error('请求配置错误:', error)
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const endTime = new Date()
    const duration = endTime - response.config.metadata.startTime
    if (duration > 3000) {
      console.warn(`慢请求警告: ${response.config.url} 耗时 ${duration}ms`)
    }

    const res = response.data

    if (res.success === false) {
      handleBusinessError(res, response.config)
      return Promise.reject(new Error(res.message || '请求失败'))
    }

    return res
  },
  error => {
    if (error.config) {
      removePendingRequest(error.config)
    }

    handleNetworkError(error)
    return Promise.reject(error)
  }
)

function handleBusinessError(res, config) {
  if (!res || typeof res !== 'object') {
    console.error('无效的响应格式:', res)
    ElMessage.error('请求处理失败，请稍后重试')
    return
  }

  const { code, message } = res
  const requestUrl = config?.url || ''

  switch (code) {
    case 400:
      if (requestUrl.includes('/login') || requestUrl.includes('/register')) {
        console.warn('登录/注册错误:', message)
      } else {
        ElMessage.error(message || '请求参数错误')
      }
      break

    case 401:
      if (!isRedirecting) {
        isRedirecting = true
        ElMessageBox.confirm(
          '登录状态已过期，请重新登录',
          '提示',
          {
            confirmButtonText: '重新登录',
            cancelButtonText: '取消',
            type: 'warning'
          }
        ).then(() => {
          localStorage.removeItem('user')
          localStorage.removeItem('token')
          router.push('/login')
        }).catch(() => {}).finally(() => {
          isRedirecting = false
        })
      }
      break

    case 403:
      ElMessage.error('无权访问此资源')
      break

    case 404:
      ElMessage.error(message || '请求的资源不存在')
      break

    case 409:
      ElMessage.error(message || '请求冲突，请稍后重试')
      break

    case 500:
      ElMessage.error('服务器错误，请稍后重试')
      break

    default:
      ElMessage.error(message || '请求失败')
  }
}

function handleNetworkError(error) {
  let message = '网络错误，请检查网络连接'

  if (error.code === 'ECONNABORTED') {
    message = '请求超时，请稍后重试'
  } else if (error.message === 'Network Error') {
    message = '网络连接失败，请检查网络'
  } else if (error.response) {
    const status = error.response.status
    const data = error.response.data
    switch (status) {
      case 400:
        message = (data && data.message) ? data.message : '请求参数错误'
        break
      case 401:
        message = '登录状态已过期，请重新登录'
        if (!isRedirecting) {
          isRedirecting = true
          ElMessageBox.confirm(
            '登录状态已过期，请重新登录',
            '提示',
            {
              confirmButtonText: '重新登录',
              cancelButtonText: '取消',
              type: 'warning'
            }
          ).then(() => {
            localStorage.removeItem('user')
            localStorage.removeItem('token')
            router.push('/login')
          }).catch(() => {}).finally(() => {
            isRedirecting = false
          })
        }
        return
      case 403:
        message = '无权访问'
        break
      case 404:
        message = '请求的资源不存在'
        break
      case 500:
        message = '服务器错误'
        break
      case 502:
        message = '网关错误'
        break
      case 503:
        message = '服务不可用'
        break
      case 504:
        message = '网关超时'
        break
      default:
        message = `请求失败 (${status})`
    }
  }

  ElMessage.error(message)
  console.error('请求错误:', error)
}

function getCookie(name) {
  const value = `; ${document.cookie}`
  const parts = value.split(`; ${name}=`)
  if (parts.length === 2) return parts.pop().split(';').shift()
  return null
}

export const get = (url, params = {}, config = {}) => {
  return request.get(url, { params, ...config })
}

export const post = (url, data = {}, config = {}) => {
  return request.post(url, data, config)
}

export const put = (url, data = {}, config = {}) => {
  return request.put(url, data, config)
}

export const del = (url, params = {}, config = {}) => {
  return request.delete(url, { params, ...config })
}

export default request
