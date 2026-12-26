import { BASE_URL, TIMEOUT } from '../common/config'
import { getToken, clearAuth } from './auth'

/**
 * uni.request 的 Promise 封装：
 * - 自动拼接 BASE_URL、附带 X-Token
 * - 后端统一返回 { code, message, data }，code===0 视为成功并 resolve(data)
 * - 401 自动清除登录态并跳回登录页
 */
export function request(options) {
  return new Promise((resolve, reject) => {
    const token = getToken()
    uni.request({
      url: /^https?:\/\//.test(options.url || '') ? options.url : BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data,
      timeout: TIMEOUT,
      header: {
        'Content-Type': 'application/json',
        ...(token ? { 'X-Token': token } : {}),
        ...(options.header || {})
      },
      success(res) {
        // 未登录 / token 过期
        if (res.statusCode === 401) {
          clearAuth()
          uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          setTimeout(() => {
            uni.reLaunch({ url: '/pages/login/login' })
          }, 800)
          reject(res.data)
          return
        }
        const body = res.data || {}
        if (body.code === 0) {
          resolve(body.data)
        } else {
          uni.showToast({ title: body.message || '请求失败', icon: 'none' })
          reject(body)
        }
      },
      fail(err) {
        uni.showToast({ title: '网络错误，请确认后端服务已启动', icon: 'none' })
        reject(err)
      }
    })
  })
}

export default {
  get(url, data) {
    return request({ url, method: 'GET', data })
  },
  post(url, data) {
    return request({ url, method: 'POST', data })
  },
  put(url, data) {
    return request({ url, method: 'PUT', data })
  }
}
