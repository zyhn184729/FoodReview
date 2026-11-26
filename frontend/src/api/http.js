import axios from 'axios'
import { ElMessage } from 'element-plus'

const USER_TOKEN_KEY = 'ct_token'
const USER_INFO_KEY = 'ct_user'
const ADMIN_TOKEN_KEY = 'ct_admin_token'
const ADMIN_INFO_KEY = 'ct_admin_user'

function readStorage(key) {
  try {
    return localStorage.getItem(key)
  } catch {
    return null
  }
}

function clearUserSession() {
  localStorage.removeItem(USER_TOKEN_KEY)
  localStorage.removeItem(USER_INFO_KEY)
}

function clearAdminSession() {
  localStorage.removeItem(ADMIN_TOKEN_KEY)
  localStorage.removeItem(ADMIN_INFO_KEY)
}

function createClient({ tokenKey, admin = false }) {
  const instance = axios.create({
    baseURL: '/api',
    timeout: 20000
  })

  instance.interceptors.request.use((config) => {
    const token = readStorage(tokenKey)
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  })

  instance.interceptors.response.use(
    (response) => {
      if (response.config.responseType === 'blob') {
        return response.data
      }
      const body = response.data
      if (body && typeof body.code === 'number') {
        if (body.code !== 0) {
          return Promise.reject(new Error(body.message || '请求失败'))
        }
        return body.data
      }
      return body
    },
    (error) => {
      const status = error.response?.status
      const url = error.config?.url || ''
      const isLoginRequest = url.includes('/auth/login')
      let message = error.response?.data?.message || error.message || '网络连接失败'

      if (status === 401 && !isLoginRequest) {
        if (admin) {
          clearAdminSession()
          if (!location.hash.startsWith('#/admin/login')) {
            location.hash = '#/admin/login'
          }
        } else {
          clearUserSession()
          if (!location.hash.startsWith('#/login')) {
            const current = location.hash.replace(/^#/, '') || '/'
            location.hash = `#/login?redirect=${encodeURIComponent(current)}`
          }
        }
        message = '登录状态已失效，请重新登录'
      } else if (status === 403) {
        message = error.response?.data?.message || '没有权限执行此操作'
      } else if (status === 500) {
        message = '服务器开小差了，请稍后再试'
      }

      if (!error.config?.silent && (!isLoginRequest || status !== 401)) {
        ElMessage.error(message)
      }
      return Promise.reject(new Error(message))
    }
  )

  return instance
}

export const http = createClient({ tokenKey: USER_TOKEN_KEY })
export const adminHttp = createClient({ tokenKey: ADMIN_TOKEN_KEY, admin: true })

export async function downloadExcel(path, filename) {
  const blob = await adminHttp.get(path, { responseType: 'blob' })
  const url = URL.createObjectURL(new Blob([blob], {
    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
  }))
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}

export { USER_TOKEN_KEY, USER_INFO_KEY, ADMIN_TOKEN_KEY, ADMIN_INFO_KEY }
