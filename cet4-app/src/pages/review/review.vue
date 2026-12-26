<template>
  <view class="page">
    <view class="tip-card card">
      <text>💡 复习列表：之前点「不认识」的单词，点开释义回忆后点「已掌握」移出列表。</text>
    </view>

    <view v-if="loading" class="empty-tip"><text class="icon">📚</text>加载中…</view>

    <view v-else-if="!list.length" class="empty-tip">
      <text class="icon">🎉</text>
      太棒了，暂时没有要复习的单词
    </view>

    <view v-else class="word-list">
      <view v-for="w in list" :key="w.id" class="card word-item">
        <view class="item-top" @tap="toggleReveal(w.id)">
          <view class="word-line">
            <text class="word">{{ w.word }}</text>
            <text v-if="w.phonetic" class="phonetic">/{{ w.phonetic }}/</text>
          </view>
          <view class="speaker" @tap.stop="speak(w)">🔊</view>
          <text class="reveal">{{ revealMap[w.id] ? '收起 ▲' : '查看释义 ▼' }}</text>
        </view>

        <view v-if="revealMap[w.id]" class="meaning">{{ w.meaning }}</view>

        <view class="item-actions">
          <button
            class="btn star-btn"
            :class="w.favorite ? 'star-on' : 'star-off'"
            @tap="toggleFavorite(w)"
          >{{ w.favorite ? '★ 已在生词本' : '☆ 加入生词本' }}</button>
          <button class="btn btn-primary know-btn" @tap="markKnown(w)">✓ 已掌握</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api } from '../../api/index'
import { isLogin } from '../../utils/auth'
import { playWord } from '../../utils/speech'

const loading = ref(false)
const list = ref([])
const revealMap = ref({})

onShow(() => {
  if (!isLogin()) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  load()
})

async function load() {
  loading.value = true
  try {
    list.value = (await api.getReview()).map(w => ({ ...w, favorite: false }))
  } catch (e) {
    // 已提示
  } finally {
    loading.value = false
  }
}

function toggleReveal(id) {
  revealMap.value = { ...revealMap.value, [id]: !revealMap.value[id] }
}

function speak(w) {
  playWord(w.word)
}

async function toggleFavorite(w) {
  const favorite = !w.favorite
  try {
    await api.setFavorite({ wordId: w.id, favorite })
    w.favorite = favorite
    uni.showToast({ title: favorite ? '已加入生词本' : '已取消收藏', icon: 'none' })
  } catch (e) {
    // 已提示
  }
}

async function markKnown(w) {
  try {
    await api.answer({ wordId: w.id, recognized: true })
    list.value = list.value.filter(item => item.id !== w.id)
    uni.showToast({ title: '已掌握，继续加油！', icon: 'none' })
  } catch (e) {
    // 已提示
  }
}
</script>

<style scoped>
.page {
  padding: 24rpx 32rpx 60rpx;
}

.tip-card {
  padding: 20rpx 28rpx;
  font-size: 26rpx;
  color: #8a919c;
  margin-bottom: 24rpx;
  background: #eef3ff;
  box-shadow: none;
}

.word-list .word-item {
  padding: 28rpx;
  margin-bottom: 24rpx;
}

.item-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.speaker {
  font-size: 34rpx;
  padding: 4rpx 16rpx;
  color: #4a7cf7;
}

.word-line {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
}

.word {
  font-size: 40rpx;
  font-weight: 700;
  color: #1f2a44;
}

.phonetic {
  margin-left: 16rpx;
  color: #8a919c;
  font-size: 26rpx;
}

.reveal {
  color: #4a7cf7;
  font-size: 24rpx;
  padding: 8rpx 0 8rpx 20rpx;
}

.meaning {
  margin-top: 20rpx;
  padding: 20rpx;
  background: #f5f7fb;
  border-radius: 12rpx;
  color: #333a4d;
  font-size: 30rpx;
  line-height: 1.7;
}

.item-actions {
  display: flex;
  margin-top: 24rpx;
}

.star-btn {
  flex: 1.1;
  height: 76rpx;
  line-height: 76rpx;
  font-size: 26rpx;
  margin-right: 20rpx;
}

.star-btn::after,
.know-btn::after {
  border: none;
}

.star-on {
  background: #fff7e0;
  color: #ff9f43;
}

.star-off {
  background: #f2f4f9;
  color: #5b6472;
}

.know-btn {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  font-size: 28rpx;
}
</style>
