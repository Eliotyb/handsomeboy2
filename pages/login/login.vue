<template>
  <view class="login-container">
    <!-- 顶部Logo区域 -->
    <view class="logo-section">
      <image class="logo-icon" src="/static/icons/logo.png" mode="aspectFit"></image>
      <text class="app-title">Kindely 幼儿园</text>
    </view>

    <!-- 欢迎语 -->
    <view class="welcome-section">
      <text class="welcome-title">欢迎回来</text>
      <text class="welcome-subtitle">请登录您的 Kindely 管理账号</text>
    </view>

    <!-- 登录表单 -->
    <view class="form-section">
      <!-- 账号输入 -->
      <view class="input-group">
        <text class="input-label">账号/邮箱</text>
        <view class="input-wrapper">
          <image class="input-icon" src="/static/icons/user.png" mode="aspectFit"></image>
          <input
            class="input-field"
            type="text"
            v-model="formData.username"
            placeholder="请输入您的账号"
            placeholder-class="input-placeholder"
          />
        </view>
      </view>

      <!-- 密码输入 -->
      <view class="input-group">
        <view class="label-row">
          <text class="input-label">密码</text>
          <text class="forgot-password" @click="handleForgotPassword">忘记密码？</text>
        </view>
        <view class="input-wrapper">
          <image class="input-icon" src="/static/icons/lock.png" mode="aspectFit"></image>
          <input
            class="input-field"
            :type="showPassword ? 'text' : 'password'"
            v-model="formData.password"
            placeholder="请输入您的密码"
            placeholder-class="input-placeholder"
          />
          <image
            class="toggle-password"
            :src="showPassword ? '/static/icons/eye-open.png' : '/static/icons/eye-close.png'"
            mode="aspectFit"
            @click="togglePassword"
          ></image>
        </view>
      </view>

      <!-- 记住我选项 -->
      <view class="remember-me">
        <checkbox :checked="formData.rememberMe" @change="handleRememberChange" color="#1890ff" />
        <text class="remember-text">记住我</text>
      </view>

      <!-- 登录按钮 -->
      <button class="login-btn" :loading="isLoading" @click="handleLogin">
        {{ isLoading ? '登录中...' : '立即登录' }}
      </button>
    </view>

    <!-- 其他登录方式 -->
    <view class="other-login">
      <view class="divider">
        <view class="divider-line"></view>
        <text class="divider-text">其他方式登录</text>
        <view class="divider-line"></view>
      </view>

      <view class="login-methods">
        <view class="method-item" @click="handleWechatLogin">
          <image class="method-icon" src="/static/icons/wechat.png" mode="aspectFit"></image>
          <text class="method-text">微信登录</text>
        </view>
        <view class="method-item" @click="handleSmsLogin">
          <image class="method-icon" src="/static/icons/sms.png" mode="aspectFit"></image>
          <text class="method-text">短信验证码</text>
        </view>
      </view>
    </view>

    <!-- 注册链接 -->
    <view class="register-link">
      <text class="register-text">还没有账号？</text>
      <text class="register-btn" @click="handleRegister">立即注册</text>
    </view>

    <!-- 底部信息 -->
    <view class="footer">
      <view class="footer-links">
        <text class="footer-link" @click="handlePrivacy">隐私政策</text>
        <text class="footer-divider">|</text>
        <text class="footer-link" @click="handleTerms">服务条款</text>
        <text class="footer-divider">|</text>
        <text class="footer-link" @click="handleSupport">技术支持</text>
      </view>
      <text class="copyright">© 2024 KINDERLY 幼儿园管理系统. 版权所有.</text>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      formData: {
        username: '',
        password: '',
        rememberMe: false
      },
      showPassword: false,
      isLoading: false
    }
  },

  onLoad() {
    this.checkRememberedUser()
  },

  methods: {
    checkRememberedUser() {
      const savedUser = uni.getStorageSync('remembered_user')
      if (savedUser) {
        this.formData.username = savedUser.username
        this.formData.password = savedUser.password
        this.formData.rememberMe = true
      }
    },

    togglePassword() {
      this.showPassword = !this.showPassword
    },

    handleRememberChange(e) {
      this.formData.rememberMe = e.detail.value.length > 0
    },

    async handleLogin() {
      if (!this.formData.username.trim()) {
        return uni.showToast({ title: '请输入账号', icon: 'none' })
      }
      if (!this.formData.password.trim()) {
        return uni.showToast({ title: '请输入密码', icon: 'none' })
      }

      this.isLoading = true
      try {
        const res = await uni.request({
          url: '/api/auth/login',
          method: 'POST',
          data: {
            username: this.formData.username,
            password: this.formData.password
          }
        })

        if (res.data.code === 200) {
          if (this.formData.rememberMe) {
            uni.setStorageSync('remembered_user', {
              username: this.formData.username,
              password: this.formData.password
            })
          } else {
            uni.removeStorageSync('remembered_user')
          }

          uni.setStorageSync('token', res.data.data.token)
          uni.setStorageSync('userInfo', res.data.data.userInfo)

          uni.showToast({ title: '登录成功', icon: 'success' })
          setTimeout(() => {
            uni.switchTab({
              url: '/pages/index/index'
            })
          }, 1500)
        } else {
          uni.showToast({ title: res.data.message || '登录失败', icon: 'none' })
        }
      } catch (error) {
        console.error('登录失败:', error)
        uni.showToast({ title: '网络错误，请重试', icon: 'none' })
      } finally {
        this.isLoading = false
      }
    },

    handleForgotPassword() {
      uni.navigateTo({
        url: '/pages/login/forgot-password'
      })
    },

    handleRegister() {
      uni.navigateTo({
        url: '/pages/login/register'
      })
    },

    async handleWechatLogin() {
      try {
        const loginRes = await uni.login({
          provider: 'weixin'
        })
        console.log('微信登录code:', loginRes.code)
        uni.showToast({ title: '微信登录功能开发中', icon: 'none' })
      } catch (error) {
        console.error('微信登录失败:', error)
      }
    },

    handleSmsLogin() {
      uni.navigateTo({
        url: '/pages/login/sms-login'
      })
    },

    handlePrivacy() {
      uni.navigateTo({
        url: '/pages/common/privacy'
      })
    },

    handleTerms() {
      uni.navigateTo({
        url: '/pages/common/terms'
      })
    },

    handleSupport() {
      uni.navigateTo({
        url: '/pages/common/support'
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background-color: #ffffff;
  padding: 0 50rpx;
  display: flex;
  flex-direction: column;
}

.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 120rpx;
  margin-bottom: 60rpx;
}

.logo-icon {
  width: 120rpx;
  height: 120rpx;
  margin-bottom: 24rpx;
}

.app-title {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
}

.welcome-section {
  text-align: center;
  margin-bottom: 60rpx;
}

.welcome-title {
  font-size: 48rpx;
  font-weight: bold;
  color: #333;
  display: block;
  margin-bottom: 16rpx;
}

.welcome-subtitle {
  font-size: 28rpx;
  color: #666;
}

.form-section {
  flex: 1;
}

.input-group {
  margin-bottom: 32rpx;
}

.input-label {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
  display: block;
  margin-bottom: 16rpx;
}

.label-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.forgot-password {
  font-size: 26rpx;
  color: #1890ff;
}

.input-wrapper {
  display: flex;
  align-items: center;
  background-color: #f5f7fa;
  border-radius: 12rpx;
  padding: 24rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s;
}

.input-wrapper:focus-within {
  border-color: #1890ff;
  background-color: #fff;
}

.input-icon {
  width: 40rpx;
  height: 40rpx;
  margin-right: 20rpx;
}

.input-field {
  flex: 1;
  font-size: 30rpx;
  color: #333;
}

.input-placeholder {
  color: #999;
  font-size: 28rpx;
}

.toggle-password {
  width: 40rpx;
  height: 40rpx;
  margin-left: 20rpx;
}

.remember-me {
  display: flex;
  align-items: center;
  margin-bottom: 40rpx;
}

.remember-text {
  font-size: 28rpx;
  color: #666;
  margin-left: 12rpx;
}

.login-btn {
  width: 100%;
  height: 96rpx;
  background-color: #1890ff;
  color: #ffffff;
  font-size: 32rpx;
  font-weight: bold;
  border-radius: 48rpx;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(24, 144, 255, 0.3);
  transition: all 0.3s;
}

.login-btn:active {
  transform: scale(0.98);
  box-shadow: 0 4rpx 12rpx rgba(24, 144, 255, 0.3);
}

.other-login {
  margin-top: 60rpx;
}

.divider {
  display: flex;
  align-items: center;
  margin-bottom: 40rpx;
}

.divider-line {
  flex: 1;
  height: 2rpx;
  background-color: #e5e5e5;
}

.divider-text {
  padding: 0 30rpx;
  font-size: 26rpx;
  color: #999;
}

.login-methods {
  display: flex;
  justify-content: center;
  gap: 80rpx;
}

.method-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.method-icon {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  padding: 20rpx;
  background-color: #f5f7fa;
}

.method-text {
  font-size: 26rpx;
  color: #666;
}

.register-link {
  text-align: center;
  margin-top: 48rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8rpx;
}

.register-text {
  font-size: 28rpx;
  color: #666;
}

.register-btn {
  font-size: 28rpx;
  color: #1890ff;
  font-weight: 500;
}

.footer {
  margin-top: auto;
  padding: 40rpx 0 60rpx;
  text-align: center;
}

.footer-links {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 16rpx;
}

.footer-link {
  font-size: 24rpx;
  color: #999;
}

.footer-divider {
  margin: 0 16rpx;
  color: #ddd;
  font-size: 24rpx;
}

.copyright {
  font-size: 24rpx;
  color: #bbb;
}
</style>
