/**
 * 本地偏好设置（发音口音、是否自动发音）
 */
const ACCENT_KEY = 'cet4_accent' // 'us' 美音 | 'uk' 英音
const AUTOPLAY_KEY = 'cet4_auto_play'

/** 当前发音口音，默认美音 */
export function getAccent() {
  return uni.getStorageSync(ACCENT_KEY) === 'uk' ? 'uk' : 'us'
}

export function setAccent(accent) {
  uni.setStorageSync(ACCENT_KEY, accent === 'uk' ? 'uk' : 'us')
}

/** 有道接口参数：1=美音 2=英音 */
export function getAccentType() {
  return getAccent() === 'uk' ? 2 : 1
}

/** 学习页是否自动发音，默认开启 */
export function getAutoPlay() {
  const v = uni.getStorageSync(AUTOPLAY_KEY)
  return v === '' ? true : !!v
}

export function setAutoPlay(on) {
  uni.setStorageSync(AUTOPLAY_KEY, !!on)
}
