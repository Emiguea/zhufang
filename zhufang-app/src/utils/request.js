import axios from 'axios'
import { Toast } from 'vant'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else if (res.code === 401) {
      Toast('登录已过期，请重新登录')
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      return Promise.reject(new Error(res.message || 'Error'))
    } else {
      Toast(res.message || '请求失败')
      return Promise.reject(new Error(res.message || 'Error'))
    }
  },
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          Toast('登录已过期，请重新登录')
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          router.push('/login')
          break
        case 403:
          Toast('没有权限访问')
          break
        case 404:
          Toast('请求的资源不存在')
          break
        case 500:
          Toast('服务器内部错误')
          break
        default:
          Toast(error.response.data.message || '网络错误')
      }
    } else {
      Toast('网络连接失败，请检查网络')
    }
    return Promise.reject(error)
  }
)

export default request