<template>
  <view class="circle-container">
    <!-- 顶部导航 -->
    <view class="header">
      <text class="header-title">幼儿园管理系统</text>
      <view class="header-right">
        <image class="icon-notification" src="/static/icons/notification.png" mode="aspectFit"></image>
        <image class="user-avatar" src="/static/images/avatar-teacher.png" mode="aspectFill"></image>
      </view>
    </view>

    <!-- 面包屑导航 -->
    <view class="breadcrumb">
      <text class="breadcrumb-text">工作台</text>
      <text class="breadcrumb-separator">/</text>
      <text class="breadcrumb-current">班级圈</text>
    </view>

    <!-- 页面标题 -->
    <view class="page-header">
      <text class="page-title">精彩瞬间</text>
    </view>

    <!-- 动态列表 -->
    <scroll-view
      class="moments-list"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onPullDownRefresh"
      @scrolltolower="loadMoreMoments"
    >
      <view class="moment-items">
        <view
          class="moment-card"
          v-for="(moment, index) in momentList"
          :key="moment.id"
        >
          <!-- 用户信息头部 -->
          <view class="card-header">
            <image
              class="user-avatar"
              :src="moment.authorAvatar || '/static/images/avatar-default.png'"
              mode="aspectFill"
            ></image>
            <view class="user-info">
              <text class="author-name">{{ moment.authorName }}</text>
              <text class="publish-info">{{ moment.className }} · {{ moment.timeAgo }}</text>
            </view>
            <view class="more-menu" @click.stop="showMomentMenu(moment)">
              <text class="more-icon">···</text>
            </view>
          </view>

          <!-- 动态内容 -->
          <view class="card-content">
            <text class="content-text">{{ moment.content }}</text>

            <!-- 图片网格 -->
            <view class="images-grid" v-if="moment.images && moment.images.length > 0">
              <view
                class="image-item"
                :class="{ 'single-image': moment.images.length === 1 }"
                v-for="(img, imgIndex) in moment.images"
                :key="imgIndex"
                @click="previewImage(moment.images, imgIndex)"
              >
                <image
                  class="moment-image"
                  :src="img"
                  mode="aspectFill"
                ></image>
              </view>
            </view>
          </view>

          <!-- 互动操作栏 -->
          <view class="interaction-bar">
            <view class="action-item" @click="handleLike(moment)">
              <image
                class="action-icon"
                :src="moment.isLiked ? '/static/icons/heart-filled.png' : '/static/icons/heart-outline.png'"
                mode="aspectFit"
              ></image>
              <text class="action-count" :class="{ liked: moment.isLiked }">{{ moment.likeCount }}</text>
            </view>

            <view class="action-item" @click="showComments(moment)">
              <image class="action-icon" src="/static/icons/comment.png" mode="aspectFit"></image>
              <text class="action-count">{{ moment.commentCount }}</text>
            </view>

            <view class="action-item" @click="shareMoment(moment)">
              <image class="action-icon" src="/static/icons/share.png" mode="aspectFit"></image>
            </view>
          </view>

          <!-- 评论区 -->
          <view class="comments-section" v-if="moment.comments && moment.comments.length > 0">
            <view
              class="comment-item"
              v-for="(comment, cIndex) in moment.comments.slice(0, 2)"
              :key="cIndex"
            >
              <text class="comment-author">{{ comment.authorName }}</text>
              <text class="comment-text">: {{ comment.content }}</text>
            </view>
            <view class="view-all-comments" @click="showAllComments(moment)" v-if="moment.commentCount > 2">
              <text class="view-all-text">查看全部 {{ moment.commentCount }} 条评论</text>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view class="empty-state" v-if="momentList.length === 0 && !isLoading">
          <image class="empty-icon" src="/static/images/empty-moment.png" mode="aspectFit"></image>
          <text class="empty-text">还没有动态哦~</text>
          <text class="empty-subtitle">快来发布第一条精彩瞬间吧！</text>
        </view>

        <!-- 加载更多提示 -->
        <view class="load-more" v-if="momentList.length > 0">
          <text class="load-more-text" v-if="isLoadingMore">加载中...</text>
          <text class="load-more-text" v-else-if="noMoreData">— 已经到底了 —</text>
        </view>
      </view>
    </scroll-view>

    <!-- 底部TabBar -->
    <view class="tab-bar">
      <view class="tab-item" @click="switchTab('home')">
        <image class="tab-icon" src="/static/icons/tab-home.png" mode="aspectFit"></image>
        <text class="tab-text">工作台</text>
      </view>
      <view class="tab-item active" @click="switchTab('circle')">
        <image class="tab-icon active" src="/static/icons/tab-circle-active.png" mode="aspectFit"></image>
        <text class="tab-text active">班级圈</text>
      </view>
      <view class="tab-item" @click="switchTab('message')">
        <image class="tab-icon" src="/static/icons/tab-message.png" mode="aspectFit"></image>
        <text class="tab-text">消息</text>
      </view>
      <view class="tab-item" @click="switchTab('profile')">
        <image class="tab-icon" src="/static/icons/tab-profile.png" mode="aspectFit"></image>
        <text class="tab-text">我的</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      isRefreshing: false,
      isLoading: false,
      isLoadingMore: false,
      noMoreData: false,
      page: 1,
      pageSize: 10,
      momentList: [
        {
          id: 1,
          authorName: '王老师',
          authorAvatar: '/static/images/avatar-teacher-wang.png',
          className: '向阳班',
          timeAgo: '2小时前',
          content: '今天的小厨师体验活动非常成功！孩子们亲手制作了水果沙拉，不仅锻炼了动手能力，还认识了各种丰富的水果，大家都吃得很开心～🍓🍍🥝',
          images: [
            '/static/images/moment-food1.jpg',
            '/static/images/moment-food2.jpg',
            '/static/images/moment-food3.jpg'
          ],
          likeCount: 24,
          commentCount: 8,
          isLiked: false,
          comments: [
            { authorName: '李妈妈', content: '孩子们真棒！' },
            { authorName: '张爸爸', content: '感谢老师们的用心！' }
          ]
        },
        {
          id: 2,
          authorName: '李老师',
          authorAvatar: '/static/images/avatar-teacher-li.png',
          className: '彩虹班',
          timeAgo: '5小时前',
          content: '科学小实验：会跳舞的葡萄。通过简单的实验，让孩子们感受到科学的魅力。观察葡萄在苏打水里的起伏，每一个孩子的眼神里都充满了好奇✨🔬',
          images: [
            '/static/images/moment-science1.jpg'
          ],
          likeCount: 18,
          commentCount: 3,
          isLiked: true,
          comments: [
            { authorName: '赵妈妈', content: '好有趣的实验！' }
          ]
        },
        {
          id: 3,
          authorName: '陈老师',
          authorAvatar: '/static/images/avatar-teacher-chen.png',
          className: '阳光班',
          timeAgo: '昨天',
          content: '户外活动时间，小朋友们在操场上快乐奔跑，享受阳光和运动的乐趣☀️⚽',
          images: [
            '/static/images/moment-outdoor1.jpg',
            '/static/images/moment-outdoor2.jpg',
            '/static/images/moment-outdoor3.jpg',
            '/static/images/moment-outdoor4.jpg'
          ],
          likeCount: 32,
          commentCount: 12,
          isLiked: false,
          comments: [
            { authorName: '刘妈妈', content: '看着就开心！' },
            { authorName: '周爸爸', content: '户外活动很重要' }
          ]
        }
      ]
    }
  },

  onLoad() {
    this.loadMoments()
  },

  methods: {
    async loadMoments() {
      if (this.isLoading) return

      this.isLoading = true
      try {
        const res = await uni.request({
          url: '/api/moments/list',
          method: 'GET',
          data: {
            page: this.page,
            pageSize: this.pageSize
          }
        })

        if (res.data.code === 200) {
          const newList = res.data.data.list
          if (this.page === 1) {
            this.momentList = newList
          } else {
            this.momentList = [...this.momentList, ...newList]
          }

          this.noMoreData = newList.length < this.pageSize
        }
      } catch (error) {
        console.error('加载动态失败:', error)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.isLoading = false
      }
    },

    onPullDownRefresh() {
      this.isRefreshing = true
      this.page = 1
      this.loadMoments()
      setTimeout(() => {
        this.isRefreshing = false
      }, 1000)
    },

    loadMoreMoments() {
      if (this.isLoading || this.isLoadingMore || this.noMoreData) return

      this.isLoadingMore = true
      this.page++
      this.loadMoments().finally(() => {
        this.isLoadingMore = false
      })
    },

    handleLike(moment) {
      moment.isLiked = !moment.isLiked
      moment.likeCount += moment.isLiked ? 1 : -1

      this.sendLikeRequest(moment.id, moment.isLiked)
    },

    async sendLikeRequest(momentId, isLiked) {
      try {
        await uni.request({
          url: `/api/moments/${momentId}/like`,
          method: 'POST',
          data: { isLiked }
        })
      } catch (error) {
        console.error('点赞操作失败:', error)
      }
    },

    showComments(moment) {
      uni.navigateTo({
        url: `/pages/circle/comments?momentId=${moment.id}`
      })
    },

    showAllComments(moment) {
      uni.navigateTo({
        url: `/pages/circle/comments?momentId=${moment.id}&showAll=true`
      })
    },

    shareMoment(moment) {
      uni.showActionSheet({
        itemList: ['分享给微信好友', '分享到朋友圈', '复制链接'],
        success: (res) => {
          switch (res.tapIndex) {
            case 0:
              this.shareToWechat(moment, 'friend')
              break
            case 1:
              this.shareToWechat(moment, 'timeline')
              break
            case 2:
              this.copyLink(moment)
              break
          }
        }
      })
    },

    shareToWechat(moment, scene) {
      uni.share({
        provider: 'weixin',
        scene: scene === 'timeline' ? 'WXSenceTimeline' : 'WXSceneSession',
        type: 0,
        title: `${moment.authorName}的动态`,
        summary: moment.content.substring(0, 50),
        imageUrl: moment.images[0],
        success: () => {
          uni.showToast({ title: '分享成功', icon: 'success' })
        }
      })
    },

    copyLink(moment) {
      uni.setClipboardData({
        data: `https://kindergarten.com/moments/${moment.id}`,
        success: () => {
          uni.showToast({ title: '链接已复制', icon: 'success' })
        }
      })
    },

    previewImage(images, currentIndex) {
      uni.previewImage({
        current: currentIndex,
        urls: images
      })
    },

    showMomentMenu(moment) {
      uni.showActionSheet({
        itemList: ['收藏', '举报', '删除'],
        success: (res) => {
          switch (res.tapIndex) {
            case 0:
              this.collectMoment(moment)
              break
            case 1:
              this.reportMoment(moment)
              break
            case 2:
              this.confirmDeleteMoment(moment)
              break
          }
        }
      })
    },

    collectMoment(moment) {
      uni.showToast({ title: '收藏成功', icon: 'success' })
    },

    reportMoment(moment) {
      uni.navigateTo({
        url: `/pages/common/report?type=moment&id=${moment.id}`
      })
    },

    confirmDeleteMoment(moment) {
      uni.showModal({
        title: '确认删除',
        content: '确定要删除这条动态吗？',
        confirmColor: '#ff4d4f',
        success: (res) => {
          if (res.confirm) {
            this.deleteMoment(moment.id)
          }
        }
      })
    },

    async deleteMoment(momentId) {
      try {
        uni.showLoading({ title: '删除中...' })
        const res = await uni.request({
          url: `/api/moments/${momentId}`,
          method: 'DELETE'
        })

        if (res.data.code === 200) {
          uni.showToast({ title: '删除成功', icon: 'success' })
          this.page = 1
          this.loadMoments()
        }
      } catch (error) {
        console.error('删除失败:', error)
        uni.showToast({ title: '删除失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },

    switchTab(tab) {
      const tabMap = {
        home: '/pages/index/index',
        circle: '/pages/circle/index',
        message: '/pages/message/center',
        profile: '/pages/profile/index'
      }

      if (tabMap[tab]) {
        uni.switchTab({
          url: tabMap[tab]
        })
      }
    }
  }
}
</script>

<style scoped>
.circle-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  background-color: #ffffff;
}

.header-title {
  font-size: 34rpx;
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

.user-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
}

.breadcrumb {
  padding: 16rpx 30rpx;
  background-color: #ffffff;
  border-top: 2rpx solid #f0f0f0;
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.breadcrumb-text {
  font-size: 26rpx;
  color: #666;
}

.breadcrumb-separator {
  font-size: 26rpx;
  color: #ddd;
}

.breadcrumb-current {
  font-size: 26rpx;
  color: #1890ff;
  font-weight: 500;
}

.page-header {
  padding: 28rpx 30rpx;
  background-color: #ffffff;
}

.page-title {
  font-size: 42rpx;
  font-weight: bold;
  color: #333;
}

.moments-list {
  flex: 1;
  height: calc(100vh - 400rpx);
  background-color: #f5f7fa;
}

.moment-items {
  padding: 20rpx 30rpx;
}

.moment-card {
  background-color: #ffffff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
  position: relative;
}

.user-avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  margin-right: 20rpx;
}

.user-info {
  flex: 1;
}

.author-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  display: block;
  margin-bottom: 8rpx;
}

.publish-info {
  font-size: 24rpx;
  color: #999;
}

.more-menu {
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
  font-size: 36rpx;
  color: #999;
  font-weight: bold;
}

.card-content {
  margin-bottom: 24rpx;
}

.content-text {
  font-size: 30rpx;
  color: #333;
  line-height: 1.6;
  margin-bottom: 20rpx;
  display: block;
}

.images-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12rpx;
}

.image-item {
  aspect-ratio: 1;
  border-radius: 12rpx;
  overflow: hidden;
  background-color: #f5f7fa;
}

.image-item.single-image {
  grid-column: span 2;
  grid-row: span 2;
  max-width: 70%;
}

.moment-image {
  width: 100%;
  height: 100%;
}

.interaction-bar {
  display: flex;
  align-items: center;
  gap: 48rpx;
  padding: 20rpx 0;
  border-top: 2rpx solid #f0f0f0;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.action-icon {
  width: 40rpx;
  height: 40rpx;
}

.action-count {
  font-size: 28rpx;
  color: #666;
}

.action-count.liked {
  color: #ff4d4f;
  font-weight: 500;
}

.comments-section {
  background-color: #fafafa;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-top: 16rpx;
}

.comment-item {
  margin-bottom: 12rpx;
  line-height: 1.6;
}

.comment-author {
  font-size: 26rpx;
  color: #1890ff;
  font-weight: 500;
}

.comment-text {
  font-size: 26rpx;
  color: #666;
}

.view-all-comments {
  text-align: center;
  padding-top: 12rpx;
  border-top: 2rpx solid #f0f0f0;
  margin-top: 8rpx;
}

.view-all-text {
  font-size: 26rpx;
  color: #1890ff;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
}

.empty-icon {
  width: 280rpx;
  height: 280rpx;
  opacity: 0.5;
  margin-bottom: 32rpx;
}

.empty-text {
  font-size: 32rpx;
  color: #999;
  margin-bottom: 16rpx;
}

.empty-subtitle {
  font-size: 26rpx;
  color: #bbb;
}

.load-more {
  text-align: center;
  padding: 32rpx 0;
}

.load-more-text {
  font-size: 26rpx;
  color: #999;
}

.tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 110rpx;
  background-color: #ffffff;
  display: flex;
  justify-content: space-around;
  align-items: center;
  border-top: 2rpx solid #f0f0f0;
  padding-bottom: env(safe-area-inset-bottom);
  z-index: 1000;
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
  flex: 1;
}

.tab-icon {
  width: 48rpx;
  height: 48rpx;
}

.tab-icon.active {
  /* 激活状态的图标样式 */
}

.tab-text {
  font-size: 22rpx;
  color: #999;
}

.tab-text.active {
  color: #1890ff;
  font-weight: 500;
}
</style>
