<template>
  <div class="dashboard-container">
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <h2>🏫 幼儿园管理系统</h2>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleUserCommand">
            <div class="user-info">
              <el-avatar :size="36" :src="userInfo?.avatar || ''" />
              <span class="username">{{ userInfo?.nickname || userInfo?.username || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="settings">系统设置</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-badge :value="unreadCount" :max="99" :hidden="unreadCount === 0" class="notification-badge">
            <el-button :icon="Bell" circle @click="$router.push('/messages')" />
          </el-badge>
        </div>
      </el-header>

      <el-main>
        <!-- 统计卡片区域 -->
        <div class="stats-section">
          <div class="section-header-row">
            <h3 class="section-title">📊 园所概况统计</h3>
            <el-date-picker v-model="currentDate" type="date" placeholder="选择日期" size="default" />
          </div>

          <el-row :gutter="20">
            <el-col :xs="24" :sm="8" v-for="(stat, index) in statsData" :key="index">
              <el-card shadow="hover" class="stat-card" @click="handleStatClick(stat)">
                <div class="stat-content">
                  <div class="stat-icon" :style="{ background: stat.color }">
                    <span>{{ stat.icon }}</span>
                  </div>
                  <div class="stat-info">
                    <p class="stat-label">{{ stat.label }}</p>
                    <h2 class="stat-value">{{ stat.value }}<small>{{ stat.unit }}</small></h2>
                    <p v-if="stat.subText" class="stat-sub">{{ stat.subText }}</p>
                  </div>
                  <el-tag v-if="stat.growth !== undefined" type="success" size="small" effect="dark">
                    {{ stat.growth > 0 ? '+' : '' }}{{ stat.growth }}%
                  </el-tag>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 常用功能区 -->
        <div class="functions-section">
          <h3 class="section-title">⚡ 常用功能</h3>
          <el-row :gutter="[20, 20]">
            <el-col :xs="12" :sm="8" :md="4" v-for="(func, index) in functionList" :key="index">
              <el-card shadow="hover" class="function-card" @click="handleFunctionClick(func)">
                <div class="function-item">
                  <div class="function-icon" :style="{ background: func.bgColor }">
                    <span>{{ func.icon }}</span>
                  </div>
                  <p class="function-name">{{ func.name }}</p>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <el-row :gutter="20">
          <!-- 今日待办 -->
          <el-col :xs="24" :md="12">
            <el-card class="todo-card" shadow="never">
              <template #header>
                <div class="card-header-custom">
                  <span>📋 今日待办</span>
                  <el-button type="primary" link @click="handleViewAllTodos">查看全部 →</el-button>
                </div>
              </template>
              <div v-for="(todo, index) in todoList" :key="index" class="todo-item" @click="handleTodoClick(todo)">
                <div class="todo-icon" :style="{ background: todo.iconBg }">
                  <span>{{ todo.icon }}</span>
                </div>
                <div class="todo-content">
                  <h4>{{ todo.title }}</h4>
                  <p>{{ todo.description }}</p>
                </div>
                <el-button v-if="todo.action" type="primary" size="small" round @click.stop="handleTodoAction(todo)">
                  {{ todo.action }}
                </el-button>
                <span v-else-if="todo.time" class="todo-time">{{ todo.time }}</span>
              </div>
            </el-card>
          </el-col>

          <!-- 最新通知 -->
          <el-col :xs="24" :md="12">
            <el-card class="notice-card" shadow="never">
              <template #header>
                <div class="card-header-custom">
                  <span>🔔 最新通知</span>
                  <el-button type="primary" link @click="$router.push('/messages')">查看全部 →</el-button>
                </div>
              </template>
              <div v-for="(notice, index) in noticeList" :key="index" class="notice-item" @click="handleNoticeClick(notice)">
                <el-tag :type="notice.tagType" size="small" effect="dark">{{ notice.tag }}</el-tag>
                <div class="notice-content">
                  <h4>{{ notice.title }}</h4>
                  <p>{{ notice.description }}</p>
                  <div class="notice-meta">
                    <span>⏰ {{ notice.time }}</span>
                    <span v-if="notice.views">👁 {{ notice.views }} 已阅</span>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 快捷操作栏 -->
        <div class="quick-actions">
          <el-button type="primary" size="large" @click="handleRefreshData">
            🔄 刷新数据
          </el-button>
          <el-button size="large" @click="handleExportReport">
            📊 导出报表
          </el-button>
          <el-button size="large" @click="handlePrintPage">
            🖨️ 打印页面
          </el-button>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { dashboardApi, studentApi, messageApi } from '../api/request'
import { useAuthStore } from '../store/auth'

const router = useRouter()
const auth = useAuthStore()

const userInfo = computed(() => auth.state.userInfo)
const unreadCount = ref(12)
const currentDate = ref(new Date())

const statsData = ref([
  { icon: '👨‍🎓', label: '在园学生数', value: 0, unit: '位', color: '#E6F7FF', growth: 2.4 },
  { icon: '✅', label: '今日出勤率', value: 0, unit: '%', color: '#FFF7E6', subText: '较昨日提升1.2%' },
  { icon: '👩‍🏫', label: '教师人数', value: 42, unit: '位', color: '#F6FFED' }
])

const functionList = ref([
  { name: '学生档案', icon: '📁', bgColor: '#E3F2FD', path: '/students', desc: '管理学生基本信息、家长联系方式等' },
  { name: '考勤打卡', icon: '⏰', bgColor: '#FFF3E0', path: '#', desc: '每日学生入园离园考勤记录' },
  { name: '班级圈', icon: '💬', bgColor: '#F3E5F5', path: '/moments', desc: '发布班级动态、精彩瞬间分享' },
  { name: '通知发布', icon: '📢', bgColor: '#FFEBEE', path: '#', desc: '向家长发送各类通知公告' },
  { name: '食谱管理', icon: '🍎', bgColor: '#E8F5E9', path: '#', desc: '制定每周营养食谱计划' },
  { name: '健康上报', icon: '🏥', bgColor: '#E0F7FA', path: '#', desc: '记录学生健康状况和晨检数据' }
])

const todoList = ref([
  { id: 1, icon: '📊', title: '晨检数据汇总', description: '请于 10:00 前提交今日体检结果', action: '去处理', iconBg: '#FFF7E6', status: 'pending' },
  { id: 2, icon: '💬', title: '家长消息回复', description: '王小明家长询问关于下周活动安排的问题', time: '10:45 AM', iconBg: '#E6F7FF', status: 'pending' },
  { id: 3, icon: '✅', title: '下周食谱审批', description: '已提交等待审核通过', iconBg: '#F6FFED', status: 'done' }
])

const noticeList = ref([
  { id: 1, tag: '重要', tagType: 'danger', title: '关于冬季流感预防工作的通知', description: '请各班加强门卫，定期消毒教室及玩具...', time: '1分钟前', views: 124 },
  { id: 2, tag: '教务', tagType: '', title: '2023秋季运动会颁奖典礼安排', description: '定于本周五下午3:00在操场举行...', time: '2小时前', views: null }
])

onMounted(() => {
  loadDashboardData()
})

const loadDashboardData = async () => {
  try {
    const res = await dashboardApi.getStats()
    if (res.data) {
      statsData.value[0].value = res.data.totalStudents
      statsData.value[1].value = res.data.attendanceRate
      statsData.value[2].value = res.data.totalTeachers
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.warning('加载统计数据失败，使用默认值')
  }
}

const handleRefreshData = () => {
  ElMessage.info('正在刷新数据...')
  loadDashboardData()
}

const handleUserCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定退出',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    auth.logout()
    ElMessage.success('已安全退出登录')
    router.push('/login')
  }).catch(() => {})
}

const handleStatClick = (stat) => {
  if (stat.label.includes('学生')) {
    router.push('/students')
  } else if (stat.label.includes('教师')) {
    ElMessage.info('教师管理功能开发中...')
  } else {
    ElMessage.info(`${stat.label} 详情`)
  }
}

const handleFunctionClick = (func) => {
  if (!func.path || func.path === '#') {
    ElMessage.info(`${func.name}功能开发中...`)
    return
  }

  if (auth.checkPermission('*:*:*') || auth.checkPermission(func.permission)) {
    router.push(func.path)
  } else {
    ElMessage.warning('您没有访问该功能的权限')
  }
}

const handleTodoClick = (todo) => {
  ElMessage.info(`查看待办: ${todo.title}`)
}

const handleTodoAction = (todo) => {
  if (todo.title === '晨检数据汇总') {
    router.push('/health')
  } else {
    ElMessage.info(`处理待办: ${todo.title}`)
  }
}

const handleViewAllTodos = () => {
  ElMessage.info('跳转到待办事项列表...')
}

const handleNoticeClick = (notice) => {
  router.push({ path: '/messages', query: { noticeId: notice.id } })
}

const handleExportReport = () => {
  ElMessage.success('正在生成报表，请稍候...')
  setTimeout(() => {
    ElNotification({
      title: '导出成功',
      message: '园所运营报告已导出到下载目录',
      type: 'success',
      duration: 3000
    })
  }, 1500)
}

const handlePrintPage = () => {
  window.print()
}
</script>

<style scoped>
.dashboard-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background-color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  padding: 0 24px;
  height: 60px;
}

.header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: all 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.username {
  font-size: 14px;
  font-weight: 500;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-badge {
  margin-right: 8px;
}

.section-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 20px 0;
  color: #333;
}

.stats-section {
  margin-bottom: 28px;
}

.stat-card {
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-label {
  color: #666;
  font-size: 13px;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 30px;
  font-weight: bold;
  color: #333;
  margin: 0;
}

.stat-value small {
  font-size: 14px;
  color: #666;
  font-weight: normal;
  margin-left: 4px;
}

.stat-sub {
  color: #999;
  font-size: 12px;
  margin-top: 4px;
}

.functions-section {
  margin-bottom: 28px;
}

.function-card {
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
}

.function-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
}

.function-item {
  padding: 18px 10px;
}

.function-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-bottom: 10px;
}

.function-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  margin: 0;
}

.todo-card, .notice-card {
  margin-bottom: 0;
  height: 100%;
}

.card-header-custom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 15px;
}

.todo-item, .notice-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.2s;
}

.todo-item:last-child, .notice-item:last-child {
  border-bottom: none;
}

.todo-item:hover, .notice-item:hover {
  background-color: #fafafa;
  padding-left: 12px;
  padding-right: 12px;
  border-radius: 8px;
}

.todo-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.todo-content, .notice-content {
  flex: 1;
  min-width: 0;
}

.todo-content h4, .notice-content h4 {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 6px 0;
  color: #333;
}

.todo-content p, .notice-content p {
  font-size: 13px;
  color: #666;
  margin: 0;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.todo-time {
  font-size: 12px;
  color: #999;
  flex-shrink: 0;
}

.notice-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  font-size: 12px;
  color: #999;
}

.quick-actions {
  display: flex;
  gap: 12px;
  margin-top: 28px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  justify-content: center;
}
</style>
