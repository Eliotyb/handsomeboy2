<template>
  <div class="login-container">
    <!-- 左侧品牌展示区 -->
    <div class="left-section">
      <div class="brand-content">
        <div class="logo-wrapper">
          <img src="@/assets/images/logo.png" alt="KindiCare" class="logo-icon" />
          <h1 class="brand-name">KindiCare Admin</h1>
        </div>

        <div class="slogan-section">
          <h2 class="slogan-title">专业的<br /><span class="highlight">幼儿园</span>管理</h2>
          <p class="slogan-desc">
            通过我们建筑级的管理界面，高效管理学生、教职工和园所运营。
          </p>
        </div>

        <div class="trust-badges">
          <div class="badge-item">
            <div class="badge-avatars">
              <img src="@/assets/images/user1.png" alt="" class="avatar-img" />
              <img src="@/assets/images/user2.png" alt="" class="avatar-img" />
              <img src="@/assets/images/user3.png" alt="" class="avatar-img" />
            </div>
            <p class="badge-text">超过 500 家机构的信任</p>
          </div>
        </div>
      </div>

      <!-- 装饰背景 -->
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
    </div>

    <!-- 右侧登录表单区 -->
    <div class="right-section">
      <div class="form-container">
        <div class="form-header">
          <h3 class="welcome-title">欢迎回来</h3>
          <p class="welcome-subtitle">请输入您的凭据以访问控制面板</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @submit.prevent="handleLogin"
        >
          <!-- 用户名 -->
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入您的用户名"
              size="large"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <!-- 密码 -->
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入您的密码"
              size="large"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <!-- 验证码 -->
          <el-form-item label="验证码" prop="captchaCode">
            <div class="captcha-row">
              <el-input
                v-model="loginForm.captchaCode"
                placeholder="请输入验证码"
                size="large"
                :prefix-icon="Key"
                maxlength="4"
              />
              <div class="captcha-image" @click="refreshCaptcha">
                <img :src="captchaUrl" alt="验证码" class="captcha-img" />
              </div>
            </div>
          </el-form-item>

          <!-- 记住我 & 忘记密码 -->
          <div class="form-options">
            <el-checkbox v-model="loginForm.rememberMe">记住此设备</el-checkbox>
            <el-link type="primary" :underline="false" @click="handleForgotPassword">
              忘记密码？
            </el-link>
          </div>

          <!-- 登录按钮 -->
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-button"
              :loading="isLoading"
              @click="handleLogin"
            >
              {{ isLoading ? '登录中...' : '登录系统' }}
              <el-icon class="login-arrow"><ArrowRight /></el-icon>
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 底部信息 -->
        <div class="footer-info">
          <p class="copyright">© 2024 KindiCare 教育集团. 版权所有.</p>
          <p class="version">系统版本 4.8.2 (LTS)</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Key, ArrowRight } from '@element-plus/icons-vue'
import { login, getCaptcha } from '@/api/auth'

const router = useRouter()
const loginFormRef = ref(null)
const isLoading = ref(false)
const captchaUrl = ref('')

const loginForm = reactive({
  username: '',
  password: '',
  captchaCode: '',
  rememberMe: false,
  captchaKey: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' }
  ],
  captchaCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 4, message: '验证码为 4 位字符', trigger: 'blur' }
  ]
}

onMounted(() => {
  refreshCaptcha()
  checkRememberedCredentials()
})

const refreshCaptcha = async () => {
  try {
    const res = await getCaptcha()
    if (res.code === 200) {
      captchaUrl.value = res.data.captchaImage
      loginForm.captchaKey = res.data.captchaKey
    }
  } catch (error) {
    console.error('获取验证码失败:', error)
  }
}

const checkRememberedCredentials = () => {
  const savedCredentials = localStorage.getItem('remembered_credentials')
  if (savedCredentials) {
    try {
      const credentials = JSON.parse(savedCredentials)
      loginForm.username = credentials.username
      loginForm.password = credentials.password
      loginForm.rememberMe = true
    } catch (error) {
      console.error('解析保存的凭据失败:', error)
    }
  }
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return

    isLoading.value = true
    try {
      const res = await login({
        username: loginForm.username,
        password: loginForm.password,
        captchaCode: loginForm.captchaCode,
        captchaKey: loginForm.captchaKey
      })

      if (res.code === 200) {
        // 处理记住我功能
        if (loginForm.rememberMe) {
          localStorage.setItem(
            'remembered_credentials',
            JSON.stringify({
              username: loginForm.username,
              password: loginForm.password
            })
          )
        } else {
          localStorage.removeItem('remembered_credentials')
        }

        // 存储 token 和用户信息
        localStorage.setItem('token', res.data.token)
        sessionStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))

        ElMessage.success('登录成功！')

        // 根据角色跳转到不同页面
        setTimeout(() => {
          const role = res.data.userInfo.role
          if (role === 'admin') {
            router.push('/dashboard')
          } else if (role === 'teacher') {
            router.push('/teacher/workspace')
          } else {
            router.push('/parent/home')
          }
        }, 1000)
      } else {
        ElMessage.error(res.message || '登录失败，请重试')
        refreshCaptcha()
      }
    } catch (error) {
      console.error('登录失败:', error)
      ElMessage.error(error.response?.data?.message || '网络错误，请检查网络连接')
      refreshCaptcha()
    } finally {
      isLoading.value = false
    }
  })
}

const handleForgotPassword = () => {
  router.push('/forgot-password')
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  background-color: #ffffff;
}

/* 左侧品牌区域 */
.left-section {
  flex: 0 0 45%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
}

.brand-content {
  position: relative;
  z-index: 10;
  color: #ffffff;
  max-width: 520px;
}

.logo-wrapper {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 80px;
}

.logo-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background-color: rgba(255, 255, 255, 0.95);
  padding: 8px;
}

.brand-name {
  font-size: 32px;
  font-weight: bold;
  margin: 0;
  color: #ffffff;
}

.slogan-section {
  margin-bottom: 60px;
}

.slogan-title {
  font-size: 48px;
  font-weight: bold;
  line-height: 1.3;
  margin: 0 0 24px 0;
  color: #ffffff;
}

.highlight {
  color: #ffd700;
  font-weight: 900;
}

.slogan-desc {
  font-size: 18px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.9);
  margin: 0;
}

.trust-badges {
  margin-top: 40px;
}

.badge-item {
  display: flex;
  align-items: center;
  gap: 16px;
  background-color: rgba(255, 255, 255, 0.15);
  padding: 16px 24px;
  border-radius: 12px;
  backdrop-filter: blur(10px);
}

.badge-avatars {
  display: flex;
}

.avatar-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 3px solid #ffffff;
  margin-left: -10px;
}

.avatar-img:first-child {
  margin-left: 0;
}

.badge-text {
  font-size: 15px;
  color: #ffffff;
  margin: 0;
  font-weight: 500;
}

/* 装饰圆 */
.decoration-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.15;
}

.circle-1 {
  width: 400px;
  height: 400px;
  background-color: #ffffff;
  top: -150px;
  right: -100px;
}

.circle-2 {
  width: 300px;
  height: 300px;
  background-color: #ffffff;
  bottom: -100px;
  left: -80px;
}

/* 右侧表单区域 */
.right-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  background-color: #f8f9fa;
}

.form-container {
  width: 100%;
  max-width: 480px;
}

.form-header {
  margin-bottom: 40px;
  text-align: left;
}

.welcome-title {
  font-size: 32px;
  font-weight: bold;
  color: #1a1a1a;
  margin: 0 0 12px 0;
}

.welcome-subtitle {
  font-size: 16px;
  color: #6c757d;
  margin: 0;
}

.login-form {
  margin-top: 32px;
}

/* 验证码行样式 */
.captcha-row {
  display: flex;
  gap: 12px;
  width: 100%;
}

.captcha-row .el-input {
  flex: 1;
}

.captcha-image {
  width: 140px;
  height: 42px;
  cursor: pointer;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
  transition: all 0.3s;
}

.captcha-image:hover {
  border-color: #409eff;
}

.captcha-image:active {
  transform: scale(0.98);
}

.captcha-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 表单选项 */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
}

/* 登录按钮 */
.login-button {
  width: 100%;
  height: 50px;
  font-size: 17px;
  font-weight: 600;
  border-radius: 10px;
  letter-spacing: 2px;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.35);
  transition: all 0.3s ease;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(64, 158, 255, 0.45);
}

.login-button:active {
  transform: translateY(0);
}

.login-arrow {
  margin-left: 8px;
  font-size: 18px;
}

/* 底部信息 */
.footer-info {
  margin-top: 48px;
  text-align: center;
}

.copyright {
  font-size: 14px;
  color: #999;
  margin: 0 0 8px 0;
}

.version {
  font-size: 13px;
  color: #bbb;
  margin: 0;
}

/* 响应式设计 */
@media screen and (max-width: 1024px) {
  .left-section {
    display: none;
  }

  .right-section {
    flex: 1;
  }

  .form-container {
    max-width: 420px;
  }
}

@media screen and (max-width: 768px) {
  .right-section {
    padding: 40px 24px;
  }

  .slogan-title {
    font-size: 36px;
  }

  .welcome-title {
    font-size: 28px;
  }
}
</style>
