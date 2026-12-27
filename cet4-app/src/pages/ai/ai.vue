<template>
  <view class="page">
    <!-- 顶部操作栏 -->
    <view class="bar">
      <text class="bar-tip">向 AI 助手提问单词、记忆法与备考技巧</text>
      <text v-if="messages.length" class="bar-clear" @tap="clearChat">清空</text>
    </view>

    <!-- 消息列表 -->
    <scroll-view class="msg-list" scroll-y :scroll-into-view="anchorId" :scroll-with-animation="true">
      <view v-if="!messages.length" class="empty">
        <text class="empty-icon">🤖</text>
        <view class="empty-title">你好，我是背了吗助手</view>
        <view class="quick">
          <view class="quick-item" @tap="askQuick(item)" v-for="item in quicks" :key="item">{{ item }}</view>
        </view>
      </view>

      <view v-for="m in messages" :key="m.id" :id="'m' + m.id" class="msg-row" :class="m.role">
        <view class="bubble">{{ m.content }}</view>
      </view>

      <view v-if="sending" :id="'m' + pendingId" class="msg-row assistant">
        <view class="bubble typing">正在思考…</view>
      </view>
      <view class="list-bottom" />
    </scroll-view>

    <!-- 输入栏 -->
    <view class="input-bar">
      <input
        v-model="draft"
        class="input"
        placeholder="输入你的问题…"
        confirm-type="send"
        :disabled="sending"
        @confirm="send"
      />
      <button class="send-btn" :disabled="sending || !draft.trim()" @tap="send">发送</button>
    </view>
  </view>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api } from '../../api/index'
import { isLogin } from '../../utils/auth'

const HISTORY_KEY = 'cet4_ai_history'
const HISTORY_MAX = 60

const messages = ref([])
const draft = ref('')
const sending = ref(false)
const anchorId = ref('')
const pendingId = ref(0)
let seq = 0

const quicks = [
  'confident 和 confidence 怎么区分？',
  '给我 5 个 CET-6 高频词和例句',
  '有什么背单词的高效方法？',
  'in time 和 on time 有什么区别？'
]

onShow(() => {
  if (!isLogin()) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  messages.value = uni.getStorageSync(HISTORY_KEY) || []
})

function askQuick(text) {
  draft.value = text
  send()
}

async function send() {
  const text = draft.value.trim()
  if (!text || sending.value) return
  draft.value = ''
  messages.value.push({ id: ++seq, role: 'user', content: text })
  persist()
  scrollToLast()

  sending.value = true
  pendingId.value = ++seq
  try {
    const history = messages.value.map(m => ({ role: m.role, content: m.content }))
    const data = await api.aiChat({ message: text, history: history.slice(0, -1) })
    messages.value.push({ id: ++seq, role: 'assistant', content: data.reply })
    persist()
  } catch (e) {
    // request.js 已 toast 提示，这里补一条失败消息
    messages.value.push({ id: ++seq, role: 'assistant', content: '⚠️ 回答失败，请稍后重试' })
    persist()
  } finally {
    sending.value = false
    scrollToLast()
  }
}

function scrollToLast() {
  nextTick(() => {
    const last = messages.value[messages.value.length - 1]
    anchorId.value = last ? 'm' + last.id : ''
  })
}

function persist() {
  const list = messages.value.slice(-HISTORY_MAX)
  seq = list.length ? list[list.length - 1].id : seq
  uni.setStorageSync(HISTORY_KEY, list)
}

function clearChat() {
  uni.showModal({
    title: '清空对话',
    content: '确定要清空全部聊天记录吗？',
    success(res) {
      if (res.confirm) {
        messages.value = []
        uni.removeStorageSync(HISTORY_KEY)
      }
    }
  })
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f7fb;
}

.bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 32rpx;
}

.bar-tip {
  font-size: 24rpx;
  color: #8a919c;
}

.bar-clear {
  font-size: 26rpx;
  color: #4a7cf7;
  padding: 4rpx 16rpx;
}

.msg-list {
  flex: 1;
  padding: 0 24rpx;
  box-sizing: border-box;
}

.empty {
  text-align: center;
  padding-top: 120rpx;
}

.empty-icon {
  font-size: 90rpx;
}

.empty-title {
  margin: 20rpx 0 40rpx;
  font-size: 30rpx;
  color: #5b6472;
}

.quick {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
}

.quick-item {
  margin: 10rpx;
  padding: 14rpx 28rpx;
  background: #eef2ff;
  color: #4a7cf7;
  font-size: 26rpx;
  border-radius: 999rpx;
}

.msg-row {
  display: flex;
  margin: 16rpx 0;
}

.msg-row.user {
  justify-content: flex-end;
}

.msg-row.assistant {
  justify-content: flex-start;
}

.bubble {
  max-width: 78%;
  padding: 20rpx 26rpx;
  font-size: 28rpx;
  line-height: 1.6;
  border-radius: 24rpx;
  white-space: pre-wrap;
  word-break: break-all;
}

.msg-row.user .bubble {
  background: #4a7cf7;
  color: #fff;
  border-bottom-right-radius: 8rpx;
}

.msg-row.assistant .bubble {
  background: #fff;
  color: #333a4d;
  border-bottom-left-radius: 8rpx;
  box-shadow: 0 2rpx 12rpx rgba(31, 42, 68, 0.06);
}

.bubble.typing {
  color: #8a919c;
}

.list-bottom {
  height: 24rpx;
}

.input-bar {
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 2rpx solid #f0f2f7;
}

.input {
  flex: 1;
  height: 76rpx;
  padding: 0 28rpx;
  background: #f2f4f9;
  border-radius: 999rpx;
  font-size: 28rpx;
}

.send-btn {
  margin-left: 16rpx;
  width: 140rpx;
  height: 76rpx;
  line-height: 76rpx;
  background: #4a7cf7;
  color: #fff;
  font-size: 28rpx;
  border-radius: 999rpx;
  padding: 0;
}

.send-btn::after {
  border: none;
}

.send-btn[disabled] {
  opacity: 0.5;
  color: #fff;
  background: #4a7cf7;
}
</style>
