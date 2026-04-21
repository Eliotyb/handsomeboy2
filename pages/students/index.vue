<template>
  <view class="student-container">
    <!-- 顶部导航栏 -->
    <view class="header">
      <text class="header-title">学生管理</text>
      <button class="add-btn" @click="handleAddStudent">
        <text class="add-btn-text">+ 新增学生</text>
      </button>
    </view>

    <!-- 搜索区域 -->
    <view class="search-section">
      <view class="search-box">
        <image class="search-icon" src="/static/icons/search.png" mode="aspectFit"></image>
        <input
          class="search-input"
          type="text"
          v-model="searchKeyword"
          placeholder="按学生姓名、学号或家长手机号搜索..."
          placeholder-class="search-placeholder"
          @confirm="handleSearch"
          confirm-type="搜索"
        />
      </view>
      <button class="search-btn" @click="handleSearch">搜索</button>
    </view>

    <!-- 筛选标签 -->
    <view class="filter-tabs">
      <scroll-view scroll-x class="filter-scroll">
        <view class="filter-list">
          <view
            class="filter-item"
            :class="{ active: currentFilter === 'all' }"
            @click="handleFilterChange('all')"
          >
            <text class="filter-text">全部</text>
          </view>
          <view
            class="filter-item"
            :class="{ active: currentFilter === 'xiaoyang' }"
            @click="handleFilterChange('xiaoyang')"
          >
            <text class="filter-text">向阳一班</text>
          </view>
          <view
            class="filter-item"
            :class="{ active: currentFilter === 'xiaohua' }"
            @click="handleFilterChange('xiaohua')"
          >
            <text class="filter-text">小花二班</text>
          </view>
          <view
            class="filter-item"
            :class="{ active: currentFilter === 'absent' }"
            @click="handleFilterChange('absent')"
          >
            <text class="filter-text">缺勤状态</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 统计卡片 -->
    <view class="stats-card">
      <view class="stats-left">
        <text class="stats-label">当前总人数</text>
        <view class="stats-value-row">
          <text class="stats-number">{{ totalStudents }}</text>
          <text class="stats-unit">名</text>
        </view>
        <text class="stats-subtitle">今日出勤率: {{ attendanceRate }}%</text>
      </view>
      <image class="stats-icon" src="/static/icons/team.png" mode="aspectFit"></image>
    </view>

    <!-- 学生列表 -->
    <scroll-view
      class="student-list"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onPullDownRefresh"
      @scrolltolower="loadMoreStudents"
    >
      <view class="student-items">
        <view
          class="student-card"
          v-for="(student, index) in studentList"
          :key="student.id"
          @click="handleStudentClick(student)"
        >
          <!-- 学生基本信息 -->
          <view class="card-header">
            <view class="avatar-wrapper">
              <image
                class="student-avatar"
                :src="student.avatar || '/static/images/avatar-default.png'"
                mode="aspectFill"
              ></image>
              <view class="status-badge" :class="student.status">
                <text class="status-text">{{ getStatusText(student.status) }}</text>
              </view>
            </view>

            <view class="info-wrapper">
              <view class="name-row">
                <text class="student-name">{{ student.name }}</text>
                <view class="action-tag" v-if="student.actionTag" :class="student.actionTag.type">
                  <text class="action-tag-text">{{ student.actionTag.text }}</text>
                </view>
              </view>

              <view class="detail-row">
                <text class="detail-label">班级：</text>
                <text class="detail-value">{{ student.className }}</text>
                <text class="detail-divider">·</text>
                <text class="detail-label">ID：</text>
                <text class="detail-value">{{ student.studentId }}</text>
              </view>

              <view class="tag-row">
                <view class="info-tag" v-for="(tag, idx) in student.tags" :key="idx">
                  <text class="tag-text">{{ tag }}</text>
                </view>
              </view>
            </view>

            <view class="more-actions" @click.stop="showActions(student)">
              <text class="more-icon">···</text>
            </view>
          </view>

          <!-- 详细档案按钮 -->
          <view class="archive-btn" @click.stop="viewArchive(student)">
            <text class="archive-btn-text">详细档案</text>
            <image class="arrow-icon" src="/static/icons/arrow-right.png" mode="aspectFit"></image>
          </view>
        </view>

        <!-- 空状态 -->
        <view class="empty-state" v-if="studentList.length === 0 && !isLoading">
          <image class="empty-icon" src="/static/images/empty-student.png" mode="aspectFit"></image>
          <text class="empty-text">暂无学生数据</text>
          <button class="empty-add-btn" @click="handleAddStudent">添加第一位学生</button>
        </view>

        <!-- 加载更多提示 -->
        <view class="load-more" v-if="studentList.length > 0">
          <text class="load-more-text" v-if="isLoadingMore">加载中...</text>
          <text class="load-more-text" v-else-if="noMoreData">— 已经到底了 —</text>
          <text class="load-more-text" v-else>上拉加载更多</text>
        </view>
      </view>
    </scroll-view>

    <!-- 浮动添加按钮 -->
    <view class="fab-button" @click="handleAddStudent">
      <image class="fab-icon" src="/static/icons/add-white.png" mode="aspectFit"></image>
    </view>

    <!-- 底部TabBar占位 -->
    <view class="bottom-placeholder"></view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      searchKeyword: '',
      currentFilter: 'all',
      isRefreshing: false,
      isLoading: false,
      isLoadingMore: false,
      noMoreData: false,
      page: 1,
      pageSize: 10,
      totalStudents: 128,
      attendanceRate: 96.5,
      studentList: [
        {
          id: 1,
          name: '林小明',
          avatar: '',
          className: '向阳一班',
          studentId: '202401',
          status: 'present',
          tags: ['女', '班长'],
          actionTag: null
        },
        {
          id: 2,
          name: '赵美美',
          avatar: '/static/images/avatar-girl.png',
          className: '向阳二班',
          studentId: '2024023',
          status: 'absent',
          tags: ['女'],
          actionTag: { type: 'warning', text: '请假中' }
        },
        {
          id: 3,
          name: '张明明',
          avatar: '/static/images/avatar-boy.png',
          className: '向阳一班',
          studentId: '2024045',
          status: 'present',
          tags: ['男', '副班长'],
          actionTag: { type: 'success', text: '已入园' }
        },
        {
          id: 4,
          name: '李悦',
          avatar: '/static/images/avatar-girl2.png',
          className: '小花二班',
          studentId: '2024012',
          status: 'late',
          tags: ['男', '优秀学员']
        }
      ]
    }
  },

  onLoad() {
    this.loadStudents()
  },

  methods: {
    async loadStudents() {
      if (this.isLoading) return

      this.isLoading = true
      try {
        const res = await uni.request({
          url: '/api/students/list',
          method: 'GET',
          data: {
            page: this.page,
            pageSize: this.pageSize,
            keyword: this.searchKeyword,
            filter: this.currentFilter
          }
        })

        if (res.data.code === 200) {
          const newList = res.data.data.list
          if (this.page === 1) {
            this.studentList = newList
          } else {
            this.studentList = [...this.studentList, ...newList]
          }

          this.totalStudents = res.data.data.total
          this.attendanceRate = res.data.data.attendanceRate
          this.noMoreData = newList.length < this.pageSize
        }
      } catch (error) {
        console.error('加载学生数据失败:', error)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.isLoading = false
      }
    },

    handleSearch() {
      this.page = 1
      this.noMoreData = false
      this.loadStudents()
    },

    handleFilterChange(filter) {
      this.currentFilter = filter
      this.page = 1
      this.noMoreData = false
      this.loadStudents()
    },

    onPullDownRefresh() {
      this.isRefreshing = true
      this.page = 1
      this.loadStudents()
      setTimeout(() => {
        this.isRefreshing = false
      }, 1000)
    },

    loadMoreStudents() {
      if (this.isLoading || this.isLoadingMore || this.noMoreData) return

      this.isLoadingMore = true
      this.page++
      this.loadStudents().finally(() => {
        this.isLoadingMore = false
      })
    },

    handleStudentClick(student) {
      uni.navigateTo({
        url: `/pages/student/detail?id=${student.id}`
      })
    },

    viewArchive(student) {
      uni.navigateTo({
        url: `/pages/student/archive?id=${student.id}`
      })
    },

    handleAddStudent() {
      uni.navigateTo({
        url: '/pages/student/add'
      })
    },

    showActions(student) {
      uni.showActionSheet({
        itemList: ['查看详情', '编辑信息', '联系家长', '考勤记录', '删除学生'],
        success: (res) => {
          switch (res.tapIndex) {
            case 0:
              this.handleStudentClick(student)
              break
            case 1:
              uni.navigateTo({
                url: `/pages/student/edit?id=${student.id}`
              })
              break
            case 2:
              this.callParent(student)
              break
            case 3:
              uni.navigateTo({
                url: `/pages/attendance/record?studentId=${student.id}`
              })
              break
            case 4:
              this.confirmDelete(student)
              break
          }
        }
      })
    },

    callParent(student) {
      uni.makePhoneCall({
        phoneNumber: student.parentPhone || '13800138000'
      })
    },

    confirmDelete(student) {
      uni.showModal({
        title: '确认删除',
        content: `确定要删除学生"${student.name}"吗？此操作不可恢复。`,
        confirmColor: '#ff4d4f',
        success: (res) => {
          if (res.confirm) {
            this.deleteStudent(student.id)
          }
        }
      })
    },

    async deleteStudent(studentId) {
      try {
        uni.showLoading({ title: '删除中...' })
        const res = await uni.request({
          url: `/api/students/${studentId}`,
          method: 'DELETE'
        })

        if (res.data.code === 200) {
          uni.showToast({ title: '删除成功', icon: 'success' })
          this.page = 1
          this.loadStudents()
        }
      } catch (error) {
        console.error('删除失败:', error)
        uni.showToast({ title: '删除失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },

    getStatusText(status) {
      const statusMap = {
        present: '已入园',
        absent: '缺勤',
        late: '迟到'
      }
      return statusMap[status] || '未知'
    }
  }
}
</script>

<style scoped>
.student-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 30rpx;
  background-color: #ffffff;
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.add-btn {
  background-color: #1890ff;
  color: #fff;
  font-size: 26rpx;
  padding: 12rpx 28rpx;
  border-radius: 28rpx;
  border: none;
  display: flex;
  align-items: center;
}

.add-btn-text {
  font-size: 26rpx;
}

.search-section {
  padding: 20rpx 30rpx;
  background-color: #ffffff;
  display: flex;
  gap: 16rpx;
  align-items: center;
}

.search-box {
  flex: 1;
  display: flex;
  align-items: center;
  background-color: #f5f7fa;
  border-radius: 32rpx;
  padding: 16rpx 28rpx;
  border: 2rpx solid transparent;
}

.search-box:focus-within {
  border-color: #1890ff;
  background-color: #fff;
}

.search-icon {
  width: 36rpx;
  height: 36rpx;
  margin-right: 16rpx;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.search-placeholder {
  font-size: 26rpx;
  color: #999;
}

.search-btn {
  background-color: #1890ff;
  color: #fff;
  font-size: 28rpx;
  padding: 16rpx 36rpx;
  border-radius: 32rpx;
  border: none;
  white-space: nowrap;
}

.filter-tabs {
  background-color: #ffffff;
  padding: 20rpx 30rpx;
  border-top: 2rpx solid #f0f0f0;
}

.filter-scroll {
  white-space: nowrap;
}

.filter-list {
  display: inline-flex;
  gap: 20rpx;
}

.filter-item {
  padding: 14rpx 28rpx;
  border-radius: 24rpx;
  background-color: #f5f7fa;
  transition: all 0.3s;
}

.filter-item.active {
  background-color: #1890ff;
}

.filter-text {
  font-size: 26rpx;
  color: #666;
  white-space: nowrap;
}

.filter-item.active .filter-text {
  color: #fff;
  font-weight: 500;
}

.stats-card {
  margin: 20rpx 30rpx;
  background: linear-gradient(135deg, #e6f7ff 0%, #bae7ff 100%);
  border-radius: 20rpx;
  padding: 32rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-left {
  flex: 1;
}

.stats-label {
  font-size: 28rpx;
  color: #666;
  display: block;
  margin-bottom: 12rpx;
}

.stats-value-row {
  display: flex;
  align-items: baseline;
  margin-bottom: 10rpx;
}

.stats-number {
  font-size: 56rpx;
  font-weight: bold;
  color: #1890ff;
}

.stats-unit {
  font-size: 28rpx;
  color: #1890ff;
  margin-left: 8rpx;
}

.stats-subtitle {
  font-size: 24rpx;
  color: #8c8c8c;
}

.stats-icon {
  width: 120rpx;
  height: 120rpx;
  opacity: 0.6;
}

.student-list {
  height: calc(100vh - 700rpx);
  background-color: #f5f7fa;
}

.student-items {
  padding: 0 30rpx;
}

.student-card {
  background-color: #ffffff;
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  align-items: flex-start;
  gap: 24rpx;
  position: relative;
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.student-avatar {
  width: 112rpx;
  height: 112rpx;
  border-radius: 20rpx;
}

.status-badge {
  position: absolute;
  bottom: -8rpx;
  left: 50%;
  transform: translateX(-50%);
  padding: 4rpx 16rpx;
  border-radius: 12rpx;
  min-width: 80rpx;
  text-align: center;
}

.status-badge.present {
  background-color: #e6f7ff;
}

.status-badge.absent {
  background-color: #fff7e6;
}

.status-badge.late {
  background-color: #fff1f0;
}

.status-text {
  font-size: 20rpx;
  font-weight: 500;
}

.status-badge.present .status-text {
  color: #1890ff;
}

.status-badge.absent .status-text {
  color: #fa8c16;
}

.status-badge.late .status-text {
  color: #ff4d4f;
}

.info-wrapper {
  flex: 1;
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 12rpx;
}

.student-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.action-tag {
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
}

.action-tag.success {
  background-color: #f6ffed;
}

.action-tag.warning {
  background-color: #fffbe6;
}

.action-tag-text {
  font-size: 22rpx;
  font-weight: 500;
}

.action-tag.success .action-tag-text {
  color: #52c41a;
}

.action-tag.warning .action-tag-text {
  color: #faad14;
}

.detail-row {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
  flex-wrap: wrap;
}

.detail-label {
  font-size: 24rpx;
  color: #999;
}

.detail-value {
  font-size: 24rpx;
  color: #666;
}

.detail-divider {
  margin: 0 12rpx;
  color: #ddd;
}

.tag-row {
  display: flex;
  gap: 12rpx;
  flex-wrap: wrap;
}

.info-tag {
  padding: 6rpx 16rpx;
  background-color: #f5f7fa;
  border-radius: 8rpx;
}

.tag-text {
  font-size: 22rpx;
  color: #666;
}

.more-actions {
  position: absolute;
  top: 0;
  right: 0;
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.more-icon {
  font-size: 32rpx;
  color: #999;
  font-weight: bold;
}

.archive-btn {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 24rpx;
  padding-top: 24rpx;
  border-top: 2rpx solid #f0f0f0;
}

.archive-btn-text {
  font-size: 28rpx;
  color: #1890ff;
  font-weight: 500;
}

.arrow-icon {
  width: 28rpx;
  height: 28rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
}

.empty-icon {
  width: 240rpx;
  height: 240rpx;
  opacity: 0.5;
  margin-bottom: 32rpx;
}

.empty-text {
  font-size: 30rpx;
  color: #999;
  margin-bottom: 40rpx;
}

.empty-add-btn {
  background-color: #1890ff;
  color: #fff;
  font-size: 28rpx;
  padding: 20rpx 60rpx;
  border-radius: 40rpx;
  border: none;
}

.load-more {
  text-align: center;
  padding: 32rpx 0;
}

.load-more-text {
  font-size: 26rpx;
  color: #999;
}

.fab-button {
  position: fixed;
  right: 40rpx;
  bottom: 180rpx;
  width: 112rpx;
  height: 112rpx;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(24, 144, 255, 0.4);
  z-index: 999;
}

.fab-button:active {
  transform: scale(0.95);
}

.fab-icon {
  width: 56rpx;
  height: 56rpx;
}

.bottom-placeholder {
  height: 120rpx;
}
</style>
