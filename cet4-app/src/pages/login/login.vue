<template>
  <view class="login-page">
    <view class="brand">
      <view class="logo">背了吗</view>
      <view class="slogan">每天一组词，轻松过</view>
    </view>

    <view class="card form-card">
      <view class="tabs">
        <view
          class="tab"
          :class="{ active: mode === 'login' }"
          @tap="mode = 'login'"
        >登 录</view>
        <view
          class="tab"
          :class="{ active: mode === 'register' }"
          @tap="mode = 'register'"
        >注 册</view>
      </view>

      <input
        v-model="username"
        class="field"
        placeholder="用户名（2-20 位）"
        placeholder-class="ph"
        maxlength="20"
      />
      <input
        v-model="password"
        class="field"
        placeholder="密码（至少 4 位）"
        placeholder-class="ph"
        password
        maxlength="32"
        confirm-type="done"
        @confirm="submit"
      />

      <button
        class="btn btn-primary submit"
        :loading="loading"
        :disabled="loading"
        @tap="submit"
      >
        {{ mode === 'login' ? '登录' : '注册并登录' }}
      </button>

      <view class="tip">提示：首次使用请先注册，学习记录会保存在服务器</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api } from '../../api/index'
import { setAuth, isLogin } from '../../utils/auth'

const mode = ref('login')
const username = ref('')
const password = ref('')
const loading = ref(false)

// 已登录则直接进首页
onShow(() => {
  if (isLogin()) {
    uni.switchTab({ url: '/pages/index/index' })
  }
})

async function submit() {
  const name = username.value.trim()
  if (!name || name.length < 2) {
    uni.showToast({ title: '请输入 2-20 位用户名', icon: 'none' })
    return
  }
  if (!password.value || password.value.length < 4) {
    uni.showToast({ title: '密码至少 4 位', icon: 'none' })
    return
  }
  loading.value = true
  try {
    const data =
      mode.value === 'login'
        ? await api.login({ username: name, password: password.value })
        : await api.register({ username: name, password: password.value })
    setAuth(data)
    uni.showToast({ title: mode.value === 'login' ? '欢迎回来' : '注册成功', icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/index/index' })
    }, 500)
  } catch (e) {
    // 错误提示已由 request 统一处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  padding: 0 48rpx;
  box-sizing: border-box;
}

.brand {
  padding: 140rpx 0 60rpx;
  text-align: center;
}

.logo {
  font-size: 64rpx;
  font-weight: 700;
  letter-spacing: 6rpx;
  background: linear-gradient(135deg, #6a9bff, #4a7cf7);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.slogan {
  margin-top: 16rpx;
  color: #8a919c;
  font-size: 28rpx;
}

.form-card {
  padding: 40rpx 40rpx 32rpx;
}

.tabs {
  display: flex;
  margin-bottom: 32rpx;
}

.tab {
  flex: 1;
  text-align: center;
  padding-bottom: 16rpx;
  font-size: 32rpx;
  color: #8a919c;
  border-bottom: 4rpx solid transparent;
}

.tab.active {
  color: #4a7cf7;
  font-weight: 600;
  border-bottom-color: #4a7cf7;
}

.field {
  height: 92rpx;
  padding: 0 28rpx;
  margin-bottom: 24rpx;
  background: #f5f7fb;
  border-radius: 16rpx;
  font-size: 30rpx;
}

.ph {
  color: #b8bec7;
}

.submit {
  height: 92rpx;
  line-height: 92rpx;
  margin-top: 16rpx;
}

.submit::after {
  border: none;
}

.tip {
  margin-top: 28rpx;
  font-size: 24rpx;
  color: #b8bec7;
  text-align: center;
}
</style>
