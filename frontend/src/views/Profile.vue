<template>
  <div class="profile-container">
    <!-- 顶部导航 -->
    <div class="profile-header">
      <el-button :icon="ArrowLeft" @click="$router.back()" circle />
      <h2>个人中心</h2>
      <div style="width: 32px"></div>
    </div>

    <!-- 用户信息卡片 -->
    <div class="user-card">
      <div class="avatar-section">
        <el-avatar :size="80" :src="userInfo.avatar || defaultAvatar" />
        <el-button type="primary" size="small" round @click="showAvatarDialog = true">
          更换头像
        </el-button>
      </div>

      <div class="info-section">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
          <el-descriptions-item label="昵称">
            <el-input v-if="isEditing" v-model="editForm.nickname" size="small" />
            <span v-else>{{ userInfo.nickname }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="邮箱">
            <el-input v-if="isEditing" v-model="editForm.email" size="small" />
            <span v-else>{{ userInfo.email || '未设置' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="手机号">
            <el-input v-if="isEditing" v-model="editForm.phone" size="small" />
            <span v-else>{{ userInfo.phone || '未设置' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="性别">
            <el-select v-if="isEditing" v-model="editForm.gender" size="small">
              <el-option label="男" value="1" />
              <el-option label="女" value="2" />
              <el-option label="未知" value="0" />
            </el-select>
            <span v-else>{{ genderText }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="roleType">{{ roleText }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatTime(userInfo.createTime) }}</el-descriptions-item>
        </el-descriptions>

        <div class="action-buttons">
          <el-button v-if="!isEditing" type="primary" @click="startEdit">编辑资料</el-button>
          <template v-else>
            <el-button type="success" @click="saveProfile" :loading="saving">保存修改</el-button>
            <el-button @click="cancelEdit">取消</el-button>
          </template>
        </div>
      </div>
    </div>

    <!-- 安全设置 -->
    <div class="section-card">
      <h3>🔒 安全设置</h3>
      <div class="security-items">
        <div class="security-item">
          <div class="item-info">
            <el-icon><Lock /></el-icon>
            <span>登录密码</span>
          </div>
          <el-button type="primary" link @click="showPasswordDialog = true">修改密码</el-button>
        </div>
      </div>
    </div>

    <!-- 统计信息 -->
    <div class="section-card">
      <h3>📊 我的统计</h3>
      <el-row :gutter="20">
        <el-col :span="8">
          <div class="stat-item">
            <div class="stat-number">128</div>
            <div class="stat-label">登录次数</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-item">
            <div class="stat-number">15</div>
            <div class="stat-label">发布动态</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-item">
            <div class="stat-number">42</div>
            <div class="stat-label">收到消息</div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="400px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="changePassword" :loading="changingPwd">确认修改</el-button>
      </template>
    </el-dialog>

    <!-- 头像上传对话框 -->
    <el-dialog v-model="showAvatarDialog" title="更换头像" width="400px">
      <div class="avatar-upload">
        <el-upload
          action="#"
          :auto-upload="false"
          :show-file-list="false"
          accept="image/*"
          @change="handleAvatarChange"
        >
          <el-avatar :size="120" :src="previewAvatar || userInfo.avatar || defaultAvatar" />
          <div class="upload-tip">点击上传新头像</div>
        </el-upload>
      </div>
      <template #footer>
        <el-button @click="showAvatarDialog = false">取消</el-button>
        <el-button type="primary" @click="uploadAvatar" :loading="uploading">确认上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Lock, StarFilled, Star } from '@element-plus/icons-vue'
import { useAuthStore } from '../store/auth'

const auth = useAuthStore()
const userInfo = computed(() => auth.state.userInfo || {})
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const isEditing = ref(false)
const saving = ref(false)
const showPasswordDialog = ref(false)
const showAvatarDialog = ref(false)
const changingPwd = ref(false)
const uploading = ref(false)
const previewAvatar = ref('')

const editForm = reactive({
  nickname: '',
  email: '',
  phone: '',
  gender: '0'
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度在6-30个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const passwordFormRef = ref(null)

const genderText = computed(() => {
  const map = { '0': '未知', '1': '男', '2': '女' }
  return map[userInfo.value.gender] || '未知'
})

const roleType = computed(() => {
  const map = { admin: 'danger', teacher: 'warning', parent: '' }
  return map[userInfo.value.role] || ''
})

const roleText = computed(() => {
  const map = { admin: '管理员', teacher: '教师', parent: '家长' }
  return map[userInfo.value.role] || '用户'
})

const startEdit = () => {
  editForm.nickname = userInfo.value.nickname || ''
  editForm.email = userInfo.value.email || ''
  editForm.phone = userInfo.value.phone || ''
  editForm.gender = userInfo.value.gender || '0'
  isEditing.value = true
}

const cancelEdit = () => {
  isEditing.value = false
}

const saveProfile = async () => {
  saving.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 500))
    auth.login(auth.state.token, {
      ...userInfo.value,
      ...editForm
    })
    ElMessage.success('个人信息更新成功')
    isEditing.value = false
  } catch (error) {
    ElMessage.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return

    changingPwd.value = true
    try {
      await new Promise(resolve => setTimeout(resolve, 800))
      ElMessage.success('密码修改成功，请重新登录')
      showPasswordDialog.value = false
      auth.logout()
      setTimeout(() => {
        window.location.href = '/login'
      }, 1000)
    } catch (error) {
      ElMessage.error('密码修改失败')
    } finally {
      changingPwd.value = false
    }
  })
}

const handleAvatarChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    previewAvatar.value = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

const uploadAvatar = async () => {
  uploading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 800))
    ElMessage.success('头像更新成功')
    showAvatarDialog.value = false
  } catch (error) {
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 20px;
}

.profile-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.profile-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.user-card {
  margin: -20px 20px 20px;
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.info-section {
  margin-top: 20px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.section-card {
  margin: 0 20px 20px;
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.section-card h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #303133;
}

.security-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.item-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
}

.stat-item {
  text-align: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.avatar-upload {
  display: flex;
  justify-content: center;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.upload-tip {
  font-size: 13px;
  color: #909399;
}
</style>
