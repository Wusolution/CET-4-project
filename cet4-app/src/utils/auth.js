const TOKEN_KEY = 'cet4_token'
const USER_KEY = 'cet4_user'

export function getToken() {
  return uni.getStorageSync(TOKEN_KEY) || ''
}

export function getUser() {
  return uni.getStorageSync(USER_KEY) || null
}

/** 登录/注册成功后保存登录态 */
export function setAuth(payload) {
  uni.setStorageSync(TOKEN_KEY, payload.token)
  uni.setStorageSync(USER_KEY, {
    userId: payload.userId,
    username: payload.username,
    dailyTarget: payload.dailyTarget
  })
}

/** 更新本地缓存的每日目标等字段 */
export function patchUser(partial) {
  const user = getUser() || {}
  uni.setStorageSync(USER_KEY, { ...user, ...partial })
}

export function clearAuth() {
  uni.removeStorageSync(TOKEN_KEY)
  uni.removeStorageSync(USER_KEY)
}

export function isLogin() {
  return !!getToken()
}
