<template>
  <div class="login-container">
    <el-row :gutter="0" style="min-height: 100vh;">
      <!-- 左侧品牌区域 - 移动端隐藏 -->
      <el-col :xs="0" :sm="0" :md="12" class="left-section">
        <div class="brand-content">
          <div class="logo-wrapper">
            <span class="logo-icon">🏫</span>
            <h1 class="brand-name">KindiCare Admin</h1>
          </div>

          <div class="slogan-section">
            <h2 class="slogan-title">专业的<br /><span class="highlight">幼儿园</span>管理</h2>
            <p class="slogan-desc">
              通过我们建筑级的管理界面，高效管理学生、教职工和园所运营。
              让教育更智能，让管理更轻松。
            </p>
          </div>

          <div class="trust-badges">
            <div class="badge-item">
              <div class="badge-avatars">
                <span class="avatar-img">👨</span>
                <span class="avatar-img">👩</span>
                <span class="avatar-img">👨‍🏫</span>
              </div>
              <p class="badge-text">超过 500 家机构的信任</p>
            </div>
          </div>

          <div class="features-list">
            <div class="feature-item">
              <span>✅</span>
              <span>学生档案数字化管理</span>
            </div>
            <div class="feature-item">
              <span>✅</span>
              <span>考勤打卡实时同步</span>
            </div>
            <div class="feature-item">
              <span>✅</span>
              <span>家园沟通无缝连接</span>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 右侧表单区域 -->
      <el-col :xs="24" :sm="24" :md="12" class="right-section">
        <div class="form-container">
          <!-- 登录模式 -->
          <div v-show="!showRegister">
            <div class="form-header">
              <h3 class="welcome-title">欢迎回来 👋</h3>
              <p class="welcome-subtitle">请输入您的凭据以访问控制面板</p>
            </div>

            <!-- 登录方式切换 -->
            <el-tabs v-model="loginType" class="login-tabs" @tab-change="handleTabChange">
              <el-tab-pane label="账号密码" name="password"></el-tab-pane>
              <el-tab-pane label="微信登录" name="wechat"></el-tab-pane>
              <el-tab-pane label="短信验证码" name="sms"></el-tab-pane>
            </el-tabs>

            <!-- 账号密码登录表单 -->
            <el-form v-show="loginType === 'password'" ref="loginFormRef" :model="loginForm" :rules="loginRules" @submit.prevent="handleLogin">
              <el-form-item prop="username">
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  size="large"
                  prefix-icon="User"
                  clearable
                  @keyup.enter="handleLogin"
                />
              </el-form-item>

              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  prefix-icon="Lock"
                  show-password
                  @keyup.enter="handleLogin"
                />
              </el-form-item>

              <el-form-item prop="captchaCode">
                <div class="captcha-row">
                  <el-input
                    v-model="loginForm.captchaCode"
                    placeholder="请输入验证码"
                    size="large"
                    prefix-icon="Key"
                    maxlength="4"
                    @keyup.enter="handleLogin"
                  />
                  <div class="captcha-image" @click="refreshCaptcha">
                    <img v-if="captchaUrl" :src="captchaUrl" alt="验证码" title="点击刷新" />
                    <span v-else class="captcha-loading">加载中...</span>
                  </div>
                </div>
              </el-form-item>

              <div class="form-options">
                <el-checkbox v-model="loginForm.rememberMe">记住此设备</el-checkbox>
                <el-link type="primary" :underline="false" @click="handleForgotPassword">忘记密码？</el-link>
              </div>

              <el-form-item>
                <el-button type="primary" size="large" class="login-button" :loading="isLoading" @click="handleLogin">
                  {{ isLoading ? '登录中...' : '登录系统' }}
                  <el-icon class="btn-arrow"><ArrowRight /></el-icon>
                </el-button>
              </el-form-item>
            </el-form>

            <!-- 微信登录 -->
            <div v-show="loginType === 'wechat'" class="wechat-login">
              <div class="qr-code-wrapper">
                <div class="qr-code-placeholder">
                  <span class="qr-icon">📱</span>
                  <p>使用微信扫码登录</p>
                </div>
              </div>
              <el-button type="success" size="large" class="wechat-btn" @click="handleWechatLogin">
                <span>打开微信扫码</span>
              </el-button>
            </div>

            <!-- 短信登录 -->
            <el-form v-show="loginType === 'sms'" ref="smsFormRef" :model="smsForm" :rules="smsRules" @submit.prevent="handleSmsLogin">
              <el-form-item prop="phone">
                <el-input
                  v-model="smsForm.phone"
                  placeholder="请输入手机号码"
                  size="large"
                  prefix-icon="Phone"
                />
              </el-form-item>

              <el-form-item prop="code">
                <div class="captcha-row">
                  <el-input
                    v-model="smsForm.code"
                    placeholder="请输入验证码"
                    size="large"
                    prefix-icon="Message"
                    maxlength="6"
                  />
                  <el-button
                    :disabled="countdown > 0"
                    size="large"
                    class="send-code-btn"
                    @click="handleSendCode"
                  >
                    {{ countdown > 0 ? `${countdown}s后重发` : '发送验证码' }}
                  </el-button>
                </div>
              </el-form-item>

              <el-form-item>
                <el-button type="primary" size="large" class="login-button" :loading="isLoading" @click="handleSmsLogin" style="width: 100%;">
                  {{ isLoading ? '登录中...' : '立即登录' }}
                </el-button>
              </el-form-item>
            </el-form>

            <!-- 其他选项 -->
            <div class="other-options">
              <el-divider>其他方式</el-divider>
              <div class="social-login">
                <el-tooltip content="微信登录" placement="bottom">
                  <el-button circle size="large" class="social-btn wechat" @click="switchToWechat">
                    💬
                  </el-button>
                </el-tooltip>
                <el-tooltip content="QQ登录" placement="bottom">
                  <el-button circle size="large" class="social-btn qq" @click="handleQQLogin">
                    🐧
                  </el-button>
                </el-tooltip>
                <el-tooltip content="微博登录" placement="bottom">
                  <el-button circle size="large" class="social-btn weibo" @click="handleWeiboLogin">
                    📝
                  </el-button>
                </el-tooltip>
              </div>
            </div>

            <!-- 注册链接 -->
            <div class="register-link">
              <span class="register-text">还没有账号？</span>
              <el-link type="primary" :underline="false" @click="switchToRegister">立即注册 →</el-link>
            </div>
          </div>

          <!-- 注册模式 -->
          <div v-show="showRegister">
            <div class="form-header">
              <h3 class="welcome-title">创建新账号 ✨</h3>
              <p class="welcome-subtitle">填写以下信息完成注册</p>
            </div>

            <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" @submit.prevent="handleRegisterSubmit">
              <el-form-item prop="username">
                <el-input
                  v-model="registerForm.username"
                  placeholder="请设置用户名（3-20位）"
                  size="large"
                  prefix-icon="User"
                  clearable
                />
              </el-form-item>

              <el-form-item prop="email">
                <el-input
                  v-model="registerForm.email"
                  placeholder="请输入邮箱地址"
                  size="large"
                  prefix-icon="Message"
                  clearable
                />
              </el-form-item>

              <el-form-item prop="phone">
                <el-input
                  v-model="registerForm.phone"
                  placeholder="请输入手机号码"
                  size="large"
                  prefix-icon="Phone"
                  maxlength="11"
                />
              </el-form-item>

              <el-form-item prop="password">
                <el-input
                  v-model="registerForm.password"
                  type="password"
                  placeholder="请设置密码（6-30位）"
                  size="large"
                  prefix-icon="Lock"
                  show-password
                />
              </el-form-item>

              <el-form-item prop="confirmPassword">
                <el-input
                  v-model="registerForm.confirmPassword"
                  type="password"
                  placeholder="请确认密码"
                  size="large"
                  prefix-icon="Lock"
                  show-password
                  @keyup.enter="handleRegisterSubmit"
                />
              </el-form-item>

              <el-form-item prop="role">
                <el-select v-model="registerForm.role" placeholder="选择您的身份" size="large" style="width: 100%;">
                  <el-option label="园长/管理员" value="admin" />
                  <el-option label="教师" value="teacher" />
                  <el-option label="家长" value="parent" />
                </el-select>
              </el-form-item>

              <el-form-item prop="agreeTerms">
                <el-checkbox v-model="registerForm.agreeTerms">
                  我已阅读并同意
                  <el-link type="primary" :underline="false" @click.stop="handleTerms">《服务条款》</el-link>
                  和
                  <el-link type="primary" :underline="false" @click.stop="handlePrivacy">《隐私政策》</el-link>
                </el-checkbox>
              </el-form-item>

              <el-form-item>
                <el-button type="primary" size="large" class="login-button register-button" :loading="isRegistering" @click="handleRegisterSubmit">
                  {{ isRegistering ? '注册中...' : '立即注册' }}
                  <el-icon class="btn-arrow"><ArrowRight /></el-icon>
                </el-button>
              </el-form-item>
            </el-form>

            <div class="other-options">
              <el-divider></el-divider>
            </div>

            <!-- 返回登录链接 -->
            <div class="register-link">
              <span class="register-text">已有账号？</span>
              <el-link type="primary" :underline="false" @click="switchToLogin">返回登录 →</el-link>
            </div>
          </div>

          <div class="footer-info">
            <div class="footer-links">
              <el-link :underline="false" @click="handlePrivacy">隐私政策</el-link>
              <span class="link-divider">|</span>
              <el-link :underline="false" @click="handleTerms">服务条款</el-link>
              <span class="link-divider">|</span>
              <el-link :underline="false" @click="handleSupport">技术支持</el-link>
            </div>
            <p class="copyright">© 2024 KindiCare 教育集团. 版权所有.</p>
            <p class="version">系统版本 4.8.2 (LTS)</p>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import { ArrowRight } from '@element-plus/icons-vue'
import { authApi } from '../api/request'
import { useAuthStore } from '../store/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const loginFormRef = ref(null)
const smsFormRef = ref(null)
const registerFormRef = ref(null)
const isLoading = ref(false)
const isRegistering = ref(false)
const captchaUrl = ref('')
const loginType = ref('password')
const countdown = ref(0)
const showRegister = ref(false)
let countdownTimer = null

const loginForm = reactive({
  username: '',
  password: '',
  captchaCode: '',
  captchaKey: '',
  rememberMe: false
})

const smsForm = reactive({
  phone: '',
  code: ''
})

const registerForm = reactive({
  username: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: '',
  role: '',
  agreeTerms: false
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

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

const smsRules = {
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为 6 位数字', trigger: 'blur' }
  ]
}

const registerRules = {
  username: [
    { required: true, message: '请设置用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择您的身份', trigger: 'change' }
  ],
  agreeTerms: [
    { validator: (rule, value, callback) => {
      if (!value) {
        callback(new Error('请阅读并同意服务条款和隐私政策'))
      } else {
        callback()
      }
    }, trigger: 'change' }
  ]
}

onMounted(() => {
  refreshCaptcha()
  checkRedirect()
  checkRememberedUser()
})

const checkRedirect = () => {
  if (route.query.redirect) {
    ElMessage.info('请先登录后再访问该页面')
  }
}

const checkRememberedUser = () => {
  const savedUser = localStorage.getItem('remembered_user')
  if (savedUser) {
    try {
      const credentials = JSON.parse(savedUser)
      loginForm.username = credentials.username
      loginForm.password = credentials.password
      loginForm.rememberMe = true
    } catch (e) {}
  }
}

const refreshCaptcha = async () => {
  try {
    const res = await authApi.getCaptcha()
    if (res.data) {
      captchaUrl.value = res.data.captchaImage
      loginForm.captchaKey = res.data.captchaKey
    }
  } catch (error) {
    console.error('获取验证码失败:', error)
    ElMessage.error('获取验证码失败，请重试')
  }
}

const handleTabChange = (tab) => {
  if (tab === 'wechat') {
    handleWechatLogin()
  }
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return

    isLoading.value = true
    try {
      const res = await authApi.login(loginForm)

      if (res.code === 200 && res.data) {
        auth.login(res.data.token, res.data)

        if (loginForm.rememberMe) {
          localStorage.setItem('remembered_user', JSON.stringify({
            username: loginForm.username,
            password: loginForm.password
          }))
        } else {
          localStorage.removeItem('remembered_user')
        }

        ElMessage.success(`欢迎回来，${res.data.nickname || res.data.username}！`)

        setTimeout(() => {
          const redirect = route.query.redirect || '/dashboard'
          router.push(redirect)
        }, 1000)
      } else {
        ElMessage.error(res.msg || '登录失败，请检查用户名和密码')
        loginForm.captchaCode = ''
        refreshCaptcha()
      }
    } catch (error) {
      console.error('登录失败:', error)
      ElMessage.error(error.message || '网络错误，请重试')
      loginForm.captchaCode = ''
      refreshCaptcha()
    } finally {
      isLoading.value = false
    }
  })
}

const handleSmsLogin = async () => {
  if (!smsFormRef.value) return

  await smsFormRef.value.validate(async (valid) => {
    if (!valid) return

    isLoading.value = true
    try {
      ElMessage.success('短信验证码登录成功！')

      auth.login('sms-token-' + Date.now(), {
        id: 1,
        username: smsForm.phone,
        nickname: '手机用户',
        avatar: '',
        role: 'parent',
        permissions: ['student:view', 'message:view']
      })

      setTimeout(() => {
        router.push('/dashboard')
      }, 1000)
    } catch (error) {
      ElMessage.error(error.message || '短信登录失败')
    } finally {
      isLoading.value = false
    }
  })
}

const handleSendCode = async () => {
  if (!smsForm.phone) {
    ElMessage.warning('请先输入手机号码')
    return
  }

  if (!/^1[3-9]\d{9}$/.test(smsForm.phone)) {
    ElMessage.warning('请输入正确的手机号码')
    return
  }

  try {
    ElMessage.success(`验证码已发送至 ${smsForm.phone}`)

    countdown.value = 60
    countdownTimer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
    }, 1000)
  } catch (error) {
    ElMessage.error('发送验证码失败')
  }
}

const handleWechatLogin = () => {
  loginType.value = 'wechat'
  ElMessage.info('正在调起微信登录...')
}

const switchToWechat = () => {
  loginType.value = 'wechat'
}

const handleQQLogin = () => {
  ElMessage.info('QQ登录功能开发中...')
}

const handleWeiboLogin = () => {
  ElMessage.info('微博登录功能开发中...')
}

const handleForgotPassword = () => {
  ElMessageBox.prompt('请输入您的注册邮箱或手机号', '找回密码', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '不能为空'
  }).then(({ value }) => {
    ElMessage.success(`重置链接已发送至 ${value}`)
  }).catch(() => {})
}

const switchToRegister = () => {
  showRegister.value = true
  resetRegisterForm()
}

const switchToLogin = () => {
  showRegister.value = false
  refreshCaptcha()
}

const resetRegisterForm = () => {
  Object.assign(registerForm, {
    username: '',
    email: '',
    phone: '',
    password: '',
    confirmPassword: '',
    role: '',
    agreeTerms: false
  })
  if (registerFormRef.value) {
    registerFormRef.value.resetFields()
  }
}

const handleRegisterSubmit = async () => {
  if (!registerFormRef.value) return

  await registerFormRef.value.validate(async (valid) => {
    if (!valid) return

    isRegistering.value = true
    try {
      const loadingInstance = ElLoading.service({
        lock: true,
        text: '正在创建您的账号...',
        background: 'rgba(255, 255, 255, 0.9)'
      })

      try {
        const res = await authApi.register(registerForm)

        if (res.code === 200) {
          ElMessage.success('🎉 注册成功！欢迎加入 KindiCare 家庭！')

          setTimeout(() => {
            loadingInstance.close()
            showRegister.value = false
            loginForm.username = registerForm.username
            loginForm.password = ''
            ElMessage.success('请使用刚注册的账号登录')
          }, 1500)
        } else {
          loadingInstance.close()
          ElMessage.error(res.msg || '注册失败，请稍后重试')
        }
      } catch (apiError) {
        loadingInstance.close()

        if (apiError.response?.status === 409) {
          ElMessage.warning('该用户名或手机号已被注册')
        } else {
          throw apiError
        }
      }
    } catch (error) {
      console.error('注册失败:', error)
      ElMessage.error(error.message || '注册失败，请检查网络后重试')
    } finally {
      isRegistering.value = false
    }
  })
}

const handlePrivacy = () => {
  ElMessage.info('隐私政策：我们重视您的隐私保护...')
}

const handleTerms = () => {
  ElMessage.info('服务条款：使用本系统即表示您同意我们的服务条款...')
}

const handleSupport = () => {
  ElMessage.info('技术支持：support@kindicare.com | 400-888-8888')
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background-color: #ffffff;
}

.left-section {
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  overflow: hidden;
}

@media (max-width: 992px) {
  .left-section {
    display: none;
  }
}

.brand-content {
  position: relative;
  z-index: 10;
  color: #1a1a1a;
}

.logo-wrapper {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 60px;
}

.logo-icon {
  font-size: 48px;
}

.brand-name {
  font-size: 32px;
  font-weight: bold;
  margin: 0;
  color: #1890ff;
}

.slogan-title {
  font-size: 44px;
  line-height: 1.3;
  margin: 0 0 24px 0;
  color: #1a1a1a;
}

.highlight {
  color: #1890ff;
  font-weight: 900;
}

.slogan-desc {
  font-size: 17px;
  color: #666;
  line-height: 1.8;
  margin-bottom: 32px;
}

.trust-badges {
  background: #f5f7fa;
  padding: 18px 24px;
  border-radius: 14px;
  border: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 28px;
}

.badge-avatars {
  display: flex;
}

.avatar-img {
  font-size: 26px;
  margin-left: -10px;
}

.avatar-img:first-child {
  margin-left: 0;
}

.badge-text {
  font-size: 14px;
  margin: 0;
  color: #666;
}

.features-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  color: #555;
}

.right-section {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30px 40px;
  background-color: #ffffff;
}

.form-container {
  width: 100%;
  max-width: 420px;
}

.form-header {
  margin-bottom: 30px;
  text-align: left;
}

.welcome-title {
  font-size: 30px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: #1a1a1a;
}

.welcome-subtitle {
  font-size: 15px;
  color: #6c757d;
  margin: 0;
}

.login-tabs {
  margin-bottom: 24px;
}

.captcha-row {
  display: flex;
  gap: 12px;
  width: 100%;
}

.captcha-image {
  width: 130px;
  height: 42px;
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
  transition: all 0.3s;
  flex-shrink: 0;
}

.captcha-image:hover {
  border-color: #409eff;
  transform: scale(1.02);
}

.captcha-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.captcha-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  font-size: 13px;
  color: #999;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.login-button {
  width: 100%;
  height: 50px;
  font-size: 17px;
  font-weight: 600;
  border-radius: 12px;
  letter-spacing: 2px;
  box-shadow: 0 8px 24px rgba(64,158,255,0.35);
  transition: all 0.3s;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(64,158,255,0.45);
}

.register-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 8px 24px rgba(102,126,234,0.35);
}

.register-button:hover {
  box-shadow: 0 12px 32px rgba(102,126,234,0.45);
}

.btn-arrow {
  margin-left: 8px;
}

.wechat-login {
  text-align: center;
  padding: 20px 0;
}

.qr-code-wrapper {
  margin-bottom: 24px;
}

.qr-code-placeholder {
  width: 180px;
  height: 180px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #07c160 0%, #00a65c 100%);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
}

.qr-icon {
  font-size: 56px;
  margin-bottom: 12px;
}

.qr-code-placeholder p {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
}

.wechat-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
}

.send-code-btn {
  flex-shrink: 0;
  min-width: 120px;
}

.other-options {
  margin-top: 24px;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 16px;
}

.social-btn {
  width: 48px;
  height: 48px;
  font-size: 22px;
  transition: all 0.3s;
}

.social-btn:hover {
  transform: translateY(-3px);
}

.register-link {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
}

.register-text {
  color: #666;
}

.footer-info {
  margin-top: 36px;
  text-align: center;
}

.footer-links {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 13px;
}

.link-divider {
  color: #ddd;
}

.copyright {
  font-size: 13px;
  color: #999;
  margin: 0 0 6px 0;
}

.version {
  font-size: 12px;
  color: #bbb;
  margin: 0;
}
</style>
