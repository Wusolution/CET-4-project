<template>
  <view class="page">
    <view v-if="loading" class="empty-tip"><text class="icon">🌟</text>加载中…</view>

    <view v-else-if="!list.length" class="empty-tip">
      <text class="icon">⭐</text>
      还没有收藏的单词
      <view class="sub">学习卡片右上角点 ☆ 即可收藏重点词</view>
    </view>

    <view v-else class="word-list">
      <view v-for="w in list" :key="w.id" class="card word-item">
        <view class="line-top">
          <view class="word-line">
            <text class="word">{{ w.word }}</text>
            <text v-if="w.phonetic" class="phonetic">/{{ w.phonetic }}/</text>
          </view>
          <view class="speaker" @tap.stop="speak(w)">🔊</view>
        </view>
        <view class="meaning">{{ w.meaning }}</view>
        <view class="item-actions">
          <button class="btn btn-ghost unfav" @tap="removeFavorite(w)">取消收藏</button>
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
    list.value = await api.getFavorites()
  } catch (e) {
    // 已提示
  } finally {
    loading.value = false
  }
}

async function removeFavorite(w) {
  try {
    await api.setFavorite({ wordId: w.id, favorite: false })
    list.value = list.value.filter(item => item.id !== w.id)
    uni.showToast({ title: '已取消收藏', icon: 'none' })
  } catch (e) {
    // 已提示
  }
}

function speak(w) {
  playWord(w.word)
}
</script>

<style scoped>
.page {
  padding: 24rpx 32rpx 60rpx;
}

.sub {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #c3c9d4;
}

.word-list .word-item {
  padding: 28rpx;
  margin-bottom: 24rpx;
}

.line-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.speaker {
  font-size: 34rpx;
  padding: 4rpx 0 4rpx 16rpx;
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

.meaning {
  margin-top: 16rpx;
  color: #333a4d;
  font-size: 30rpx;
  line-height: 1.7;
}

.item-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 20rpx;
}

.unfav {
  height: 64rpx;
  line-height: 64rpx;
  padding: 0 36rpx;
  font-size: 26rpx;
}

.unfav::after {
  border: none;
}
</style>
