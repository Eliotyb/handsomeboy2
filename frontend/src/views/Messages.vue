<template>
  <div class="messages-container">
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h2>消息中心</h2>
        </div>
        <div class="header-right">
          <el-badge :value="totalUnread" :max="99" :hidden="totalUnread === 0">
            <el-button type="primary" @click="showComposeDialog">✉️ 写消息</el-button>
          </el-badge>
        </div>
      </el-header>

      <el-main>
        <!-- 搜索栏 -->
        <div class="search-section">
          <el-input v-model="searchKeyword" placeholder="搜索消息内容、发送者..." clearable size="large" style="width: 400px;" @keyup.enter="handleSearch">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" size="large" :icon="Search" @click="handleSearch">搜索</el-button>
        </div>

        <!-- 分类标签 -->
        <div class="category-tabs">
          <div
            v-for="tab in tabs"
            :key="tab.key"
            class="tab-item"
            :class="{ active: currentTab === tab.key }"
            @click="switchTab(tab.key)"
          >
            <span class="tab-icon">{{ tab.icon }}</span>
            <span class="tab-text">{{ tab.label }}</span>
            <el-badge v-if="unreadCount[tab.key] > 0" :value="unreadCount[tab.key]" :max="99" class="tab-badge" />
          </div>
        </div>

        <!-- 提醒横幅 -->
        <el-alert
          v-if="showAlertBanner"
          title="📢 园所提醒"
          description="请各位班主任于本周五前提交本月班级评估报告。点击查看详情 →"
          type="info"
          show-icon
          closable
          @close="showAlertBanner = false"
          style="margin: 20px 0; border-radius: 12px;"
          @click="handleAlertClick"
        />

        <!-- 操作栏 -->
        <div class="list-header">
          <div class="header-left">
            <h3>消息列表（共 {{ filteredMessages.length }} 条，未读 {{ unreadInCurrentTab }} 条）</h3>
          </div>
          <div class="header-right">
            <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
            <el-button v-if="selectedMessages.length > 0" type="danger" plain size="small" @click="handleBatchDelete">
              删除选中 ({{ selectedMessages.length }})
            </el-button>
            <el-button v-if="hasUnreadInCurrent" type="primary" link @click="markAllAsRead">
              全部标记已读
            </el-button>
          </div>
        </div>

        <!-- 消息列表 -->
        <div class="message-list">
          <div
            v-for="(message, index) in filteredMessages"
            :key="index"
            class="message-item"
            :class="{ unread: !message.isRead, selected: selectedMessages.includes(message.id) }"
            @click="handleMessageClick(message)"
          >
            <el-checkbox
              v-if="currentTab !== 'notice'"
              :model-value="selectedMessages.includes(message.id)"
              @change="(val) => handleSelectMessage(message.id, val)"
              @click.stop
              class="message-checkbox"
            />
            <el-avatar :size="56" :src="message.senderAvatar || ''" class="sender-avatar">
              {{ message.senderName?.charAt(0) }}
            </el-avatar>
            <div class="message-content" @click="handleMessageClick(message)">
              <div class="message-header">
                <div class="header-left-info">
                  <h4>{{ message.senderName }}</h4>
                  <el-tag :type="getTagType(message.type)" size="small" effect="light">{{ getTagName(message.type) }}</el-tag>
                </div>
                <span class="message-time">{{ message.time }}</span>
              </div>
              <p class="message-title">{{ message.title || '无标题' }}</p>
              <p class="message-preview">{{ message.content }}</p>
              <div v-if="message.attachments && message.attachments.length > 0" class="attachments">
                <el-tag size="small" type="info" effect="plain">
                  📎 {{ message.attachments.length }}个附件
                </el-tag>
              </div>
            </div>
            <div v-if="!message.isRead" class="unread-dot"></div>
            <el-dropdown trigger="click" @command="(cmd) => handleMessageCommand(cmd, message)" @click.stop class="message-actions">
              <el-button text circle size="small">
                <el-icon><MoreFilled /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="view" icon="View">查看详情</el-dropdown-item>
                  <el-dropdown-item v-if="message.type === 'private'" command="reply" icon="ChatDotRound">回复消息</el-dropdown-item>
                  <el-dropdown-item command="forward" icon="Promotion">转发消息</el-dropdown-item>
                  <el-dropdown-item v-if="!message.isRead" command="markRead" icon="CircleCheck">标记已读</el-dropdown-item>
                  <el-dropdown-item v-else command="markUnread" icon="Clock">标记未读</el-dropdown-item>
                  <el-dropdown-item command="star" :icon="message.isStarred ? 'StarFilled' : 'Star'">
                    {{ message.isStarred ? '取消收藏' : '收藏消息' }}
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" divided icon="Delete" style="color: #f56c6c;">删除消息</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>

          <!-- 空状态 -->
          <el-empty v-if="filteredMessages.length === 0 && !loading" description="暂无消息" :image-size="120">
            <el-button type="primary" @click="showComposeDialog">发送新消息</el-button>
          </el-empty>
        </div>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next, jumper"
            @current-change="loadMessages"
            background
          />
        </div>
      </el-main>
    </el-container>

    <!-- 消息详情对话框 -->
    <el-dialog v-model="detailVisible" title="消息详情" width="700px" destroy-on-close>
      <div v-if="currentMessage" class="detail-content">
        <div class="detail-header">
          <el-avatar :size="64" :src="currentMessage.senderAvatar || ''">
            {{ currentMessage.senderName?.charAt(0) }}
          </el-avatar>
          <div class="detail-sender">
            <h3>{{ currentMessage.senderName }}</h3>
            <p>{{ getTagName(currentMessage.type) }} · {{ currentMessage.time }}</p>
          </div>
          <el-tag :type="getTagType(currentMessage.type)" effect="dark">{{ getTagName(currentMessage.type) }}</el-tag>
        </div>

        <h2 class="detail-title">{{ currentMessage.title }}</h2>

        <div class="detail-body">
          <p>{{ currentMessage.content }}</p>
        </div>

        <div v-if="currentMessage.attachments && currentMessage.attachments.length > 0" class="detail-attachments">
          <h4>📎 附件 ({{ currentMessage.attachments.length }})</h4>
          <div class="attachment-list">
            <div v-for="(file, idx) in currentMessage.attachments" :key="idx" class="attachment-item">
              <el-icon><Document /></el-icon>
              <span>{{ file.name }}</span>
              <el-button type="primary" link size="small" @click="handleDownload(file)">下载</el-button>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="detail-actions">
          <el-button v-if="currentMessage.type === 'private'" type="primary" @click="replyFromDetail">
            💬 回复消息
          </el-button>
          <el-button @click="forwardMessage(currentMessage)">🔗 转发</el-button>
          <el-button @click="toggleStar(currentMessage)">
            {{ currentMessage.isStarred ? '⭐ 取消收藏' : '☆ 收藏' }}
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 写消息/回复对话框 -->
    <el-dialog v-model="composeVisible" :title="composeTitle" width="600px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="composeFormRef" :model="composeForm" :rules="composeRules" label-position="top">
        <el-form-item label="收件人" prop="receiver" v-if="composeType !== 'reply'">
          <el-select
            v-model="composeForm.receiver"
            filterable
            allow-create
            default-first-option
            placeholder="搜索或输入收件人"
            style="width: 100%;"
          >
            <el-option
              v-for="contact in contactList"
              :key="contact.id"
              :label="`${contact.name} (${contact.phone})`"
              :value="contact.phone"
            >
              <span style="float: left">{{ contact.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">{{ contact.phone }}</span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item v-else label="收件人">
          <el-input :value="composeForm.receiverName" disabled />
        </el-form-item>

        <el-form-item label="消息标题" prop="title">
          <el-input v-model="composeForm.title" placeholder="请输入消息标题" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="消息内容" prop="content">
          <el-input
            v-model="composeForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入消息内容..."
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="添加附件">
          <el-upload
            action="#"
            :auto-upload="false"
            :on-change="handleFileChange"
            :file-list="composeForm.fileList"
            multiple
            :limit="5"
          >
            <el-button type="primary" plain>📎 选择文件</el-button>
            <template #tip>
              <div class="upload-tip">支持上传图片、文档等文件，单个文件不超过10MB，最多5个文件</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="composeVisible = false">取消</el-button>
        <el-button type="primary" :loading="sendLoading" @click="handleSend">
          📤 发送消息
        </el-button>
      </template>
    </el-dialog>

    <!-- 转发对话框 -->
    <el-dialog v-model="forwardVisible" title="转发消息" width="500px" destroy-on-close>
      <el-form label-position="top">
        <el-form-item label="选择转发对象">
          <el-select
            v-model="forwardTarget"
            filterable
            placeholder="搜索联系人..."
            style="width: 100%;"
          >
            <el-option
              v-for="contact in contactList"
              :key="contact.id"
              :label="`${contact.name} (${contact.role})`"
              :value="contact.phone"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="附加留言（可选）">
          <el-input v-model="forwardNote" type="textarea" :rows="3" placeholder="可以添加一些备注信息..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="forwardVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmForward">确认转发</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search, ArrowLeft, MoreFilled, View, Edit, Clock, FirstAidKit, ChatDotRound, Delete, Star, StarFilled, Document, Promotion, CircleCheck } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { messageApi } from '../api/request'

const router = useRouter()
const route = useRoute()

const searchKeyword = ref('')
const currentTab = ref('all')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const loading = ref(false)
const showAlertBanner = ref(true)
const selectAll = ref(false)
const selectedMessages = ref([])
const messageList = ref([])
const unreadCount = ref({ all: 12, system: 3, private: 5, notice: 4 })

const detailVisible = ref(false)
const currentMessage = ref(null)

const composeVisible = ref(false)
const composeType = ref('new') // new, reply, forward
const composeTitle = ref('写消息')
const sendLoading = ref(false)
const composeFormRef = ref(null)

const forwardVisible = ref(false)
const forwardTarget = ref('')
const forwardNote = ref('')
const forwardMessage = ref(null)

const contactList = ref([
  { id: 1, name: '王小明妈妈', phone: '13800138001', role: '家长' },
  { id: 2, name: '李华爸爸', phone: '13800138002', role: '家长' },
  { id: 3, name: '张老师', phone: '13800138003', role: '教师' },
  { id: 4, name: '刘园长', phone: '13800138004', role: '管理员' }
])

const composeForm = ref({
  receiver: '',
  receiverName: '',
  title: '',
  content: '',
  fileList: []
})

const composeRules = {
  receiver: [{ required: true, message: '请选择收件人', trigger: 'change' }],
  title: [{ required: true, message: '请输入消息标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入消息内容', trigger: 'blur' }]
}

const tabs = [
  { key: 'all', label: '全部消息', icon: '📨' },
  { key: 'system', label: '系统提醒', icon: '⚠️' },
  { key: 'private', label: '家长私信', icon: '💬' },
  { key: 'notice', label: '公告通知', icon: '📢' }
]

const filteredMessages = computed(() => {
  let result = messageList.value

  if (currentTab.value !== 'all') {
    result = result.filter(m => m.type === currentTab.value)
  }

  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(m =>
      m.content?.toLowerCase().includes(keyword) ||
      m.senderName?.toLowerCase().includes(keyword) ||
      m.title?.toLowerCase().includes(keyword)
    )
  }

  return result
})

const totalUnread = computed(() => Object.values(unreadCount.value).reduce((a, b) => a + b, 0))
const unreadInCurrentTab = computed(() => filteredMessages.value.filter(m => !m.isRead).length)
const hasUnreadInCurrent = computed(() => unreadInCurrentTab.value > 0)

onMounted(() => {
  if (route.query.to) {
    composeForm.value.receiver = route.query.to
    composeForm.value.receiverName = route.query.name || ''
    showComposeDialog()
  }
  loadMessages()
})

const loadMessages = async () => {
  loading.value = true
  try {
    const res = await messageApi.getList({
      page: currentPage.value,
      pageSize: pageSize.value,
      type: currentTab.value === 'all' ? '' : currentTab.value
    })
    if (res.data) {
      messageList.value = res.data.list || []
      total.value = res.data.total || 0
      unreadCount.value = res.data.unreadCount || unreadCount.value
    }
  } catch (error) {
    console.error('加载消息失败:', error)
    ElMessage.error('加载消息失败')
  } finally {
    loading.value = false
  }
}

const switchTab = (tab) => {
  currentTab.value = tab
  currentPage.value = 1
  selectedMessages.value = []
  selectAll.value = false
  loadMessages()
}

const handleSearch = () => {
  currentPage.value = 1
  loadMessages()
}

const handleSelectAll = (val) => {
  if (val) {
    selectedMessages.value = filteredMessages.value.map(m => m.id)
  } else {
    selectedMessages.value = []
  }
}

const handleSelectMessage = (id, val) => {
  if (val) {
    selectedMessages.value.push(id)
  } else {
    selectedMessages.value = selectedMessages.value.filter(msgId => msgId !== id)
  }
}

const handleMessageClick = async (message) => {
  if (!message.isRead) {
    try {
      await messageApi.markAsRead(message.id)
      message.isRead = true
      updateUnreadCount(message.type, -1)
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
  viewMessageDetail(message)
}

const viewMessageDetail = (message) => {
  currentMessage.value = message
  detailVisible.value = true
}

const handleMessageCommand = (command, message) => {
  switch (command) {
    case 'view':
      viewMessageDetail(message)
      break
    case 'reply':
      replyToMessage(message)
      break
    case 'forward':
      forwardMessage(message)
      break
    case 'markRead':
      markAsRead(message)
      break
    case 'markUnread':
      markAsUnread(message)
      break
    case 'star':
      toggleStar(message)
      break
    case 'delete':
      deleteMessage(message)
      break
  }
}

const markAllAsRead = async () => {
  try {
    await messageApi.markAllAsRead()
    messageList.value.forEach(m => m.isRead = true)
    Object.keys(unreadCount.value).forEach(k => unreadCount.value[k] = 0)
    ElMessage.success('✅ 已全部标记为已读')
  } catch (error) {
    console.error('标记已读失败:', error)
    ElMessage.error('操作失败')
  }
}

const markAsRead = async (message) => {
  try {
    await messageApi.markAsRead(message.id)
    message.isRead = true
    updateUnreadCount(message.type, -1)
    ElMessage.success('已标记为已读')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const markAsUnread = async (message) => {
  try {
    await messageApi.markAsUnread(message.id)
    message.isRead = false
    updateUnreadCount(message.type, 1)
    ElMessage.success('已标记为未读')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const toggleStar = async (message) => {
  try {
    message.isStarred = !message.isStarred
    await messageApi.toggleStar(message.id, message.isStarred)
    ElMessage.success(message.isStarred ? '⭐ 已收藏' : '已取消收藏')
  } catch (error) {
    message.isStarred = !message.isStarred
    ElMessage.error('操作失败')
  }
}

const deleteMessage = (message) => {
  ElMessageBox.confirm(
    `确定要删除这条消息吗？"${message.title || message.content?.slice(0, 20)}"`,
    '确认删除',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await messageApi.delete(message.id)
      messageList.value = messageList.value.filter(m => m.id !== message.id)
      selectedMessages.value = selectedMessages.value.filter(id => id !== message.id)
      ElMessage.success('🗑️ 消息已删除')
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedMessages.value.length} 条消息吗？此操作不可恢复！`,
    '批量删除确认',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await messageApi.batchDelete(selectedMessages.value)
      messageList.value = messageList.value.filter(m => !selectedMessages.value.includes(m.id))
      ElMessage.success(`✅ 已成功删除 ${selectedMessages.value.length} 条消息`)
      selectedMessages.value = []
      selectAll.value = false
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

const showComposeDialog = (type = 'new') => {
  composeType.value = type
  if (type === 'new') {
    composeTitle.value = '✏️ 写新消息'
    composeForm.value = {
      receiver: '',
      receiverName: '',
      title: '',
      content: '',
      fileList: []
    }
  }
  composeVisible.value = true
}

const replyToMessage = (message) => {
  composeType.value = 'reply'
  composeTitle.value = '💬 回复消息'
  composeForm.value = {
    receiver: message.senderPhone || '',
    receiverName: message.senderName,
    title: `Re: ${message.title || ''}`,
    content: `\n\n--- 原始消息 ---\n${message.content}`,
    fileList: []
  }
  detailVisible.value = false
  composeVisible.value = true
}

const replyFromDetail = () => {
  replyToMessage(currentMessage.value)
  detailVisible.value = false
}

const forwardMessage = (message) => {
  forwardMessage.value = message
  forwardTarget.value = ''
  forwardNote.value = ''
  detailVisible.value = false
  forwardVisible.value = true
}

const confirmForward = async () => {
  if (!forwardTarget.value) {
    ElMessage.warning('请选择转发对象')
    return
  }
  try {
    await messageApi.forward(forwardMessage.value.id, forwardTarget.value, forwardNote.value)
    ElMessage.success('✅ 消息已转发')
    forwardVisible.value = false
  } catch (error) {
    ElMessage.error('转发失败')
  }
}

const handleSend = async () => {
  if (!composeFormRef.value) return

  await composeFormRef.value.validate(async (valid) => {
    if (!valid) return

    sendLoading.value = true
    try {
      await messageApi.send(composeForm.value)
      ElMessage.success('✅ 消息发送成功！')
      composeVisible.value = false
      loadMessages()
    } catch (error) {
      console.error('发送失败:', error)
      ElMessage.error('发送失败，请重试')
    } finally {
      sendLoading.value = false
    }
  })
}

const handleFileChange = (file) => {
  console.log('文件选择:', file)
}

const handleDownload = (file) => {
  ElMessage.info(`正在下载: ${file.name}`)
}

const handleAlertClick = () => {
  router.push({ path: '/messages', query: { type: 'notice' } })
}

const updateUnreadCount = (type, delta) => {
  if (unreadCount.value[type] !== undefined) {
    unreadCount.value[type] += delta
    if (unreadCount.value[type] < 0) unreadCount.value[type] = 0
  }
  unreadCount.value.all += delta
  if (unreadCount.value.all < 0) unreadCount.value.all = 0
}

const getTagType = (type) => {
  const map = { private: '', system: 'warning', notice: 'success', health: 'danger' }
  return map[type] || 'info'
}

const getTagName = (type) => {
  const map = { private: '家长私信', system: '系统提醒', notice: '公告通知', health: '健康晨检' }
  return map[type] || type
}
</script>

<style scoped>
.messages-container {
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
  gap: 12px;
}

.search-section {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  align-items: center;
}

.category-tabs {
  display: flex;
  justify-content: space-around;
  background: #fff;
  padding: 20px;
  margin-bottom: 2px;
  border-radius: 16px 16px 0 0;
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 14px 28px;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  user-select: none;
}

.tab-item:hover {
  background: #f0f5ff;
}

.tab-item.active {
  background: linear-gradient(135deg, #e6f7ff 0%, #bae7ff 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.15);
}

.tab-icon {
  font-size: 28px;
}

.tab-text {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.tab-item.active .tab-text {
  color: #1890ff;
  font-weight: 600;
}

.tab-badge {
  position: absolute;
  top: 6px;
  right: 10px;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 20px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
}

.header-left h3 {
  margin: 0;
  font-size: 15px;
  color: #333;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.message-list {
  background: #fff;
  border-radius: 0 0 16px 16px;
  overflow: hidden;
  min-height: 400px;
}

.message-item {
  display: flex;
  gap: 16px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.25s;
  border-bottom: 1px solid #f5f5f5;
  position: relative;
  align-items: flex-start;
}

.message-item:hover {
  background: #fafbff;
  padding-left: 24px;
}

.message-item.unread {
  background: linear-gradient(90deg, #e6f7ff 0%, #ffffff 30%);
  border-left: 4px solid #1890ff;
}

.message-item.selected {
  background: #f0f5ff;
}

.message-checkbox {
  margin-top: 16px;
  flex-shrink: 0;
}

.sender-avatar {
  flex-shrink: 0;
  border: 2px solid #e8e8e8;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.header-left-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.message-header h4 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.message-time {
  color: #999;
  font-size: 13px;
  flex-shrink: 0;
}

.message-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin: 0 0 8px 0;
}

.message-preview {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.attachments {
  margin-top: 10px;
}

.unread-dot {
  position: absolute;
  top: 22px;
  right: 60px;
  width: 10px;
  height: 10px;
  background: #ff4d4f;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.1); }
}

.message-actions {
  opacity: 0;
  transition: opacity 0.2s;
  margin-top: 12px;
  flex-shrink: 0;
}

.message-item:hover .message-actions {
  opacity: 1;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 32px 0;
  background: #fff;
}

/* 详情对话框样式 */
.detail-content {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.detail-sender {
  flex: 1;
}

.detail-sender h3 {
  margin: 0 0 6px 0;
  font-size: 20px;
  font-weight: 600;
}

.detail-sender p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.detail-title {
  font-size: 22px;
  font-weight: 600;
  color: #333;
  margin: 0 0 20px 0;
  line-height: 1.4;
}

.detail-body {
  background: #fafafa;
  padding: 24px;
  border-radius: 12px;
  margin-bottom: 20px;
  line-height: 1.8;
  font-size: 15px;
  color: #555;
}

.detail-attachments {
  margin-bottom: 20px;
}

.detail-attachments h4 {
  margin: 0 0 12px 0;
  font-size: 15px;
  color: #666;
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: #f5f5f5;
  border-radius: 8px;
}

.attachment-item span {
  flex: 1;
  font-size: 14px;
}

.detail-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding-top: 16px;
}

.upload-tip {
  color: #999;
  font-size: 12px;
  margin-top: 6px;
}
</style>
