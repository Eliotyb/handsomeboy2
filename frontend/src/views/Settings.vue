<template>
  <div class="settings-container">
    <!-- 顶部导航 -->
    <div class="settings-header">
      <el-button :icon="ArrowLeft" @click="$router.back()" circle />
      <h2>系统设置</h2>
      <div style="width: 32px"></div>
    </div>

    <!-- 设置列表 -->
    <div class="settings-list">
      <!-- 基本设置 -->
      <div class="setting-group">
        <div class="group-title">基本设置</div>

        <div class="setting-item" @click="showThemeDialog = true">
          <div class="item-left">
            <el-icon :size="20"><Brush /></el-icon>
            <span>主题设置</span>
          </div>
          <div class="item-right">
            <span class="item-value">{{ currentTheme }}</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="setting-item" @click="toggleLanguage">
          <div class="item-left">
            <el-icon :size="20"><ChatDotRound /></el-icon>
            <span>语言设置</span>
          </div>
          <div class="item-right">
            <span class="item-value">{{ currentLanguage }}</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><Bell /></el-icon>
            <span>消息通知</span>
          </div>
          <div class="item-right">
            <el-switch v-model="settings.notification" @change="saveSettings" />
          </div>
        </div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><Microphone /></el-icon>
            <span>声音提醒</span>
          </div>
          <div class="item-right">
            <el-switch v-model="settings.sound" @change="saveSettings" />
          </div>
        </div>
      </div>

      <!-- 显示设置 -->
      <div class="setting-group">
        <div class="group-title">显示设置</div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><Monitor /></el-icon>
            <span>字体大小</span>
          </div>
          <div class="item-right">
            <el-select v-model="settings.fontSize" size="small" style="width: 100px" @change="saveSettings">
              <el-option label="小" value="small" />
              <el-option label="中" value="medium" />
              <el-option label="大" value="large" />
            </el-select>
          </div>
        </div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><Grid /></el-icon>
            <span>列表显示数量</span>
          </div>
          <div class="item-right">
            <el-input-number
              v-model="settings.pageSize"
              :min="5"
              :max="50"
              :step="5"
              size="small"
              style="width: 100px"
              @change="saveSettings"
            />
          </div>
        </div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><Picture /></el-icon>
            <span>图片自动加载</span>
          </div>
          <div class="item-right">
            <el-switch v-model="settings.autoLoadImage" @change="saveSettings" />
          </div>
        </div>
      </div>

      <!-- 隐私与安全 -->
      <div class="setting-group">
        <div class="group-title">隐私与安全</div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><Lock /></el-icon>
            <span>修改密码</span>
          </div>
          <div class="item-right">
            <el-button type="primary" link size="small" @click="$router.push('/profile')">
              去修改
            </el-button>
          </div>
        </div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><Shield /></el-icon>
            <span>登录设备管理</span>
          </div>
          <div class="item-right">
            <span class="item-value">2台设备</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><View /></el-icon>
            <span>隐私模式</span>
          </div>
          <div class="item-right">
            <el-switch v-model="settings.privacyMode" @change="saveSettings" />
          </div>
        </div>
      </div>

      <!-- 数据管理 -->
      <div class="setting-group">
        <div class="group-title">数据管理</div>

        <div class="setting-item" @click="clearCache">
          <div class="item-left">
            <el-icon :size="20"><Delete /></el-icon>
            <span>清除缓存</span>
          </div>
          <div class="item-right">
            <span class="item-value cache-size">{{ cacheSize }}</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="setting-item" @click="exportData">
          <div class="item-left">
            <el-icon :size="20"><Download /></el-icon>
            <span>导出数据</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="setting-item danger" @click="confirmReset">
          <div class="item-left">
            <el-icon :size="20"><Warning /></el-icon>
            <span>恢复默认设置</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 关于 -->
      <div class="setting-group">
        <div class="group-title">关于</div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><InfoFilled /></el-icon>
            <span>系统版本</span>
          </div>
          <div class="item-right">
            <span class="item-value">v4.8.2 (LTS)</span>
          </div>
        </div>

        <div class="setting-item" @click="checkUpdate">
          <div class="item-left">
            <el-icon :size="20"><Refresh /></el-icon>
            <span>检查更新</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><Document /></el-icon>
            <span>用户协议</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="setting-item">
          <div class="item-left">
            <el-icon :size="20"><Reading /></el-icon>
            <span>隐私政策</span>
          </div>
          <div class="item-right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 退出登录 -->
      <div class="logout-section">
        <el-button type="danger" round long @click="handleLogout" style="width: 100%">
          退出登录
        </el-button>
      </div>

      <!-- 版本信息 -->
      <div class="version-info">
        <p>© 2024 KindiCare 教育集团. 版权所有.</p>
        <p>系统版本 4.8.2 (LTS)</p>
      </div>
    </div>

    <!-- 主题选择对话框 -->
    <el-dialog v-model="showThemeDialog" title="选择主题" width="300px">
      <div class="theme-options">
        <div
          v-for="theme in themes"
          :key="theme.value"
          class="theme-option"
          :class="{ active: settings.theme === theme.value }"
          @click="selectTheme(theme.value)"
        >
          <div class="theme-preview" :style="{ background: theme.gradient }"></div>
          <span>{{ theme.label }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  ArrowRight,
  Brush,
  ChatDotRound,
  Bell,
  Microphone,
  Monitor,
  Grid,
  Picture,
  Lock,
  Shield,
  View,
  Delete,
  Download,
  Warning,
  InfoFilled,
  Refresh,
  Document,
  Reading
} from '@element-plus/icons-vue'
import { useAuthStore } from '../store/auth'

const auth = useAuthStore()

const showThemeDialog = ref(false)

const settings = reactive({
  theme: 'default',
  language: 'zh-CN',
  notification: true,
  sound: true,
  fontSize: 'medium',
  pageSize: 10,
  autoLoadImage: true,
  privacyMode: false
})

const themes = [
  { label: '默认蓝', value: 'default', gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { label: '清新绿', value: 'green', gradient: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)' },
  { label: '活力橙', value: 'orange', gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { label: '深邃紫', value: 'purple', gradient: 'linear-gradient(135deg, #4A00E0 0%, #8E2DE2 100%)' }
]

const currentTheme = computed(() => {
  const theme = themes.find(t => t.value === settings.theme)
  return theme ? theme.label : '默认蓝'
})

const currentLanguage = computed(() => {
  return settings.language === 'zh-CN' ? '简体中文' : 'English'
})

const cacheSize = computed(() => {
  return '12.5 MB'
})

const saveSettings = () => {
  localStorage.setItem('user_settings', JSON.stringify(settings))
  ElMessage.success('设置已保存')
}

const toggleLanguage = () => {
  settings.language = settings.language === 'zh-CN' ? 'en-US' : 'zh-CN'
  saveSettings()
}

const selectTheme = (theme) => {
  settings.theme = theme
  saveSettings()
  showThemeDialog.value = false
  document.documentElement.style.setProperty('--primary-color', getThemeColor(theme))
}

const getThemeColor = (theme) => {
  const colors = {
    default: '#667eea',
    green: '#11998e',
    orange: '#f5576c',
    purple: '#4A00E0'
  }
  return colors[theme] || '#667eea'
}

const clearCache = () => {
  ElMessageBox.confirm('确定要清除所有缓存数据吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.clear()
    sessionStorage.clear()
    ElMessage.success('缓存已清除')
  }).catch(() => {})
}

const exportData = () => {
  ElMessage.info('数据导出功能开发中...')
}

const confirmReset = () => {
  ElMessageBox.confirm('确定要恢复默认设置吗？所有自定义配置将丢失。', '警告', {
    confirmButtonText: '确定重置',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    Object.assign(settings, {
      theme: 'default',
      language: 'zh-CN',
      notification: true,
      sound: true,
      fontSize: 'medium',
      pageSize: 10,
      autoLoadImage: true,
      privacyMode: false
    })
    saveSettings()
    ElMessage.success('已恢复默认设置')
  }).catch(() => {})
}

const checkUpdate = () => {
  ElMessage.info('当前已是最新版本')
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定退出',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    auth.logout()
    window.location.href = '/login'
  }).catch(() => {})
}
</script>

<style scoped>
.settings-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 80px;
}

.settings-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.settings-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.settings-list {
  padding-top: 10px;
}

.setting-group {
  margin-bottom: 16px;
}

.group-title {
  padding: 16px 20px 8px;
  font-size: 14px;
  color: #909399;
  font-weight: 500;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: white;
  cursor: pointer;
  transition: background-color 0.2s;
}

.setting-item:hover {
  background: #f5f7fa;
}

.setting-item + .setting-item {
  border-top: 1px solid #f0f0f0;
}

.item-left {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  color: #303133;
}

.item-right {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #909399;
}

.item-value {
  font-size: 13px;
  color: #909399;
}

.cache-size {
  color: #f56c6c;
}

.setting-item.danger .item-left {
  color: #f56c6c;
}

.logout-section {
  padding: 20px;
  margin-top: 20px;
}

.version-info {
  text-align: center;
  padding: 20px;
  color: #c0c4cc;
  font-size: 12px;
  line-height: 1.8;
}

.theme-options {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  padding: 10px 0;
}

.theme-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border: 2px solid transparent;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.theme-option:hover {
  border-color: #e0e0e0;
}

.theme-option.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.theme-preview {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.theme-option span {
  font-size: 13px;
  color: #606266;
}
</style>
