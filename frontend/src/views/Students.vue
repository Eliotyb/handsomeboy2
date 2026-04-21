<template>
  <div class="students-container">
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h2>学生管理</h2>
        </div>
        <div class="header-right">
          <el-button @click="handleImport">📥 导入学生</el-button>
          <el-button @click="handleExport">📤 导出数据</el-button>
          <el-button type="primary" @click="handleAdd">+ 新增学生</el-button>
        </div>
      </el-header>

      <el-main>
        <!-- 搜索区域 -->
        <div class="search-section">
          <el-input v-model="searchKeyword" placeholder="按学生姓名、学号或家长手机号搜索..." clearable size="large" style="width: 400px;" @keyup.enter="handleSearch">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="classFilter" placeholder="选择班级" clearable style="width: 180px;" @change="handleSearch">
            <el-option label="全部班级" value="" />
            <el-option label="向阳一班" value="xiaoyang" />
            <el-option label="小花二班" value="xiaohua" />
            <el-option label="阳光三班" value="yangguang" />
          </el-select>
          <el-button type="primary" size="large" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button size="large" @click="resetSearch">重置</el-button>
        </div>

        <!-- 筛选标签 -->
        <div class="filter-section">
          <el-radio-group v-model="statusFilter" size="large" @change="handleSearch">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="normal">在园</el-radio-button>
            <el-radio-button label="absent">请假</el-radio-button>
            <el-radio-button label="leave">离园</el-radio-button>
          </el-radio-group>
        </div>

        <!-- 统计卡片 -->
        <el-card class="stats-card" shadow="never">
          <div class="stats-content">
            <div class="stats-info">
              <p class="stats-label">当前总人数</p>
              <h1>{{ totalStudents }}<small>名</small></h1>
              <p class="stats-subtitle">今日出勤率: {{ attendanceRate }}%</p>
            </div>
            <div class="stats-details">
              <div class="stat-item">
                <span class="stat-number">{{ normalCount }}</span>
                <span class="stat-text">在园</span>
              </div>
              <div class="stat-item">
                <span class="stat-number absent">{{ absentCount }}</span>
                <span class="stat-text">请假</span>
              </div>
              <div class="stat-item">
                <span class="stat-number leave">{{ leaveCount }}</span>
                <span class="stat-text">离园</span>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 学生列表 -->
        <div class="student-list">
          <el-card v-for="(student, index) in studentList" :key="index" shadow="hover" class="student-card" @click="viewDetail(student)">
            <div class="card-header">
              <el-avatar :size="64" :src="student.avatar || ''">
                {{ student.name?.charAt(0) }}
              </el-avatar>
              <div class="info-wrapper">
                <div class="name-row">
                  <h3>{{ student.name }}</h3>
                  <el-tag v-if="student.statusTag" :type="student.statusTag.type" size="small" effect="dark">
                    {{ student.statusTag.text }}
                  </el-tag>
                </div>
                <p class="detail-text">班级：{{ student.className }} · 学号：{{ student.studentId }}</p>
                <p class="detail-text">家长：{{ student.parentName }} · {{ student.parentPhone }}</p>
                <div class="tags-row">
                  <el-tag v-for="(tag, idx) in student.tags" :key="idx" size="small" type="info">{{ tag }}</el-tag>
                </div>
              </div>
              <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, student)" @click.stop>
                <el-button text circle class="more-btn">
                  <el-icon><MoreFilled /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="view" icon="View">查看详情</el-dropdown-item>
                    <el-dropdown-item command="edit" icon="Edit">编辑信息</el-dropdown-item>
                    <el-dropdown-item command="attendance" icon="Clock">考勤记录</el-dropdown-item>
                    <el-dropdown-item command="health" icon="FirstAidKit">健康档案</el-dropdown-item>
                    <el-dropdown-item command="message" icon="ChatDotRound">联系家长</el-dropdown-item>
                    <el-dropdown-item command="delete" divided icon="Delete" style="color: #f56c6c;">删除学生</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </el-card>
        </div>

        <!-- 空状态 -->
        <el-empty v-if="studentList.length === 0 && !loading" description="暂无学生数据" :image-size="120">
          <el-button type="primary" @click="handleAdd">立即添加学生</el-button>
        </el-empty>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="loadStudents"
            background
          />
        </div>
      </el-main>
    </el-container>

    <!-- 新增/编辑学生对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增学生' : '编辑学生信息'"
      width="680px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="studentForm" :rules="formRules" label-width="100px" label-position="right">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学生姓名" prop="name">
              <el-input v-model="studentForm.name" placeholder="请输入学生姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学号" prop="studentId">
              <el-input v-model="studentForm.studentId" placeholder="自动生成或手动输入" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="studentForm.gender">
                <el-radio value="male">男</el-radio>
                <el-radio value="female">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthday">
              <el-date-picker v-model="studentForm.birthday" type="date" placeholder="选择日期" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属班级" prop="className">
              <el-select v-model="studentForm.className" placeholder="请选择班级" style="width: 100%;">
                <el-option label="向阳一班" value="向阳一班" />
                <el-option label="小花二班" value="小花二班" />
                <el-option label="阳光三班" value="阳光三班" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入园日期" prop="enrollDate">
              <el-date-picker v-model="studentForm.enrollDate" type="date" placeholder="选择日期" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">家长信息</el-divider>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="家长姓名" prop="parentName">
              <el-input v-model="studentForm.parentName" placeholder="请输入家长姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="家长手机" prop="parentPhone">
              <el-input v-model="studentForm.parentPhone" placeholder="请输入手机号码" maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="与孩子关系" prop="relation">
              <el-select v-model="studentForm.relation" placeholder="请选择关系" style="width: 100%;">
                <el-option label="父亲" value="父亲" />
                <el-option label="母亲" value="母亲" />
                <el-option label="祖父/母" value="祖父/母" />
                <el-option label="其他监护人" value="其他监护人" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="家庭住址" prop="address">
              <el-input v-model="studentForm.address" placeholder="请输入家庭住址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注信息" prop="remark">
          <el-input v-model="studentForm.remark" type="textarea" :rows="3" placeholder="过敏史、特殊需求等备注信息" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ dialogType === 'add' ? '确认新增' : '保存修改' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 学生详情对话框 -->
    <el-dialog v-model="detailVisible" title="学生详细信息" width="700px" destroy-on-close>
      <div v-if="currentStudent" class="detail-content">
        <div class="detail-header">
          <el-avatar :size="80" :src="currentStudent.avatar || ''">
            {{ currentStudent.name?.charAt(0) }}
          </el-avatar>
          <div class="detail-info">
            <h3>{{ currentStudent.name }}</h3>
            <p>{{ currentStudent.className }} · 学号：{{ currentStudent.studentId }}</p>
            <el-tag :type="currentStudent.statusTag?.type" effect="dark">{{ currentStudent.statusTag?.text }}</el-tag>
          </div>
        </div>

        <el-descriptions :column="2" border class="detail-descriptions">
          <el-descriptions-item label="性别">{{ currentStudent.gender === 'male' ? '男' : '女' }}</el-descriptions-item>
          <el-descriptions-item label="出生日期">{{ currentStudent.birthday || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="入园日期">{{ currentStudent.enrollDate || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ calculateAge(currentStudent.birthday) }}岁</el-descriptions-item>
          <el-descriptions-item label="家长姓名">{{ currentStudent.parentName || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="家长电话">{{ currentStudent.parentPhone || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="与孩子关系">{{ currentStudent.relation || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="家庭住址" :span="2">{{ currentStudent.address || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="备注信息" :span="2">{{ currentStudent.remark || '无' }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-actions">
          <el-button type="primary" @click="editFromDetail">编辑信息</el-button>
          <el-button @click="viewAttendance">查看考勤</el-button>
          <el-button @click="contactParent">联系家长</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 浮动按钮 -->
    <el-fab class="fab-button" type="primary" @click="handleAdd">
      <el-icon><Plus /></el-icon>
    </el-fab>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Search, ArrowRight, Plus, ArrowLeft, MoreFilled, View, Edit, Clock, FirstAidKit, ChatDotRound, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { studentApi } from '../api/request'

const router = useRouter()

const searchKeyword = ref('')
const classFilter = ref('')
const statusFilter = ref('all')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const totalStudents = ref(0)
const attendanceRate = ref(96.5)
const loading = ref(false)
const studentList = ref([])

const dialogVisible = ref(false)
const dialogType = ref('add')
const submitLoading = ref(false)
const formRef = ref(null)

const detailVisible = ref(false)
const currentStudent = ref(null)

const studentForm = reactive({
  id: null,
  name: '',
  studentId: '',
  gender: 'male',
  birthday: '',
  className: '',
  enrollDate: '',
  parentName: '',
  parentPhone: '',
  relation: '',
  address: '',
  remark: ''
})

const formRules = {
  name: [{ required: true, message: '请输入学生姓名', trigger: 'blur' }],
  className: [{ required: true, message: '请选择班级', trigger: 'change' }],
  parentPhone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

const normalCount = computed(() => studentList.value.filter(s => s.status === 'normal').length)
const absentCount = computed(() => studentList.value.filter(s => s.status === 'absent').length)
const leaveCount = computed(() => studentList.value.filter(s => s.status === 'leave').length)

onMounted(() => {
  loadStudents()
})

const loadStudents = async () => {
  loading.value = true
  try {
    const res = await studentApi.getList({
      page: currentPage.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value,
      classFilter: classFilter.value,
      statusFilter: statusFilter.value
    })
    if (res.data) {
      studentList.value = res.data.records || []
      total.value = res.data.total || 0
      totalStudents.value = res.data.total || 0
      if (res.data.attendanceRate) {
        attendanceRate.value = res.data.attendanceRate
      }
    }
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载学生列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadStudents()
}

const resetSearch = () => {
  searchKeyword.value = ''
  classFilter.value = ''
  statusFilter.value = 'all'
  handleSearch()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadStudents()
}

const handleAdd = () => {
  dialogType.value = 'add'
  resetForm()
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(studentForm, {
    id: null,
    name: '',
    studentId: `STU${Date.now().toString().slice(-8)}`,
    gender: 'male',
    birthday: '',
    className: '',
    enrollDate: '',
    parentName: '',
    parentPhone: '',
    relation: '',
    address: '',
    remark: ''
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (dialogType.value === 'add') {
        await studentApi.create(studentForm)
        ElMessage.success('✅ 学生添加成功！')
      } else {
        await studentApi.update(studentForm.id, studentForm)
        ElMessage.success('✅ 学生信息更新成功！')
      }
      dialogVisible.value = false
      loadStudents()
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error(dialogType.value === 'add' ? '添加失败，请重试' : '更新失败，请重试')
    } finally {
      submitLoading.value = false
    }
  })
}

const viewDetail = (student) => {
  currentStudent.value = student
  detailVisible.value = true
}

const editFromDetail = () => {
  detailVisible.value = false
  handleEdit(currentStudent.value)
}

const handleEdit = (student) => {
  dialogType.value = 'edit'
  Object.assign(studentForm, {
    id: student.id,
    name: student.name,
    studentId: student.studentId,
    gender: student.gender || 'male',
    birthday: student.birthday || '',
    className: student.className || '',
    enrollDate: student.enrollDate || '',
    parentName: student.parentName || '',
    parentPhone: student.parentPhone || '',
    relation: student.relation || '',
    address: student.address || '',
    remark: student.remark || ''
  })
  dialogVisible.value = true
}

const handleCommand = (command, student) => {
  switch (command) {
    case 'view':
      viewDetail(student)
      break
    case 'edit':
      handleEdit(student)
      break
    case 'delete':
      handleDelete(student)
      break
    case 'attendance':
      ElMessage.info(`查看 ${student.name} 的考勤记录`)
      break
    case 'health':
      ElMessage.info(`查看 ${student.name} 的健康档案`)
      break
    case 'message':
      router.push({ path: '/messages', query: { to: student.parentPhone, name: student.parentName } })
      break
  }
}

const handleDelete = (student) => {
  ElMessageBox.confirm(
    `确定要删除学生"${student.name}"吗？此操作不可恢复！`,
    '⚠️ 危险操作确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      distinguishCancelAndClose: true
    }
  ).then(async () => {
    try {
      await studentApi.delete(student.id)
      ElMessage.success('🗑️ 已成功删除该学生')
      loadStudents()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败，请重试')
    }
  }).catch((action) => {
    if (action === 'cancel') {
      ElMessage.info('已取消删除操作')
    }
  })
}

const handleImport = () => {
  ElMessage.info('导入功能：支持Excel文件批量导入学生信息')
}

const handleExport = () => {
  ElMessageBox.confirm(
    '确定要导出当前筛选条件下的所有学生数据吗？',
    '导出确认',
    { confirmButtonText: '确定导出', cancelButtonText: '取消', type: 'info' }
  ).then(() => {
    ElMessage.success('📊 正在生成Excel文件，请稍候...')
    setTimeout(() => {
      ElMessage.success('✅ 文件已开始下载')
    }, 1500)
  }).catch(() => {})
}

const viewAttendance = () => {
  ElMessage.info(`查看 ${currentStudent.value?.name} 的考勤记录`)
  detailVisible.value = false
}

const contactParent = () => {
  if (currentStudent.value?.parentPhone) {
    ElMessageBox.alert(
      `家长联系方式：${currentStudent.value.parentName}\n电话：${currentStudent.value.parentPhone}`,
      '联系家长',
      { confirmButtonText: '我知道了' }
    )
  } else {
    ElMessage.warning('该学生未登记家长联系方式')
  }
  detailVisible.value = false
}

const calculateAge = (birthday) => {
  if (!birthday) return 0
  const birth = new Date(birthday)
  const now = new Date()
  let age = now.getFullYear() - birth.getFullYear()
  const monthDiff = now.getMonth() - birth.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && now.getDate() < birth.getDate())) {
    age--
  }
  return age
}
</script>

<style scoped>
.students-container {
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
  flex-wrap: wrap;
  align-items: center;
}

.filter-section {
  margin-bottom: 20px;
}

.stats-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  margin-bottom: 28px;
  color: #fff;
}

.stats-card :deep(.el-card__body) {
  padding: 28px;
}

.stats-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-label {
  opacity: 0.9;
  font-size: 15px;
  margin-bottom: 8px;
}

.stats-content h1 {
  font-size: 52px;
  font-weight: bold;
  margin: 0;
  color: #fff;
}

.stats-content h1 small {
  font-size: 18px;
  margin-left: 8px;
  opacity: 0.9;
}

.stats-subtitle {
  opacity: 0.85;
  font-size: 14px;
  margin-top: 8px;
}

.stats-details {
  display: flex;
  gap: 40px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
}

.stat-number.absent {
  color: #ffd666;
}

.stat-number.leave {
  color: #ffccc7;
}

.stat-text {
  font-size: 13px;
  opacity: 0.85;
}

.student-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(420px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.student-card {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 16px;
  overflow: hidden;
}

.student-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.12);
}

.card-header {
  display: flex;
  gap: 16px;
  position: relative;
  padding: 8px;
}

.more-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  opacity: 0;
  transition: opacity 0.3s;
}

.student-card:hover .more-btn {
  opacity: 1;
}

.info-wrapper {
  flex: 1;
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.name-row h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.detail-text {
  color: #666;
  font-size: 13px;
  margin: 4px 0;
  line-height: 1.5;
}

.tags-row {
  display: flex;
  gap: 8px;
  margin-top: 10px;
  flex-wrap: wrap;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}

.fab-button {
  position: fixed;
  right: 40px;
  bottom: 60px;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  z-index: 999;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.4);
}

/* 详情对话框样式 */
.detail-content {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  gap: 24px;
  align-items: center;
  margin-bottom: 28px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.detail-info h3 {
  margin: 0 0 8px 0;
  font-size: 22px;
  font-weight: 600;
}

.detail-info p {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 14px;
}

.detail-descriptions {
  margin-bottom: 24px;
}

.detail-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}
</style>
