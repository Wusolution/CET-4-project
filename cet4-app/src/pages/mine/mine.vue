<template>
  <view class="page">
    <!-- 用户信息 -->
    <view class="card user-card">
      <view class="avatar">{{ avatarText }}</view>
      <view class="user-info">
        <view class="name">{{ username || '同学' }}，加油！</view>
        <view class="sub">已学 {{ stats.studied || 0 }} 个词，坚持就是胜利</view>
      </view>
    </view>

    <!-- 学习数据 -->
    <view class="card stats-card">
      <view class="stats-grid">
        <view class="stat">
          <view class="num">{{ stats.totalWords || 0 }}</view>
          <view class="label">词库总数</view>
        </view>
        <view class="stat">
          <view class="num primary">{{ stats.studied || 0 }}</view>
          <view class="label">累计已学</view>
        </view>
        <view class="stat">
          <view class="num green">{{ stats.today || 0 }}</view>
          <view class="label">今日学习</view>
        </view>
        <view class="stat">
          <view class="num orange">{{ stats.due || 0 }}</view>
          <view class="label">待复习</view>
        </view>
        <view class="stat">
          <view class="num yellow">{{ stats.favorites || 0 }}</view>
          <view class="label">生词本</view>
        </view>
        <view class="stat">
          <view class="num">{{ stats.progress || 0 }}%</view>
          <view class="label">总进度</view>
        </view>
      </view>

      <view class="progress-row">
        <view class="progress-bg">
          <view class="progress-fill" :style="{ width: (stats.progress || 0) + '%' }" />
        </view>
      </view>
    </view>

    <!-- 每日目标设置 -->
    <view class="card setting-card">
      <view class="setting-label">每日新词目标</view>
      <view class="stepper">
        <view class="step-btn" :class="{ disabled: target <= 5 }" @tap="changeTarget(-5)">−</view>
        <view class="target-num">{{ target }}</view>
        <view class="step-btn" :class="{ disabled: target >= 100 }" @tap="changeTarget(5)">＋</view>
      </view>
      <view class="setting-tip">按「＋/−」自动保存（5-100 个）</view>
    </view>

    <!-- 发音设置 -->
    <view class="card setting-card">
      <view class="setting-label">发音设置</view>
      <view class="setting-row">
        <text class="row-label">发音偏好</text>
        <view class="pills">
          <view class="pill" :class="{ on: accent === 'us' }" @tap="pickAccent('us')">美音</view>
          <view class="pill" :class="{ on: accent === 'uk' }" @tap="pickAccent('uk')">英音</view>
        </view>
      </view>
      <view class="setting-row">
        <text class="row-label">学习页自动发音</text>
        <switch class="small-switch" :checked="autoPlay" color="#4A7CF7" @change="onAutoPlayChange" />
      </view>
      <view class="setting-tip">发音来自在线词典，需保持联网</view>
    </view>

    <!-- 关于 -->
    <view class="card about-card">
      <view class="about-row">
        <text>词库</text>
        <view class="pills">
          <view class="pill" :class="{ on: book === 'CET4' }" @tap="pickBook('CET4')">CET-4</view>
          <view class="pill" :class="{ on: book === 'CET6' }" @tap="pickBook('CET6')">CET-6</view>
        </view>
      </view>
      <view class="about-row"><text>数据保存</text><text class="about-val">用户名 + 密码登录，学习记录存服务器</text></view>
    </view>

    <button class="btn logout" @tap="logout">退出登录</button>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api } from '../../api/index'
import { isLogin, getUser, patchUser, clearAuth } from '../../utils/auth'
import { getAccent, setAccent, getAutoPlay, setAutoPlay, getBook, setBook } from '../../common/settings'

const stats = ref({})
const target = ref(15)
const username = ref('')
const accent = ref('us')
const autoPlay = ref(true)
const book = ref('CET4')

const avatarText = computed(() => (username.value || '同').slice(0, 1).toUpperCase())

onShow(() => {
  if (!isLogin()) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  const user = getUser()
  username.value = user?.username || ''
  target.value = user?.dailyTarget || 15
  accent.value = getAccent()
  autoPlay.value = getAutoPlay()
  book.value = getBook()
  loadStats()
})

async function loadStats() {
  try {
    const data = await api.getStats(book.value)
    stats.value = data
    if (data.dailyTarget) {
      target.value = data.dailyTarget
      patchUser({ dailyTarget: data.dailyTarget })
    }
  } catch (e) {
    // 已提示
  }
}

async function changeTarget(delta) {
  const next = Math.min(100, Math.max(5, target.value + delta))
  if (next === target.value) return
  target.value = next
  try {
    await api.setDailyTarget(next)
    patchUser({ dailyTarget: next })
    uni.showToast({ title: `每日新词已设为 ${next}`, icon: 'none' })
  } catch (e) {
    // 已提示
  }
}

function pickAccent(v) {
  accent.value = v
  setAccent(v)
  uni.showToast({ title: v === 'uk' ? '已切换为英音' : '已切换为美音', icon: 'none' })
}

function pickBook(v) {
  if (v === book.value) return
  book.value = v
  setBook(v)
  loadStats()
  uni.showToast({ title: v === 'CET6' ? '已切换到 CET-6 词书' : '已切换到 CET-4 词书', icon: 'none' })
}

function onAutoPlayChange(e) {
  autoPlay.value = e.detail.value
  setAutoPlay(e.detail.value)
}

function logout() {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出当前账号吗？',
    success(res) {
      if (res.confirm) {
        clearAuth()
        uni.reLaunch({ url: '/pages/login/login' })
      }
    }
  })
}
</script>

<style scoped>
.page {
  padding: 24rpx 32rpx 60rpx;
}

.user-card {
  display: flex;
  align-items: center;
  padding: 36rpx;
  margin-bottom: 24rpx;
  background: linear-gradient(135deg, #6a9bff, #4a7cf7);
  box-shadow: none;
}

.avatar {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
  font-size: 44rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}

.user-info .name {
  color: #fff;
  font-size: 36rpx;
  font-weight: 700;
}

.user-info .sub {
  color: rgba(255, 255, 255, 0.85);
  font-size: 24rpx;
  margin-top: 6rpx;
}

.stats-card {
  padding: 32rpx 20rpx 28rpx;
  margin-bottom: 24rpx;
}

.stats-grid {
  display: flex;
  flex-wrap: wrap;
}

.stat {
  width: 33.33%;
  text-align: center;
  margin-bottom: 28rpx;
}

.stat .num {
  font-size: 40rpx;
  font-weight: 700;
  color: #1f2a44;
}

.stat .num.primary {
  color: #4a7cf7;
}

.stat .num.green {
  color: #2bb673;
}

.stat .num.orange {
  color: #ff9f43;
}

.stat .num.yellow {
  color: #ffb020;
}

.stat .label {
  font-size: 24rpx;
  color: #8a919c;
  margin-top: 4rpx;
}

.progress-row {
  padding: 0 10rpx;
}

.progress-bg {
  height: 14rpx;
  background: #e6ecf9;
  border-radius: 999rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 999rpx;
  background: linear-gradient(90deg, #6a9bff, #4a7cf7);
}

.setting-card {
  padding: 32rpx;
  margin-bottom: 24rpx;
}

.setting-label {
  font-size: 30rpx;
  font-weight: 600;
  margin-bottom: 24rpx;
}

.stepper {
  display: flex;
  align-items: center;
  justify-content: center;
}

.step-btn {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: #eef2ff;
  color: #4a7cf7;
  font-size: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.step-btn.disabled {
  opacity: 0.35;
}

.target-num {
  min-width: 160rpx;
  text-align: center;
  font-size: 64rpx;
  font-weight: 700;
  color: #4a7cf7;
}

.setting-tip {
  margin-top: 16rpx;
  text-align: center;
  color: #b8bec7;
  font-size: 24rpx;
}

.setting-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14rpx 0;
}

.row-label {
  font-size: 28rpx;
  color: #333a4d;
}

.pills {
  display: flex;
}

.pill {
  padding: 8rpx 36rpx;
  margin-left: 20rpx;
  font-size: 26rpx;
  border-radius: 999rpx;
  background: #f2f4f9;
  color: #5b6472;
}

.pill.on {
  background: #4a7cf7;
  color: #ffffff;
}

.small-switch {
  transform: scale(0.7);
  transform-origin: right center;
}

.about-card {
  padding: 8rpx 32rpx;
  margin-bottom: 40rpx;
}

.about-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  font-size: 28rpx;
  color: #5b6472;
  border-bottom: 2rpx solid #f5f7fb;
}

.about-row:last-child {
  border-bottom: none;
}

.about-val {
  color: #b8bec7;
  font-size: 24rpx;
  max-width: 420rpx;
  text-align: right;
}

.logout {
  height: 92rpx;
  line-height: 92rpx;
  background: #fff;
  color: #ff5b5b;
  font-size: 30rpx;
  border-radius: 24rpx;
}

.logout::after {
  border: none;
}
</style>
