<template>
  <view class="page">
    <!-- 顶部：日期 + 计划摘要 -->
    <view class="head">
      <view class="head-left">
        <view class="date">{{ todayText }}</view>
        <view class="summary">本组共 {{ total }} 词 · 新词 {{ newCount }} · 复习 {{ reviewCount }}</view>
      </view>
    </view>

    <!-- 加载中 -->
    <view v-if="loading" class="empty-tip">
      <text class="icon">📖</text>
      正在准备今日单词…
    </view>

    <!-- 学习卡片 -->
    <view v-else-if="!finished && current" class="study">
      <view class="progress-row">
        <view class="progress-bg">
          <view class="progress-fill" :style="{ width: progressPercent + '%' }" />
        </view>
        <text class="progress-text">{{ index + 1 }}/{{ total }}</text>
      </view>

      <view class="card word-card" @tap="revealed = !revealed">
        <view class="card-top">
          <text class="kind" :class="current.kind === 'review' ? 'kind-review' : 'kind-new'">
            {{ current.kind === 'review' ? '复 习' : '新 词' }}
          </text>
          <text
            class="star"
            :class="{ starred: current.favorite }"
            @tap.stop="toggleFavorite"
          >{{ current.favorite ? '★' : '☆' }}</text>
        </view>

        <view class="word">{{ current.word }}</view>
        <view class="phonetic" v-if="current.phonetic">/{{ current.phonetic }}/</view>
        <view class="sound-btn" @tap.stop="speakCurrent">🔊 发音</view>

        <view class="divider" />

        <view class="meaning-wrap">
          <text v-if="revealed" class="meaning">{{ current.meaning }}</text>
          <text v-else class="meaning-hint">🤔 先回忆一下，点卡片看释义</text>
        </view>
      </view>

      <view class="actions">
        <button class="btn btn-danger act act-unknown" :disabled="busy" @tap="answer(false)">不认识</button>
        <button class="btn btn-primary act act-known" :disabled="busy" @tap="answer(true)">认识</button>
      </view>
      <view class="hint">判断标准：看到单词能立刻说出大致含义即可点「认识」</view>
    </view>

    <!-- 完成总结 -->
    <view v-else-if="finished" class="summary card">
      <view class="emoji">🎉</view>
      <view class="title">本组完成！</view>
      <view class="line">共学习 {{ total }} 个单词</view>
      <view class="line">认识 {{ knownCount }} 个 · 不认识 {{ unknownCount }} 个</view>
      <view class="line sub">不认识的词会进入「复习」和生词提醒</view>
      <view class="summary-btns">
        <button class="btn btn-ghost sbtn" @tap="loadPlan">再学一组</button>
        <button class="btn btn-primary sbtn" @tap="goReview">去复习</button>
      </view>
    </view>

    <!-- 今日无任务 -->
    <view v-else class="empty-tip">
      <text class="icon">☀️</text>
      今日任务已完成，去复习或休息一下吧
      <view class="reload" @tap="loadPlan">↻ 刷新任务</view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api } from '../../api/index'
import { isLogin } from '../../utils/auth'
import { playWord } from '../../utils/speech'
import { getAutoPlay, getBook } from '../../common/settings'

const loading = ref(false)
const queue = ref([]) // [{...word, kind: 'review'|'new', favorite}]
let loadedBook = null // 记录拉取计划时使用的词书，切换后自动重载
const index = ref(0)
const revealed = ref(false)
const busy = ref(false)
const finished = ref(false)
const knownCount = ref(0)
const unknownCount = ref(0)

const current = computed(() => queue.value[index.value])
const total = computed(() => queue.value.length)
const newCount = computed(() => queue.value.filter(w => w.kind === 'new').length)
const reviewCount = computed(() => queue.value.filter(w => w.kind === 'review').length)
const progressPercent = computed(() =>
  total.value ? Math.round((index.value / total.value) * 100) : 0
)

const week = ['日', '一', '二', '三', '四', '五', '六']
const now = new Date()
const todayText = `${now.getMonth() + 1}月${now.getDate()}日 星期${week[now.getDay()]}`

// 切换到下一个单词时，若开启“自动发音”则自动朗读
watch(
  () => current.value?.id,
  (id) => {
    if (id && current.value && getAutoPlay()) {
      playWord(current.value.word)
    }
  }
)

function speakCurrent() {
  if (current.value) {
    playWord(current.value.word)
  }
}

onShow(() => {
  if (!isLogin()) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  // 词书切换后重新拉取计划
  if (loadedBook && loadedBook !== getBook()) {
    loadPlan()
    return
  }
  // 没在学且没学完时拉取计划
  if (!queue.value.length && !finished.value && !loading.value) {
    loadPlan()
  }
})

async function loadPlan() {
  loading.value = true
  try {
    loadedBook = getBook()
    const plan = await api.getPlan(loadedBook)
    queue.value = [
      ...plan.reviewWords.map(w => ({ ...w, kind: 'review', favorite: false })),
      ...plan.newWords.map(w => ({ ...w, kind: 'new', favorite: false }))
    ]
    index.value = 0
    revealed.value = false
    finished.value = false
    knownCount.value = 0
    unknownCount.value = 0
    // 队列为空时走“今日无任务”的空状态分支
  } catch (e) {
    // 已提示
  } finally {
    loading.value = false
  }
}

async function answer(recognized) {
  if (busy.value || !current.value) return
  busy.value = true
  const word = current.value
  try {
    await api.answer({ wordId: word.id, recognized })
    recognized ? knownCount.value++ : unknownCount.value++
    index.value++
    revealed.value = false
    if (index.value >= queue.value.length) {
      finished.value = true
    }
  } catch (e) {
    // 已提示
  } finally {
    busy.value = false
  }
}

async function toggleFavorite() {
  const word = current.value
  const favorite = !word.favorite
  try {
    await api.setFavorite({ wordId: word.id, favorite })
    word.favorite = favorite
    uni.showToast({
      title: favorite ? '已加入生词本' : '已取消收藏',
      icon: 'none',
      duration: 800
    })
  } catch (e) {
    // 已提示
  }
}

function goReview() {
  uni.switchTab({ url: '/pages/review/review' })
}
</script>

<style scoped>
.page {
  padding: 24rpx 32rpx 60rpx;
}

.head {
  padding: 8rpx 8rpx 24rpx;
}

.date {
  font-size: 40rpx;
  font-weight: 700;
}

.summary {
  margin-top: 8rpx;
  color: #8a919c;
  font-size: 26rpx;
}

.progress-row {
  display: flex;
  align-items: center;
  margin-bottom: 28rpx;
}

.progress-bg {
  flex: 1;
  height: 12rpx;
  background: #e6ecf9;
  border-radius: 999rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 999rpx;
  background: linear-gradient(90deg, #6a9bff, #4a7cf7);
  transition: width 0.3s;
}

.progress-text {
  margin-left: 20rpx;
  color: #4a7cf7;
  font-size: 26rpx;
  font-weight: 600;
}

.word-card {
  padding: 48rpx 40rpx;
  min-height: 420rpx;
  box-sizing: border-box;
  text-align: center;
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.kind {
  font-size: 22rpx;
  padding: 4rpx 20rpx;
  border-radius: 999rpx;
}

.kind-review {
  background: #fff3e0;
  color: #ff9f43;
}

.kind-new {
  background: #e8f6ee;
  color: #2bb673;
}

.star {
  font-size: 44rpx;
  color: #c3c9d4;
  padding: 0 10rpx;
}

.star.starred {
  color: #ffb020;
}

.word {
  margin-top: 56rpx;
  font-size: 84rpx;
  font-weight: 700;
  letter-spacing: 2rpx;
  color: #1f2a44;
}

.phonetic {
  margin-top: 8rpx;
  color: #8a919c;
  font-size: 30rpx;
}

.sound-btn {
  display: inline-flex;
  align-items: center;
  margin-top: 20rpx;
  padding: 8rpx 32rpx;
  font-size: 28rpx;
  color: #4a7cf7;
  background: #eef2ff;
  border-radius: 999rpx;
}

.divider {
  height: 2rpx;
  background: #f0f2f7;
  margin: 36rpx 0 28rpx;
}

.meaning-wrap {
  min-height: 120rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.meaning {
  font-size: 36rpx;
  color: #333a4d;
  line-height: 1.7;
}

.meaning-hint {
  color: #b8bec7;
  font-size: 28rpx;
}

.actions {
  display: flex;
  margin-top: 36rpx;
}

.act {
  flex: 1;
  height: 96rpx;
  line-height: 96rpx;
  font-size: 34rpx;
  font-weight: 600;
}

.act-unknown {
  margin-right: 24rpx;
}

.act::after {
  border: none;
}

.hint {
  margin-top: 20rpx;
  text-align: center;
  color: #b8bec7;
  font-size: 24rpx;
}

/* 完成卡片 */
.summary {
  margin-top: 60rpx;
  padding: 60rpx 40rpx;
  text-align: center;
}

.emoji {
  font-size: 90rpx;
}

.title {
  font-size: 40rpx;
  font-weight: 700;
  margin: 20rpx 0 24rpx;
}

.line {
  color: #5b6472;
  font-size: 28rpx;
  margin-bottom: 8rpx;
}

.line.sub {
  color: #b8bec7;
  font-size: 24rpx;
  margin-top: 12rpx;
}

.summary-btns {
  display: flex;
  margin-top: 44rpx;
}

.sbtn {
  flex: 1;
  height: 88rpx;
  line-height: 88rpx;
  margin: 0 12rpx;
  font-size: 30rpx;
}

.sbtn::after {
  border: none;
}

.reload {
  margin-top: 40rpx;
  color: #4a7cf7;
  font-size: 28rpx;
}
</style>
