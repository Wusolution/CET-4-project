<script>
export default {
  onLaunch() {}
}
</script>

<style>
/* 全局基础样式 */
page {
  background-color: #f5f7fb;
  color: #22262b;
  font-size: 28rpx;
  line-height: 1.6;
}

.card {
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 6rpx 24rpx rgba(74, 124, 247, 0.08);
}

.empty-tip {
  padding: 120rpx 40rpx;
  text-align: center;
  color: #8a919c;
  font-size: 30rpx;
}

.empty-tip .icon {
  font-size: 80rpx;
  display: block;
  margin-bottom: 20rpx;
}

.btn {
  border-radius: 999rpx;
  font-size: 30rpx;
  text-align: center;
}

.btn-primary {
  background: linear-gradient(135deg, #6a9bff, #4a7cf7);
  color: #ffffff;
}

.btn-danger {
  background: #ffecec;
  color: #ff5b5b;
}

.btn-ghost {
  background: #eef2ff;
  color: #4a7cf7;
}
</style>
