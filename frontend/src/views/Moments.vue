<template>
  <div class="moments-container">
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h2>班级圈</h2>
        </div>
        <div class="header-right">
          <el-badge :value="12" :max="99">
            <el-button :icon="Bell" circle @click="$router.push('/messages')" />
          </el-badge>
          <el-dropdown trigger="click" @command="handleUserCommand">
            <el-avatar :size="36" src="">
              {{ userInfo?.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main>
        <!-- 面包屑 -->
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item>工作台</el-breadcrumb-item>
          <el-breadcrumb-item>班级圈</el-breadcrumb-item>
        </el-breadcrumb>

        <div class="page-header">
          <h1 class="page-title">🌟 精彩瞬间</h1>
          <p class="page-subtitle">记录孩子们的成长点滴，分享快乐时光</p>
        </div>

        <!-- 发布区域 -->
        <el-card class="publish-card" shadow="never">
          <div class="publish-header">
            <el-avatar :size="48" :src="userInfo?.avatar || ''">
              {{ userInfo?.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <el-input
              v-model="newMomentContent"
              type="textarea"
              :rows="3"
              placeholder="分享班级精彩瞬间..."
              maxlength="500"
              show-word-limit
              resize="none"
              class="publish-input"
            />
          </div>
          <div class="publish-toolbar">
            <div class="toolbar-left">
              <el-upload
                action="#"
                :auto-upload="false"
                :on-change="handleImageSelect"
                :file-list="imagePreviewList"
                list-type="picture-card"
                :limit="9"
                accept="image/*"
                class="image-uploader"
              >
                <el-icon><Plus /></el-icon>
              </el-upload>
            </div>
            <div class="toolbar-right">
              <el-select v-model="visibility" size="default" style="width: 120px;">
                <el-option label="🌐 公开" value="public" />
                <el-option label="👥 仅本班" value="class" />
                <el-option label="🔒 仅自己" value="private" />
              </el-select>
              <el-button type="primary" :loading="publishLoading" :disabled="!canPublish" @click="handlePublish">
                🚀 发布动态
              </el-button>
            </div>
          </div>
        </el-card>

        <!-- 筛选标签 -->
        <div class="filter-tabs">
          <el-radio-group v-model="filterType" size="large" @change="handleFilterChange">
            <el-radio-button label="all">全部动态</el-radio-button>
            <el-radio-button label="mine">我的动态</el-radio-button>
            <el-radio-button label="liked">我点赞的</el-radio-button>
            <el-radio-button label="starred">收藏的</el-radio-button>
          </el-radio-group>
        </div>

        <!-- 动态列表 -->
        <div class="moments-list">
          <transition-group name="moment-fade">
            <el-card
              v-for="(moment, index) in filteredMoments"
              :key="moment.id || index"
              shadow="hover"
              class="moment-card"
            >
              <!-- 卡片头部 -->
              <div class="card-header">
                <el-avatar :size="56" :src="moment.authorAvatar || ''" class="author-avatar">
                  {{ moment.authorName?.charAt(0) }}
                </el-avatar>
                <div class="author-info">
                  <div class="name-row">
                    <h4>{{ moment.authorName }}</h4>
                    <el-tag v-if="moment.isTop" type="danger" size="small" effect="dark">置顶</el-tag>
                    <el-tag :type="getVisibilityType(moment.visibility)" size="small" effect="plain">
                      {{ getVisibilityText(moment.visibility) }}
                    </el-tag>
                  </div>
                  <p class="meta-info">{{ moment.className }} · {{ formatTime(moment.createTime) }}</p>
                </div>
                <el-dropdown trigger="click" @command="(cmd) => handleMomentCommand(cmd, moment)" @click.stop>
                  <el-button text circle class="more-btn">
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item v-if="!moment.isTop && isAuthor(moment)" command="top" icon="Top">置顶动态</el-dropdown-item>
                      <el-dropdown-item v-else-if="moment.isTop && isAuthor(moment)" command="untop" icon="Bottom">取消置顶</el-dropdown-item>
                      <el-dropdown-item command="star" :icon="moment.isStarred ? StarFilled : Star">
                        {{ moment.isStarred ? '取消收藏' : '收藏' }}
                      </el-dropdown-item>
                      <el-dropdown-item command="share" icon="Share">分享动态</el-dropdown-item>
                      <el-dropdown-item command="report" icon="Warning">举报内容</el-dropdown-item>
                      <el-dropdown-item v-if="isAuthor(moment)" command="edit" icon="Edit">编辑动态</el-dropdown-item>
                      <el-dropdown-item v-if="isAuthor(moment)" command="delete" divided icon="Delete" style="color: #f56c6c;">删除动态</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>

              <!-- 内容区 -->
              <div class="card-content">
                <p class="moment-text">{{ moment.content }}</p>

                <!-- 图片网格 -->
                <div v-if="parseImages(moment.images).length > 0" class="images-grid" :class="getImageGridClass(parseImages(moment.images))">
                  <el-image
                    v-for="(img, imgIndex) in parseImages(moment.images)"
                    :key="imgIndex"
                    :src="img"
                    fit="cover"
                    :preview-src-list="parseImages(moment.images)"
                    :initial-index="imgIndex"
                    class="moment-image"
                    :preview-teleported="true"
                  >
                    <template #error>
                      <div class="image-error">
                        <el-icon><PictureFilled /></el-icon>
                      </div>
                    </template>
                  </el-image>
                </div>

                <!-- 话题标签 -->
                <div v-if="moment.tags && moment.tags.length > 0" class="tags-section">
                  <el-tag
                    v-for="(tag, tagIdx) in moment.tags"
                    :key="tagIdx"
                    type="primary"
                    effect="plain"
                    size="small"
                    class="topic-tag"
                    @click.stop="searchByTag(tag)"
                  >
                    #{{ tag }}
                  </el-tag>
                </div>

                <!-- 位置信息 -->
                <div v-if="moment.location" class="location-info">
                  <el-icon><Location /></el-icon>
                  <span>{{ moment.location }}</span>
                </div>
              </div>

              <!-- 交互栏 -->
              <div class="interaction-bar">
                <div class="action-btn" :class="{ active: moment.isLiked }" @click="handleLike(moment)">
                  <span class="like-icon">{{ moment.isLiked ? '❤️' : '🤍' }}</span>
                  <span class="count">{{ formatCount(moment.likeCount) }}</span>
                </div>
                <div class="action-btn" @click="toggleComments(moment)">
                  <span>💬</span>
                  <span class="count">{{ formatCount(moment.commentCount) }}</span>
                </div>
                <div class="action-btn" @click="shareMoment(moment)">
                  <span>🔗</span>
                  <span class="count">分享</span>
                </div>
                <div class="action-btn" :class="{ active: moment.isStarred }" @click="toggleStar(moment)">
                  <span>{{ moment.isStarred ? '⭐' : '☆' }}</span>
                </div>
              </div>

              <!-- 评论区 -->
              <div v-if="moment.showComments" class="comments-section">
                <div class="comments-list">
                  <div v-for="(comment, cIndex) in moment.comments" :key="cIndex" class="comment-item">
                    <el-avatar :size="32" :src="comment.authorAvatar || ''" class="comment-avatar">
                      {{ comment.authorName?.charAt(0) }}
                    </el-avatar>
                    <div class="comment-body">
                      <div class="comment-header">
                        <strong class="comment-author">{{ comment.authorName }}</strong>
                        <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
                        <el-dropdown
                          v-if="isCommentAuthor(comment)"
                          trigger="click"
                          @command="(cmd) => handleCommentCommand(cmd, moment, comment)"
                          @click.stop
                          class="comment-actions"
                        >
                          <el-button text size="small">
                            <el-icon><MoreFilled /></el-icon>
                          </el-button>
                          <template #dropdown>
                            <el-dropdown-menu>
                              <el-dropdown-item command="delete" style="color: #f56c6c;">删除评论</el-dropdown-item>
                            </el-dropdown-menu>
                          </template>
                        </el-dropdown>
                      </div>
                      <p class="comment-text">{{ comment.content }}</p>
                      <div class="comment-interactions">
                        <span class="like-comment" @click="likeComment(comment)">
                          {{ comment.isLiked ? '❤️' : '🤍' }} {{ comment.likeCount || 0 }}
                        </span>
                        <span class="reply-comment" @click="replyToComment(moment, comment)">回复</span>
                      </div>
                    </div>
                  </div>

                  <!-- 查看更多 -->
                  <el-button
                    v-if="moment.commentCount > (moment.displayedComments || 2)"
                    type="primary"
                    link
                    size="small"
                    class="view-more-comments"
                    @click="loadMoreComments(moment)"
                  >
                    查看全部 {{ moment.commentCount }} 条评论 ↓
                  </el-button>
                </div>

                <!-- 发表评论 -->
                <div class="comment-input-wrapper">
                  <el-input
                    v-model="commentInputs[moment.id]"
                    :placeholder="replyingTo ? `回复 ${replyingTo.authorName}：` : '写下你的评论...'"
                    maxlength="200"
                    show-word-limit
                    @keyup.enter="submitComment(moment)"
                  >
                    <template #prefix>
                      <el-avatar :size="24" :src="userInfo?.avatar || ''">
                        {{ userInfo?.nickname?.charAt(0) || 'U' }}
                      </el-avatar>
                    </template>
                    <template #append>
                      <el-button type="primary" :loading="commentLoading[moment.id]" @click="submitComment(moment)">
                        发送
                      </el-button>
                    </template>
                  </el-input>
                  <el-button
                    v-if="replyingTo"
                    text
                    size="small"
                    type="info"
                    class="cancel-reply"
                    @click="cancelReply"
                  >
                    取消回复
                  </el-button>
                </div>
              </div>
            </el-card>
          </transition-group>

          <!-- 空状态 -->
          <el-empty v-if="filteredMoments.length === 0 && !loading" description="暂无动态" :image-size="160">
            <el-button type="primary" @click="scrollToPublish">发布第一条动态</el-button>
          </el-empty>
        </div>

        <!-- 加载更多 -->
        <div v-if="hasMore" class="load-more-wrapper">
          <el-button type="primary" plain :loading="loading" @click="loadMore">
            {{ loading ? '加载中...' : '加载更多动态' }}
          </el-button>
        </div>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            background
            @current-change="loadMoments"
          />
        </div>
      </el-main>
    </el-container>

    <!-- 分享对话框 -->
    <el-dialog v-model="shareVisible" title="分享动态" width="480px" destroy-on-close>
      <div v-if="sharingMoment" class="share-content">
        <div class="share-preview">
          <p class="share-text">{{ sharingMoment.content?.slice(0, 100) }}...</p>
          <div v-if="parseImages(sharingMoment.images).length > 0" class="share-images">
            <el-image
              :src="parseImages(sharingMoment.images)[0]"
              fit="cover"
              style="width: 100%; height: 200px; border-radius: 8px;"
            />
          </div>
        </div>
        <el-divider />
        <div class="share-options">
          <h4>分享到：</h4>
          <div class="share-platforms">
            <div class="platform-item" @click="shareToWechat">
              <span class="platform-icon">💬</span>
              <span>微信</span>
            </div>
            <div class="platform-item" @click="shareToQQ">
              <span class="platform-icon">🐧</span>
              <span>QQ</span>
            </div>
            <div class="platform-item" @click="copyLink">
              <span class="platform-icon">🔗</span>
              <span>复制链接</span>
            </div>
            <div class="platform-item" @click="generatePoster">
              <span class="platform-icon">🖼️</span>
              <span>生成海报</span>
            </div>
          </div>
        </div>
        <el-input
          v-model="shareMessage"
          type="textarea"
          :rows="2"
          placeholder="添加分享留言（可选）"
          maxlength="100"
          show-word-limit
          style="margin-top: 16px;"
        />
      </div>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editVisible" title="编辑动态" width="600px" destroy-on-close>
      <el-form label-position="top">
        <el-form-item label="动态内容">
          <el-input
            v-model="editingForm.content"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            action="#"
            :auto-upload="false"
            :file-list="editingForm.imageList"
            list-type="picture-card"
            :limit="9"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="confirmEdit">保存修改</el-button>
      </template>
    </el-dialog>

    <!-- 浮动发布按钮 -->
    <el-fab class="fab-button" type="primary" @click="scrollToPublish">
      <el-icon><EditPen /></el-icon>
    </el-fab>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, ArrowLeft, Plus, MoreFilled, Star, StarFilled, Edit, Delete, Share, Top, Bottom, Warning, PictureFilled, Location, EditPen } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { momentApi } from '../api/request'
import { useAuthStore } from '../store/auth'

const router = useRouter()
const auth = useAuthStore()

const userInfo = computed(() => auth.state.userInfo)

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const hasMore = ref(true)
const filterType = ref('all')
const momentList = ref([])

const newMomentContent = ref('')
const imagePreviewList = ref([])
const visibility = ref('public')
const publishLoading = ref(false)

const commentInputs = reactive({})
const commentLoading = reactive({})
const replyingTo = ref(null)

const shareVisible = ref(false)
const sharingMoment = ref(null)
const shareMessage = ref('')

const editVisible = ref(false)
const editLoading = ref(false)
const editingForm = reactive({
  id: null,
  content: '',
  imageList: []
})

const filteredMoments = computed(() => {
  let result = momentList.value

  switch (filterType.value) {
    case 'mine':
      result = result.filter(m => m.authorId === userInfo.value?.id)
      break
    case 'liked':
      result = result.filter(m => m.isLiked)
      break
    case 'starred':
      result = result.filter(m => m.isStarred)
      break
  }

  return result.sort((a, b) => {
    if (a.isTop && !b.isTop) return -1
    if (!a.isTop && b.isTop) return 1
    return new Date(b.createTime) - new Date(a.createTime)
  })
})

const canPublish = computed(() => {
  return newMomentContent.value.trim().length > 0 || imagePreviewList.value.length > 0
})

onMounted(() => {
  loadMoments()
})

const loadMoments = async () => {
  loading.value = true
  try {
    const res = await momentApi.getList({ page: currentPage.value, pageSize: pageSize.value })
    if (res.data) {
      const newList = res.data.list.map(m => ({
        ...m,
        isLiked: false,
        isStarred: false,
        showComments: false,
        displayedComments: 2
      }))
      if (currentPage.value === 1) {
        momentList.value = newList
      } else {
        momentList.value.push(...newList)
      }
      total.value = res.data.total
      hasMore.value = currentPage.value * pageSize.value < total.value
    }
  } catch (error) {
    console.error('加载动态失败:', error)
    ElMessage.error('加载动态失败')
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  currentPage.value++
  loadMoments()
}

const handleFilterChange = () => {
  currentPage.value = 1
  loadMoments()
}

const handleImageSelect = (file) => {
  console.log('选择图片:', file)
}

const handlePublish = async () => {
  if (!canPublish.value) {
    ElMessage.warning('请输入内容或选择图片')
    return
  }

  publishLoading.value = true
  try {
    await momentApi.create({
      content: newMomentContent.value,
      images: JSON.stringify(imagePreviewList.value.map(f => f.url || f.name)),
      visibility: visibility.value
    })
    ElMessage.success('✅ 动态发布成功！')
    newMomentContent.value = ''
    imagePreviewList.value = []
    visibility.value = 'public'
    currentPage.value = 1
    loadMoments()
  } catch (error) {
    console.error('发布失败:', error)
    ElMessage.error('发布失败，请重试')
  } finally {
    publishLoading.value = false
  }
}

const scrollToPublish = () => {
  const publishCard = document.querySelector('.publish-card')
  if (publishCard) {
    publishCard.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const now = new Date()
  const t = new Date(time)
  const diff = now - t
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  return t.toLocaleDateString('zh-CN')
}

const parseImages = (imagesStr) => {
  try {
    return JSON.parse(imagesStr) || []
  } catch {
    return []
  }
}

const getImageGridClass = (images) => {
  const len = images.length
  if (len === 1) return 'single'
  if (len === 2) return 'double'
  if (len === 4) return 'quad'
  return 'grid'
}

const formatCount = (count) => {
  if (!count) return 0
  if (count >= 10000) return (count / 10000).toFixed(1) + 'w'
  if (count >= 1000) return (count / 1000).toFixed(1) + 'k'
  return count
}

const handleLike = async (moment) => {
  moment.isLiked = !moment.isLiked
  moment.likeCount += moment.isLiked ? 1 : -1
  try {
    await momentApi.like(moment.id, moment.isLiked)
  } catch (error) {
    moment.isLiked = !moment.isLiked
    moment.likeCount += moment.isLiked ? 1 : -1
    ElMessage.error('操作失败')
  }
}

const toggleStar = async (moment) => {
  moment.isStarred = !moment.isStarred
  try {
    await momentApi.star(moment.id, moment.isStarred)
    ElMessage.success(moment.isStarred ? '⭐ 已收藏' : '已取消收藏')
  } catch (error) {
    moment.isStarred = !moment.isStarred
    ElMessage.error('操作失败')
  }
}

const toggleComments = (moment) => {
  moment.showComments = !moment.showComments
  if (moment.showComments && !commentInputs[moment.id]) {
    commentInputs[moment.id] = ''
  }
}

const submitComment = async (moment) => {
  const content = commentInputs[moment.id]?.trim()
  if (!content) {
    ElMessage.warning('请输入评论内容')
    return
  }

  commentLoading[moment.id] = true
  try {
    const res = await momentApi.addComment(moment.id, {
      content,
      replyTo: replyingTo.value?.id
    })

    if (!moment.comments) moment.comments = []
    moment.comments.unshift(res.data || {
      id: Date.now(),
      authorName: userInfo.value?.nickname || '我',
      authorAvatar: userInfo.value?.avatar,
      content,
      createTime: new Date().toISOString(),
      likeCount: 0,
      isLiked: false
    })
    moment.commentCount++
    commentInputs[moment.id] = ''
    replyingTo.value = null
    ElMessage.success('✅ 评论发表成功')
  } catch (error) {
    ElMessage.error('评论失败')
  } finally {
    commentLoading[moment.id] = false
  }
}

const replyToComment = (moment, comment) => {
  replyingTo.value = comment
  commentInputs[moment.id] = ''
  document.querySelector(`.comment-input-wrapper input`)?.focus()
}

const cancelReply = () => {
  replyingTo.value = null
}

const likeComment = async (comment) => {
  comment.isLiked = !comment.isLiked
  comment.likeCount = (comment.likeCount || 0) + (comment.isLiked ? 1 : -1)
}

const loadMoreComments = (moment) => {
  moment.displayedComments = moment.commentCount
}

const shareMoment = (moment) => {
  sharingMoment.value = moment
  shareMessage.value = ''
  shareVisible.value = true
}

const shareToWechat = () => {
  ElMessage.info('正在打开微信分享...')
  setTimeout(() => {
    ElMessage.success('分享成功！')
    shareVisible.value = false
  }, 1000)
}

const shareToQQ = () => {
  ElMessage.info('正在打开QQ分享...')
  setTimeout(() => {
    ElMessage.success('分享成功！')
    shareVisible.value = false
  }, 1000)
}

const copyLink = () => {
  navigator.clipboard.writeText(window.location.href + `/moment/${sharingMoment.value?.id}`)
  ElMessage.success('✅ 链接已复制到剪贴板')
  shareVisible.value = false
}

const generatePoster = () => {
  ElMessage.info('正在生成分享海报...')
  setTimeout(() => {
    ElMessage.success('海报生成成功！')
  }, 1500)
}

const handleMomentCommand = (command, moment) => {
  switch (command) {
    case 'top':
      pinMoment(moment, true)
      break
    case 'untop':
      pinMoment(moment, false)
      break
    case 'star':
      toggleStar(moment)
      break
    case 'share':
      shareMoment(moment)
      break
    case 'report':
      reportMoment(moment)
      break
    case 'edit':
      editMoment(moment)
      break
    case 'delete':
      deleteMoment(moment)
      break
  }
}

const pinMoment = async (moment, isTop) => {
  try {
    await momentApi.pin(moment.id, isTop)
    moment.isTop = isTop
    ElMessage.success(isTop ? '📌 已置顶' : '已取消置顶')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const reportMoment = (moment) => {
  ElMessageBox.prompt(
    '请描述举报原因',
    '🚨 举报动态',
    {
      confirmButtonText: '提交举报',
      cancelButtonText: '取消',
      inputPlaceholder: '例如：内容不当、广告信息等...',
      inputPattern: /\S+/,
      inputErrorMessage: '请输入举报原因'
    }
  ).then(async ({ value }) => {
    try {
      await momentApi.report(moment.id, value)
      ElMessage.success('✅ 举报已提交，我们会尽快处理')
    } catch (error) {
      ElMessage.error('举报提交失败')
    }
  }).catch(() => {})
}

const editMoment = (moment) => {
  editingForm.id = moment.id
  editingForm.content = moment.content
  editingForm.imageList = parseImages(moment.images).map(url => ({ name: url, url }))
  editVisible.value = true
}

const confirmEdit = async () => {
  editLoading.value = true
  try {
    await momentApi.update(editingForm.id, {
      content: editingForm.content,
      images: JSON.stringify(editingForm.imageList.map(f => f.url))
    })
    ElMessage.success('✅ 动态更新成功')
    editVisible.value = false
    loadMoments()
  } catch (error) {
    ElMessage.error('更新失败')
  } finally {
    editLoading.value = false
  }
}

const deleteMoment = (moment) => {
  ElMessageBox.confirm(
    '确定要删除这条动态吗？删除后无法恢复。',
    '确认删除',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await momentApi.delete(moment.id)
      momentList.value = momentList.value.filter(m => m.id !== moment.id)
      ElMessage.success('🗑️ 动态已删除')
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleCommentCommand = (command, moment, comment) => {
  if (command === 'delete') {
    ElMessageBox.confirm('确定要删除这条评论吗？', '确认删除', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      try {
        await momentApi.deleteComment(moment.id, comment.id)
        moment.comments = moment.comments.filter(c => c.id !== comment.id)
        moment.commentCount--
        ElMessage.success('评论已删除')
      } catch (error) {
        ElMessage.error('删除失败')
      }
    }).catch(() => {})
  }
}

const searchByTag = (tag) => {
  ElMessage.info(`搜索标签: #${tag}`)
}

const isAuthor = (moment) => {
  return moment.authorId === userInfo.value?.id
}

const isCommentAuthor = (comment) => {
  return comment.authorId === userInfo.value?.id
}

const getVisibilityType = (visibility) => {
  const map = { public: '', class: 'warning', private: 'info' }
  return map[visibility] || ''
}

const getVisibilityText = (visibility) => {
  const map = { public: '公开', class: '本班可见', private: '仅自己' }
  return map[visibility] || '公开'
}

const handleUserCommand = (command) => {
  if (command === 'logout') {
    auth.logout()
    router.push('/login')
  } else if (command === 'profile') {
    ElMessage.info('个人中心开发中...')
  }
}
</script>

<style scoped>
.moments-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background-color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h2 {
  margin: 0;
  font-size: 20px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.breadcrumb {
  padding: 16px 0;
}

.page-header {
  margin-bottom: 28px;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  margin: 0 0 8px 0;
  color: #333;
}

.page-subtitle {
  color: #666;
  font-size: 15px;
  margin: 0;
}

.publish-card {
  border-radius: 16px;
  margin-bottom: 28px;
  transition: all 0.3s;
}

.publish-card:hover {
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.publish-header {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.publish-input {
  flex: 1;
}

.publish-input :deep(.el-textarea__inner) {
  border: none;
  box-shadow: none;
  font-size: 15px;
  padding: 12px 0;
}

.publish-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.toolbar-left {
  display: flex;
  gap: 12px;
}

.image-uploader :deep(.el-upload--picture-card) {
  width: 80px;
  height: 80px;
  border-radius: 10px;
}

.toolbar-right {
  display: flex;
  gap: 12px;
  align-items: center;
}

.filter-tabs {
  margin-bottom: 24px;
}

.moments-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(520px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.moment-card {
  border-radius: 16px;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.moment-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 40px rgba(0,0,0,0.12);
}

.card-header {
  display: flex;
  gap: 16px;
  align-items: center;
  position: relative;
  padding: 20px 20px 16px;
}

.author-avatar {
  border: 2px solid #e8e8e8;
  flex-shrink: 0;
}

.author-info {
  flex: 1;
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.name-row h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.meta-info {
  margin: 0;
  color: #999;
  font-size: 13px;
}

.more-btn {
  opacity: 0;
  transition: opacity 0.2s;
}

.moment-card:hover .more-btn {
  opacity: 1;
}

.card-content {
  padding: 0 20px;
}

.moment-text {
  font-size: 15px;
  line-height: 1.7;
  color: #333;
  margin: 0 0 16px 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.images-grid {
  display: grid;
  gap: 6px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 14px;
}

.images-grid.single {
  grid-template-columns: 1fr;
  max-width: 80%;
}

.images-grid.double {
  grid-template-columns: repeat(2, 1fr);
}

.images-grid.quad {
  grid-template-columns: repeat(2, 1fr);
}

.images-grid.grid {
  grid-template-columns: repeat(3, 1fr);
}

.moment-image {
  aspect-ratio: 1;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s;
}

.moment-image:hover {
  transform: scale(1.03);
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #ccc;
  font-size: 24px;
}

.tags-section {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.topic-tag {
  cursor: pointer;
  transition: all 0.2s;
}

.topic-tag:hover {
  transform: translateY(-2px);
}

.location-info {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #999;
  font-size: 13px;
  margin-bottom: 12px;
}

.interaction-bar {
  display: flex;
  gap: 36px;
  padding: 18px 20px;
  border-top: 1px solid #f0f0f0;
  margin-top: 4px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.25s;
  user-select: none;
  color: #666;
  font-size: 14px;
}

.action-btn:hover {
  color: #1890ff;
  transform: scale(1.08);
}

.action-btn.active {
  color: #ff4d4f;
}

.action-btn .like-icon {
  display: inline-block;
  animation: none;
}

.action-btn.active .like-icon {
  animation: heartBeat 0.4s ease-in-out;
}

@keyframes heartBeat {
  0%, 100% { transform: scale(1); }
  25% { transform: scale(1.3); }
  50% { transform: scale(1); }
  75% { transform: scale(1.2); }
}

.action-btn .count {
  font-weight: 500;
}

.comments-section {
  background: #fafafa;
  border-radius: 0 0 12px 12px;
  padding: 16px 20px;
  margin: 0 -20px -20px;
  border-top: 1px solid #f0f0f0;
}

.comments-list {
  max-height: 400px;
  overflow-y: auto;
  margin-bottom: 16px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  flex-shrink: 0;
  border: 1px solid #e8e8e8;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.comment-author {
  font-size: 13px;
  font-weight: 600;
  color: #333;
}

.comment-time {
  color: #999;
  font-size: 12px;
}

.comment-actions {
  margin-left: auto;
}

.comment-text {
  font-size: 14px;
  line-height: 1.6;
  color: #555;
  margin: 0 0 8px 0;
  word-break: break-word;
}

.comment-interactions {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #999;
}

.like-comment,
.reply-comment {
  cursor: pointer;
  transition: color 0.2s;
}

.like-comment:hover,
.reply-comment:hover {
  color: #1890ff;
}

.view-more-comments {
  display: block;
  margin: 12px 0;
  text-align: center;
}

.comment-input-wrapper {
  position: relative;
}

.cancel-reply {
  position: absolute;
  right: 80px;
  top: 50%;
  transform: translateY(-50%);
}

.load-more-wrapper {
  text-align: center;
  padding: 30px 0;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.fab-button {
  position: fixed;
  right: 40px;
  bottom: 60px;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  z-index: 999;
  box-shadow: 0 4px 20px rgba(64, 158, 255, 0.4);
}

.share-content {
  padding: 10px 0;
}

.share-preview {
  background: #fafafa;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 16px;
}

.share-text {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0 0 12px 0;
}

.share-options h4 {
  margin: 0 0 16px 0;
  font-size: 15px;
  color: #333;
}

.share-platforms {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.platform-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #f0f0f0;
}

.platform-item:hover {
  background: #e6f7ff;
  border-color: #1890ff;
  transform: translateY(-4px);
}

.platform-icon {
  font-size: 28px;
}

.platform-item span:last-child {
  font-size: 13px;
  color: #666;
}

/* 过渡动画 */
.moment-fade-enter-active,
.moment-fade-leave-active {
  transition: all 0.4s ease;
}

.moment-fade-enter-from,
.moment-fade-leave-to {
  opacity: 0;
  transform: translateY(20px);
}
</style>
