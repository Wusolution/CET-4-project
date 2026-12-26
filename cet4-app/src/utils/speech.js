/**
 * 单词发音（在线 TTS 发音）
 *
 * 发音源按顺序尝试，失败自动切换下一个：
 *   1. 有道词典: https://dict.youdao.com/dictvoice?audio=word&type=1|2  (1美音 2英音)
 *   2. 百度翻译: https://fanyi.baidu.com/gettts?lan=en&text=word&spd=3&source=web
 *
 * 注意：
 * - 微信开发者工具调试需勾选「不校验合法域名」；
 * - 正式发布需在小程序后台把用到的域名加入 downloadFile 合法域名，
 *   或改用「微信同声传译」插件 / 自托管音频文件。
 */
import { getAccentType } from '../common/settings'

let ctx = null
const state = {
  token: 0,   // 每次播放自增，避免旧请求的报错打断新单词
  urls: [],   // 待尝试的发音地址
  attempt: 0  // 已尝试到第几个
}

function getCtx() {
  if (ctx) return ctx
  try {
    ctx = uni.createInnerAudioContext()
    if (!ctx) return null
    // iOS 静音键下也允许出声
    try { ctx.obeyMuteSwitch = false } catch (e) { /* 部分平台不支持 */ }
    ctx.onError(() => play(state.token))
  } catch (e) {
    ctx = null
  }
  return ctx
}

function play(token) {
  const c = getCtx()
  if (!c) {
    uni.showToast({ title: '当前环境不支持发音', icon: 'none' })
    return
  }
  // 若期间用户又点了别的单词，则忽略这次回调
  if (token !== state.token) return
  if (state.attempt >= state.urls.length) {
    uni.showToast({ title: '发音加载失败，请检查网络', icon: 'none' })
    return
  }
  try { c.stop() } catch (e) { /* ignore */ }
  c.src = state.urls[state.attempt]
  state.attempt++
  c.play()
}

/**
 * 播放一个单词的发音
 * @param {string} word 单词
 */
export function playWord(word) {
  if (!word) return
  const type = getAccentType() // 1美音 2英音
  const w = encodeURIComponent(word)
  state.urls = [
    `https://dict.youdao.com/dictvoice?audio=${w}&type=${type}`,
    `https://fanyi.baidu.com/gettts?lan=en&text=${w}&spd=3&source=web`
  ]
  state.attempt = 0
  state.token++
  play(state.token)
}

/** 停止当前发音 */
export function stopSpeak() {
  if (ctx) {
    try { ctx.stop() } catch (e) { /* ignore */ }
  }
}
