<template>
  <view class="container">
    <!-- 顶部标题栏 -->
    <view class="header">
      <text class="header-title">幼儿园管理</text>
      <view class="header-right">
        <image class="icon-notification" src="/static/icons/notification.png" mode="aspectFit"></image>
        <image class="avatar" src="/static/images/avatar-default.png" mode="aspectFill"></image>
      </view>
    </view>

    <!-- 园所概况统计 -->
    <view class="stats-section">
      <view class="stats-header">
        <text class="stats-title">园所概况统计</text>
        <text class="stats-date">{{ currentDate }}</text>
      </view>

      <view class="stats-grid">
        <view class="stat-card">
          <image class="stat-icon" src="/static/icons/students.png" mode="aspectFit"></image>
          <view class="stat-info">
            <text class="stat-label">在园学生数</text>
            <view class="stat-value-row">
              <text class="stat-value">{{ statsData.totalStudents }}</text>
              <text class="stat-unit">位</text>
            </view>
          </view>
          <view class="stat-trend positive">
            <text class="trend-text">+{{ statsData.studentGrowth }}%</text>
          </view>
        </view>

        <view class="stat-card">
          <image class="stat-icon orange" src="/static/icons/attendance.png" mode="aspectFit"></image>
          <view class="stat-info">
            <text class="stat-label">今日出勤率</text>
            <view class="stat-value-row">
              <text class="stat-value">{{ statsData.attendanceRate }}</text>
              <text class="stat-unit">%</text>
            </view>
          </view>
        </view>

        <view class="stat-card">
          <image class="stat-icon blue" src="/static/icons/teachers.png" mode="aspectFit"></image>
          <view class="stat-info">
            <text class="stat-label">教师人数</text>
            <view class="stat-value-row">
              <text class="stat-value">{{ statsData.totalTeachers }}</text>
              <text class="stat-unit">位</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 常用功能 -->
    <view class="functions-section">
      <text class="section-title">常用功能</text>
      <view class="functions-grid">
        <view class="function-item" v-for="(item, index) in functionList" :key="index" @click="handleFunctionClick(item)">
          <view class="function-icon-wrapper" :style="{ background: item.bgColor }">
            <image class="function-icon" :src="item.icon" mode="aspectFit"></image>
          </view>
          <text class="function-name">{{ item.name }}</text>
        </view>
      </view>
    </view>

    <!-- 今日待办 -->
    <view class="todo-section">
      <view class="todo-header">
        <text class="section-title">今日待办</text>
        <text class="view-all" @click="viewAllTodos">查看全部</text>
      </view>
      <view class="todo-list">
        <view class="todo-item" v-for="(todo, index) in todoList" :key="index">
          <view class="todo-icon-wrapper" :class="todo.type">
            <image class="todo-icon" :src="todo.icon" mode="aspectFit"></image>
          </view>
          <view class="todo-content">
            <text class="todo-title">{{ todo.title }}</text>
            <text class="todo-desc">{{ todo.description }}</text>
          </view>
          <view class="todo-action" v-if="todo.action">
            <text class="action-btn" @click="handleTodoAction(todo)">{{ todo.action }}</text>
          </view>
          <text class="todo-time" v-if="todo.time">{{ todo.time }}</text>
        </view>
      </view>
    </view>

    <!-- 最新通知 -->
    <view class="notice-section">
      <text class="section-title">最新通知</text>
      <view class="notice-list">
        <view class="notice-item" v-for="(notice, index) in noticeList" :key="index" @click="handleNoticeClick(notice)">
          <view class="notice-tag" :class="notice.tagType">
            <text class="tag-text">{{ notice.tag }}</text>
          </view>
          <view class="notice-content">
            <text class="notice-title">{{ notice.title }}</text>
            <text class="notice-desc">{{ notice.description }}</text>
            <view class="notice-meta">
              <text class="notice-time">{{ notice.time }}</text>
              <text class="notice-views" v-if="notice.views">👁 {{ notice.views }} 已阅</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      currentDate: '2023年10月24日',
      statsData: {
        totalStudents: 328,
        studentGrowth: 2.4,
        attendanceRate: 96.5,
        totalTeachers: 42
      },
      functionList: [
        { name: '学生档案', icon: '/static/icons/student-archive.png', bgColor: '#E3F2FD', path: '/pages/students/index' },
        { name: '考勤打卡', icon: '/static/icons/clock-in.png', bgColor: '#FFF3E0', path: '/pages/attendance/index' },
        { name: '班级圈', icon: '/static/icons/class-circle.png', bgColor: '#F3E5F5', path: '/pages/circle/index' },
        { name: '通知发布', icon: '/static/icons/notice.png', bgColor: '#FFEBEE', path: '/pages/notice/publish' },
        { name: '食谱管理', icon: '/static/icons/recipe.png', bgColor: '#E8F5E9', path: '/pages/recipe/index' },
        { name: '健康上报', icon: '/static/icons/health.png', bgColor: '#E0F7FA', path: '/pages/health/index' }
      ],
      todoList: [
        {
          type: 'warning',
          icon: '/static/icons/todo-data.png',
          title: '晨检数据汇总',
          description: '请于 10:00 前提交今日体检结果',
          action: '去处理'
        },
        {
          type: 'message',
          icon: '/static/icons/todo-message.png',
          title: '家长消息回复',
          description: '王小明家长询问关于下周活动安排的问题',
          time: '10:45 AM'
        },
        {
          type: 'success',
          icon: '/static/icons/todo-check.png',
          title: '下周食谱审批',
          description: '已提交等待审核通过'
        }
      ],
      noticeList: [
        {
          tag: '重要',
          tagType: 'important',
          title: '关于冬季流感预防工作的通知',
          description: '请各班加强门卫，定期消毒教室及玩具，请各位家长配合...',
          time: '1分钟前',
          views: 124
        },
        {
          tag: '教务',
          tagType: 'normal',
          title: '2023秋季运动会颁奖典礼安排',
          description: '定于本周五下午3:00在操场举行运动会闭幕式及颁奖仪式，请全体师生参加。',
          time: '2小时前'
        }
      ]
    }
  },

  onLoad() {
    this.loadDashboardData()
  },

  onPullDownRefresh() {
    this.loadDashboardData()
    setTimeout(() => {
      uni.stopPullDownRefresh()
    }, 1000)
  },

  methods: {
    async loadDashboardData() {
      try {
        uni.showLoading({ title: '加载中...' })
        const res = await uni.request({
          url: '/api/dashboard/stats',
          method: 'GET'
        })
        if (res.data.code === 200) {
          this.statsData = res.data.data
        }
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        uni.hideLoading()
      }
    },

    handleFunctionClick(item) {
      uni.navigateTo({
        url: item.path
      })
    },

    viewAllTodos() {
      uni.navigateTo({
        url: '/pages/todo/list'
      })
    },

    handleTodoAction(todo) {
      if (todo.title === '晨检数据汇总') {
        uni.navigateTo({
          url: '/pages/health/check'
        })
      }
    },

    handleNoticeClick(notice) {
      uni.navigateTo({
        url: `/pages/notice/detail?id=${notice.id}`
      })
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 120rpx;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  background-color: #ffffff;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.icon-notification {
  width: 44rpx;
  height: 44rpx;
}

.avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
}

.stats-section {
  margin: 20rpx 30rpx;
  background-color: #ffffff;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.stats-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.stats-date {
  font-size: 26rpx;
  color: #999;
}

.stats-grid {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.stat-card {
  display: flex;
  align-items: center;
  background-color: #f8f9fa;
  padding: 24rpx;
  border-radius: 16rpx;
  position: relative;
}

.stat-icon {
  width: 80rpx;
  height: 80rpx;
  margin-right: 24rpx;
}

.stat-icon.orange {
  filter: hue-rotate(340deg);
}

.stat-icon.blue {
  filter: hue-rotate(200deg);
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 26rpx;
  color: #666;
  display: block;
  margin-bottom: 8rpx;
}

.stat-value-row {
  display: flex;
  align-items: baseline;
}

.stat-value {
  font-size: 48rpx;
  font-weight: bold;
  color: #333;
}

.stat-unit {
  font-size: 26rpx;
  color: #666;
  margin-left: 8rpx;
}

.stat-trend {
  position: absolute;
  top: 24rpx;
  right: 24rpx;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
  font-size: 24rpx;
}

.stat-trend.positive {
  background-color: #e8f5e9;
  color: #4caf50;
}

.trend-text {
  font-weight: 500;
}

.functions-section {
  margin: 20rpx 30rpx;
  background-color: #ffffff;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
  display: block;
}

.functions-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 30rpx;
}

.function-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.function-icon-wrapper {
  width: 100rpx;
  height: 100rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.function-icon {
  width: 56rpx;
  height: 56rpx;
}

.function-name {
  font-size: 26rpx;
  color: #333;
  text-align: center;
}

.todo-section {
  margin: 20rpx 30rpx;
  background-color: #ffffff;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.todo-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.view-all {
  font-size: 26rpx;
  color: #1890ff;
}

.todo-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.todo-item {
  display: flex;
  align-items: center;
  padding: 24rpx;
  background-color: #fafafa;
  border-radius: 16rpx;
  gap: 20rpx;
}

.todo-icon-wrapper {
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.todo-icon-wrapper.warning {
  background-color: #fff3e0;
}

.todo-icon-wrapper.message {
  background-color: #e3f2fd;
}

.todo-icon-wrapper.success {
  background-color: #e8f5e9;
}

.todo-icon {
  width: 48rpx;
  height: 48rpx;
}

.todo-content {
  flex: 1;
  min-width: 0;
}

.todo-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
  display: block;
  margin-bottom: 8rpx;
}

.todo-desc {
  font-size: 24rpx;
  color: #666;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.todo-action {
  flex-shrink: 0;
}

.action-btn {
  padding: 10rpx 24rpx;
  background-color: #1890ff;
  color: #fff;
  font-size: 24rpx;
  border-radius: 24rpx;
  white-space: nowrap;
}

.todo-time {
  font-size: 24rpx;
  color: #999;
  flex-shrink: 0;
}

.notice-section {
  margin: 20rpx 30rpx;
  background-color: #ffffff;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.notice-item {
  display: flex;
  gap: 20rpx;
  padding: 24rpx;
  background-color: #fafafa;
  border-radius: 16rpx;
}

.notice-tag {
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
  font-size: 22rpx;
  font-weight: 500;
  flex-shrink: 0;
  height: fit-content;
}

.notice-tag.important {
  background-color: #ffebee;
  color: #c62828;
}

.notice-tag.normal {
  background-color: #e3f2fd;
  color: #1565c0;
}

.tag-text {
  white-space: nowrap;
}

.notice-content {
  flex: 1;
  min-width: 0;
}

.notice-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
  display: block;
  margin-bottom: 12rpx;
}

.notice-desc {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 12rpx;
}

.notice-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notice-time {
  font-size: 24rpx;
  color: #999;
}

.notice-views {
  font-size: 24rpx;
  color: #999;
}
</style>
