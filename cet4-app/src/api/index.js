import req from '../utils/request'

export const api = {
  // ---- 认证 ----
  login(data) {
    return req.post('/api/auth/login', data)
  },
  register(data) {
    return req.post('/api/auth/register', data)
  },

  // ---- 学习 ----
  /** 今日计划：{ reviewWords, newWords }，book 可选 CET4/CET6 */
  getPlan(book) {
    return req.get('/api/study/plan', { book })
  },
  /** 作答 { wordId, recognized } */
  answer(data) {
    return req.post('/api/study/result', data)
  },
  /** 待复习词列表 */
  getReview() {
    return req.get('/api/study/review')
  },
  /** 收藏列表 */
  getFavorites() {
    return req.get('/api/study/favorites')
  },
  /** 收藏/取消收藏 { wordId, favorite } */
  setFavorite(data) {
    return req.post('/api/study/favorite', data)
  },
  /** 学习统计，book 可选 CET4/CET6 */
  getStats(book) {
    return req.get('/api/study/stats', { book })
  },
  /** 修改每日新词目标 */
  setDailyTarget(target) {
    return req.put('/api/user/daily-target', { target })
  },

  // ---- AI ----
  /** AI 问答 { message, history: [{role, content}] } -> { reply } */
  aiChat(data) {
    return req.post('/api/ai/chat', data)
  }
}
