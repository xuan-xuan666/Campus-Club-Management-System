import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { useUserStore } from '../stores/user'

const TOKEN_KEY = 'campus_token'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器：自动带上 token
request.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

function isLoginRequest(url = '') {
  return url.includes('/auth/login')
}

/**
 * 响应拦截器。
 * 后端约定：HTTP 状态码恒为 200，业务结果看 body.code。
 * 所以这里只需要判 code，成功时直接把 data 抛给业务代码。
 */
request.interceptors.response.use(
  (response) => {
    const body = response.data || {}

    if (body.code === 200) {
      return body.data
    }

    // 登录接口的 401 是"用户名或密码错误"，不能当成登录过期去跳转
    if (body.code === 401 && !isLoginRequest(response.config?.url)) {
      useUserStore().logout()
      ElMessage.error(body.message || '登录已过期，请重新登录')
      const current = router.currentRoute.value
      if (current.name !== 'login') {
        router.replace({ name: 'login', query: { redirect: current.fullPath } })
      }
      return Promise.reject(new Error(body.message || '未登录'))
    }

    ElMessage.error(body.message || '请求失败')
    return Promise.reject(new Error(body.message || '请求失败'))
  },
  (error) => {
    const message = error?.response
      ? `请求失败（HTTP ${error.response.status}）`
      : '网络异常，请检查后端服务是否已启动'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
