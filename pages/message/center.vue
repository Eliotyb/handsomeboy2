<template>
  <view class="message-container">
    <!-- 顶部导航 -->
    <view class="header">
      <text class="header-title">消息中心</text>
    </view>

    <!-- 副标题 -->
    <view class="subtitle">
      <text class="subtitle-text">查看园所动态、班级通知及家长长沟消息</text>
    </view>

    <!-- 消息分类标签 -->
    <view class="category-tabs">
      <view
        class="tab-item"
        :class="{ active: currentTab === 'all' }"
        @click="switchTab('all')"
      >
        <image class="tab-icon" src="/static/icons/message-all.png" mode="aspectFit"></image>
        <text class="tab-text">全部消息</text>
        <view class="badge" v-if="unreadCount.all > 0">
          <text class="badge-text">{{ unreadCount.all }}</text>
        </view>
      </view>

      <view
        class="tab-item"
        :class="{ active: currentTab === 'system' }"
        @click="switchTab('system')"
      >
        <image class="tab-icon" src="/static/icons/message-system.png" mode="aspectFit"></image>
        <text class="tab-text">系统提醒</text>
        <view class="badge danger" v-if="unreadCount.system > 0">
          <text class="badge-text">{{ unreadCount.system }}</text>
        </view>
      </view>

      <view
        class="tab-item"
        :class="{ active: currentTab === 'private' }"
        @click="switchTab('private')"
      >
        <image class="tab-icon" src="/static/icons/message-private.png" mode="aspectFit"></image>
        <text class="tab-text">家长私信</text>
        <view class="badge primary" v-if="unreadCount.private > 0">
          <text class="badge-text">{{ unreadCount.private }}</text>
        </view>
      </view>

      <view
        class="tab-item"
        :class="{ active: currentTab === 'notice' }"
        @click="switchTab('notice')"
      >
        <image class="tab-icon" src="/static/icons/message-notice.png" mode="aspectFit"></image>
        <text class="tab-text">公告通知</text>
        <view class="badge normal" v-if="unreadCount.notice > 0">
          <text class="badge-text">{{ unreadCount.notice }}</text>
        </view>
      </view>
    </view>

    <!-- 园所提醒横幅 -->
    <view class="alert-banner" v-if="showAlertBanner">
      <view class="alert-icon-wrapper">
        <image class="alert-icon" src="/static/icons/alert-info.png" mode="aspectFit"></image>
      </view>
      <view class="alert-content">
        <text class="alert-title">园所提醒</text>
        <text class="alert-desc">请各位班主任于本周五前提交本月班级评估报告。</text>
      </view>
      <image class="close-alert" src="/static/icons/close.png" mode="aspectFit" @click="closeAlertBanner"></image>
    </view>

    <!-- 消息列表头部操作栏 -->
    <view class="list-header">
      <view class="list-title-row">
        <text class="list-title">消息列表</text>
        <text class="list-count">（未读 {{ filteredMessages.length }}）</text>
      </view>
      <text class="mark-all-read" @click="markAllAsRead" v-if="hasUnreadMessages">
        全部标记已读
      </text>
    </view>

    <!-- 消息列表 -->
    <scroll-view
      class="message-list"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onPullDownRefresh"
      @scrolltolower="loadMoreMessages"
    >
      <view class="message-items">
        <view
          class="message-item"
          v-for="(message, index) in filteredMessages"
          :key="index"
          :class="{ unread: !message.isRead }"
          @click="handleMessageClick(message)"
        >
          <!-- 头像区域 -->
          <view class="avatar-section">
            <image
              class="avatar"
              :src="message.avatar || '/static/images/avatar-default.png'"
              mode="aspectFill"
            ></image>
            <view class="online-dot" v-if="message.isOnline"></view>
          </view>

          <!-- 内容区域 -->
          <view class="content-section">
            <view class="content-header">
              <text class="sender-name">{{ message.senderName }}</text>
              <text class="message-time">{{ message.time }}</text>
            </view>

            <view class="message-tag" :class="message.type">
              <text class="tag-label">{{ message.tagLabel }}</text>
            </view>

            <text class="message-preview">{{ message.content }}</text>
          </view>

          <!-- 未读标记 -->
          <view class="unread-dot" v-if="!message.isRead"></view>
        </view>

        <!-- 空状态 -->
        <view class="empty-state" v-if="filteredMessages.length === 0 && !isLoading">
          <image class="empty-icon" src="/static/images/empty-message.png" mode="aspectFit"></image>
          <text class="empty-text">暂无消息</text>
        </view>

        <!-- 加载更多提示 -->
        <view class="load-more" v-if="filteredMessages.length > 0">
          <text class="load-more-text" v-if="!noMoreData">上拉加载更多...</text>
          <text class="load-more-text" v-else>— 已经到底了 —</text>
        </view>
      </view>
    </scroll-view>

    <!-- 底部TabBar占位 -->
    <view class="bottom-placeholder"></view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      currentTab: 'all',
      isRefreshing: false,
      isLoading: false,
      noMoreData: false,
      showAlertBanner: true,
      page: 1,
      pageSize: 20,
      unreadCount: {
        all: 12,
        system: 3,
        private: 5,
        notice: 4
      },
      messageList: [
        {
          id: 1,
          type: 'private',
          tagLabel: '家长私信',
          senderName: '王小明家长',
          avatar: '',
          content: '张老师您好，小明今天早上有点咳嗽...',
          time: '10:45 AM',
          isRead: false,
          isOnline: false
        },
        {
          id: 2,
          type: 'system',
          tagLabel: '系统提醒',
          senderName: '系统自动提醒',
          avatar: '/static/icons/system-avatar.png',
          content: '考勤异常：向阳班 李子轩 今日尚...',
          time: '09:12 AM',
          isRead: false,
          isOnline: false
        },
        {
          id: 3,
          type: 'notice',
          tagLabel: '公告通知',
          senderName: '园务管理处',
          avatar: '/static/icons/admin-avatar.png',
          content: '关于"春季运动会"志愿者家长招募工...',
          time: '昨天 16:30',
          isRead: true,
          isOnline: false
        },
        {
          id: 4,
          type: 'health',
          tagLabel: '健康晨检',
          senderName: '校医室',
          avatar: '/static/icons/doctor-avatar.png',
          content: '近期流感频发，请各班加强通风换气...',
          time: '昨天 14:75',
          isRead: false,
          isOnline: false
        },
        {
          id: 5,
          type: 'private',
          tagLabel: '已回复',
          senderName: '陈思佳妈妈',
          avatar: '',
          content: '好的，谢谢张老师，明天准时带佳佳...',
          time: '03/120日',
          isRead: true,
          isOnline: true
        }
      ]
    }
  },

  computed: {
    filteredMessages() {
      if (this.currentTab === 'all') {
        return this.messageList
      }
      return this.messageList.filter(msg => msg.type === this.currentTab)
    },

    hasUnreadMessages() {
      return this.filteredMessages.some(msg => !msg.isRead)
    }
  },

  onLoad() {
    this.loadMessages()
  },

  methods: {
    switchTab(tab) {
      this.currentTab = tab
      this.page = 1
      this.noMoreData = false
      this.loadMessages()
    },

    async loadMessages() {
      if (this.isLoading) return

      this.isLoading = true
      try {
        const res = await uni.request({
          url: '/api/messages/list',
          method: 'GET',
          data: {
            page: this.page,
            pageSize: this.pageSize,
            type: this.currentTab === 'all' ? '' : this.currentTab
          }
        })

        if (res.data.code === 200) {
          if (this.page === 1) {
            this.messageList = res.data.data.list
          } else {
            this.messageList = [...this.messageList, ...res.data.data.list]
          }

          this.unreadCount = res.data.data.unreadCount
          this.noMoreData = res.data.data.list.length < this.pageSize
        }
      } catch (error) {
        console.error('加载消息失败:', error)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.isLoading = false
      }
    },

    onPullDownRefresh() {
      this.isRefreshing = true
      this.page = 1
      this.loadMessages()
      setTimeout(() => {
        this.isRefreshing = false
      }, 1000)
    },

    loadMoreMessages() {
      if (this.isLoading || this.noMoreData) return
      this.page++
      this.loadMessages()
    },

    handleMessageClick(message) {
      if (!message.isRead) {
        this.markAsRead(message.id)
      }

      uni.navigateTo({
        url: `/pages/message/detail?id=${message.id}&type=${message.type}`
      })
    },

    async markAsRead(messageId) {
      try {
        await uni.request({
          url: `/api/messages/read`,
          method: 'POST',
          data: { messageId }
        })

        const index = this.messageList.findIndex(m => m.id === messageId)
        if (index !== -1) {
          this.messageList[index].isRead = true
          this.updateUnreadCount()
        }
      } catch (error) {
        console.error('标记已读失败:', error)
      }
    },

    async markAllAsRead() {
      try {
        const res = await uni.request({
          url: '/api/messages/read-all',
          method: 'POST'
        })

        if (res.data.code === 200) {
          this.messageList.forEach(msg => {
            msg.isRead = true
          })
          Object.keys(this.unreadCount).forEach(key => {
            this.unreadCount[key] = 0
          })
          uni.showToast({ title: '已全部标记为已读', icon: 'success' })
        }
      } catch (error) {
        console.error('批量标记失败:', error)
      }
    },

    updateUnreadCount() {
      const counts = { all: 0, system: 0, private: 0, notice: 0 }

      this.messageList.forEach(msg => {
        if (!msg.isRead) {
          counts.all++
          if (counts[msg.type] !== undefined) {
            counts[msg.type]++
          }
        }
      })

      this.unreadCount = counts
    },

    closeAlertBanner() {
      this.showAlertBanner = false
    }
  }
}
</script>

<style scoped>
.message-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background-color: #ffffff;
  padding: 24rpx 30rpx;
  text-align: center;
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.subtitle {
  background-color: #ffffff;
  padding: 0 30rpx 24rpx;
  text-align: center;
}

.subtitle-text {
  font-size: 26rpx;
  color: #666;
}

.category-tabs {
  display: flex;
  justify-content: space-around;
  background-color: #ffffff;
  padding: 24rpx 20rpx;
  margin-bottom: 2rpx;
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
  position: relative;
  padding: 12rpx 16rpx;
  border-radius: 12rpx;
  transition: all 0.3s;
}

.tab-item.active {
  background-color: #e6f7ff;
}

.tab-icon {
  width: 48rpx;
  height: 48rpx;
}

.tab-text {
  font-size: 24rpx;
  color: #666;
}

.tab-item.active .tab-text {
  color: #1890ff;
  font-weight: 500;
}

.badge {
  position: absolute;
  top: 8rpx;
  right: 8rpx;
  min-width: 32rpx;
  height: 32rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 8rpx;
}

.badge.primary {
  background-color: #1890ff;
}

.badge.danger {
  background-color: #ff4d4f;
}

.badge.normal {
  background-color: #999;
}

.badge-text {
  font-size: 20rpx;
  color: #fff;
  font-weight: bold;
}

.alert-banner {
  margin: 20rpx 30rpx;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  border-radius: 16rpx;
  padding: 28rpx;
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  position: relative;
}

.alert-icon-wrapper {
  width: 64rpx;
  height: 64rpx;
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.alert-icon {
  width: 40rpx;
  height: 40rpx;
}

.alert-content {
  flex: 1;
}

.alert-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #fff;
  display: block;
  margin-bottom: 10rpx;
}

.alert-desc {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.95);
  line-height: 1.4;
}

.close-alert {
  width: 36rpx;
  height: 36rpx;
  opacity: 0.8;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 30rpx;
  background-color: #f5f7fa;
}

.list-title-row {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.list-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.list-count {
  font-size: 26rpx;
  color: #999;
}

.mark-all-read {
  font-size: 26rpx;
  color: #1890ff;
  font-weight: 500;
}

.message-list {
  height: calc(100vh - 600rpx);
  background-color: #f5f7fa;
}

.message-items {
  padding: 0 30rpx;
}

.message-item {
  display: flex;
  align-items: flex-start;
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  gap: 24rpx;
  position: relative;
  transition: all 0.3s;
}

.message-item:active {
  transform: scale(0.98);
  background-color: #fafafa;
}

.message-item.unread {
  background-color: #e6f7ff;
}

.avatar-section {
  position: relative;
  flex-shrink: 0;
}

.avatar {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
}

.online-dot {
  position: absolute;
  bottom: 4rpx;
  right: 4rpx;
  width: 20rpx;
  height: 20rpx;
  background-color: #52c41a;
  border-radius: 50%;
  border: 3rpx solid #fff;
}

.content-section {
  flex: 1;
  min-width: 0;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.sender-name {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.message-time {
  font-size: 24rpx;
  color: #999;
  flex-shrink: 0;
}

.message-tag {
  display: inline-block;
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
  margin-bottom: 12rpx;
}

.message-tag.private {
  background-color: #e6f7ff;
}

.message-tag.system {
  background-color: #fff7e6;
}

.message-tag.notice {
  background-color: #f6ffed;
}

.message-tag.health {
  background-color: #fff1f0;
}

.tag-label {
  font-size: 22rpx;
  font-weight: 500;
}

.message-tag.private .tag-label {
  color: #1890ff;
}

.message-tag.system .tag-label {
  color: #fa8c16;
}

.message-tag.notice .tag-label {
  color: #52c41a;
}

.message-tag.health .tag-label {
  color: #ff4d4f;
}

.message-preview {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.unread-dot {
  position: absolute;
  top: 28rpx;
  right: 28rpx;
  width: 16rpx;
  height: 16rpx;
  background-color: #ff4d4f;
  border-radius: 50%;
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
}

.load-more {
  text-align: center;
  padding: 32rpx 0;
}

.load-more-text {
  font-size: 26rpx;
  color: #999;
}

.bottom-placeholder {
  height: 120rpx;
}
</style>
