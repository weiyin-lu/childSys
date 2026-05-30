<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../stores/user'
import { courseApi, courseScheduleApi, signInSheetApi, courseBookingApi } from '../../api'
import { userApi } from '../../api'

const userStore = useUserStore()

// 权限控制
const canEditSchedule = computed(() => userStore.hasPermission(['ADMIN', 'STAFF']))
const canCheckIn = computed(() => userStore.hasPermission(['ADMIN', 'COACH']))

const currentDate = ref(new Date())
const scheduleList = ref([])
const courseList = ref([])
const coachList = ref([])
const scheduleDialogVisible = ref(false)
const checkInDialogVisible = ref(false)
const currentSchedule = ref(null)
const bookingList = ref([])

const scheduleForm = reactive({
  courseId: undefined,
  classDate: '',
  startTime: '',
  maxCapacity: 10,
  coachName: '',
  classroom: ''
})

// 选中的课程
const selectedCourse = computed(() => {
  if (!scheduleForm.courseId) return null
  return courseList.value.find(c => c.id === scheduleForm.courseId) || null
})

// 自动计算的结束时间
const computedEndTime = computed(() => {
  if (!selectedCourse.value || !scheduleForm.startTime) return ''
  const duration = selectedCourse.value.duration || 60
  // startTime 格式为 HH:mm:ss
  const parts = scheduleForm.startTime.split(':')
  const date = new Date()
  date.setHours(parseInt(parts[0]), parseInt(parts[1]), parseInt(parts[2] || 0))
  date.setMinutes(date.getMinutes() + duration)
  return date.toTimeString().slice(0, 8)
})

const weekDays = computed(() => {
  const days = []
  const startOfWeek = new Date(currentDate.value)
  startOfWeek.setDate(startOfWeek.getDate() - startOfWeek.getDay() + 1)
  
  for (let i = 0; i < 7; i++) {
    const date = new Date(startOfWeek)
    date.setDate(date.getDate() + i)
    days.push({
      date: date.toISOString().split('T')[0],
      dayName: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'][i]
    })
  }
  return days
})

const fetchScheduleList = async () => {
  const startOfWeek = new Date(currentDate.value)
  startOfWeek.setDate(startOfWeek.getDate() - startOfWeek.getDay() + 1)
  const endOfWeek = new Date(startOfWeek)
  endOfWeek.setDate(endOfWeek.getDate() + 6)
  
  const startDate = startOfWeek.toISOString().split('T')[0]
  const endDate = endOfWeek.toISOString().split('T')[0]
  
  const res = await courseScheduleApi.getByDateRange(startDate, endDate)
  scheduleList.value = res
}

const fetchCourseList = async () => {
  const res = await courseApi.list()
  courseList.value = res
}

const getScheduleByDate = (date) => {
  return scheduleList.value.filter(item => item.classDate === date)
}

const handlePrevWeek = () => {
  currentDate.value = new Date(currentDate.value.setDate(currentDate.value.getDate() - 7))
  fetchScheduleList()
}

const handleNextWeek = () => {
  currentDate.value = new Date(currentDate.value.setDate(currentDate.value.getDate() + 7))
  fetchScheduleList()
}

const fetchCoachList = async () => {
  try {
    const res = await userApi.page({ role: 'COACH', status: 1, current: 1, size: 999 })
    coachList.value = res.records || []
  } catch (e) {
    coachList.value = []
  }
}

const handleAddSchedule = () => {
  scheduleForm.courseId = undefined
  scheduleForm.classDate = ''
  scheduleForm.startTime = ''
  scheduleForm.maxCapacity = 10
  scheduleForm.coachName = ''
  scheduleForm.classroom = ''
  scheduleDialogVisible.value = true
}

const formatTime = (timeValue) => {
  if (!timeValue) return ''
  if (typeof timeValue === 'string') return timeValue
  const date = new Date(timeValue)
  return date.toTimeString().slice(0, 8)
}

const handleSubmitSchedule = async () => {
  const submitData = {
    courseId: scheduleForm.courseId,
    classDate: scheduleForm.classDate,
    startTime: formatTime(scheduleForm.startTime),
    maxCapacity: scheduleForm.maxCapacity,
    coachName: scheduleForm.coachName,
    classroom: scheduleForm.classroom
  }
  try {
    await courseScheduleApi.create(submitData)
    ElMessage.success('排课成功')
    scheduleDialogVisible.value = false
    fetchScheduleList()
  } catch (e) {
    // 错误已在请求拦截器中提示
  }
}

const handleCopyLastWeek = async () => {
  const startOfWeek = new Date(currentDate.value)
  startOfWeek.setDate(startOfWeek.getDate() - startOfWeek.getDay() + 1)
  const targetWeekStart = startOfWeek.toISOString().split('T')[0]
  
  await courseScheduleApi.copyLastWeek(targetWeekStart)
  ElMessage.success('复制上周课表成功')
  fetchScheduleList()
}

const handleCancelSchedule = async (schedule) => {
  await ElMessageBox.confirm('确认取消该排课？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await courseScheduleApi.cancel(schedule.id)
  ElMessage.success('取消成功')
  fetchScheduleList()
}

const handlePrintSignInSheet = async (schedule) => {
  try {
    const res = await signInSheetApi.getData(schedule.id)
    printSignInSheet(res, schedule)
  } catch (error) {
    ElMessage.error('获取签到表失败: ' + (error.message || ''))
  }
}

const handleOpenCheckIn = async (schedule) => {
  currentSchedule.value = schedule
  const res = await courseBookingApi.getByScheduleId(schedule.id)
  bookingList.value = res.filter(item => item.status === 'BOOKED')
  checkInDialogVisible.value = true
}

const handleCheckIn = async (booking) => {
  await courseBookingApi.checkIn(booking.id)
  ElMessage.success('签到成功')
  bookingList.value = bookingList.value.filter(item => item.id !== booking.id)
}

const handleLeave = async (booking) => {
  const { value: reason } = await ElMessageBox.prompt('请输入请假原因', '请假登记', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入原因'
  })
  if (reason) {
    await courseBookingApi.leave(booking.id, reason)
    ElMessage.success('请假登记成功')
    bookingList.value = bookingList.value.filter(item => item.id !== booking.id)
  }
}

const handleAbsent = async (booking) => {
  await ElMessageBox.confirm('确认标记该学员缺席？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await courseBookingApi.absent(booking.id)
  ElMessage.success('缺席标记成功')
  bookingList.value = bookingList.value.filter(item => item.id !== booking.id)
}

const printSignInSheet = (data, schedule) => {
  const printWindow = window.open('', '_blank')
  const html = `
    <!DOCTYPE html>
    <html>
    <head>
      <title>签到表 - ${data.courseName}</title>
      <style>
        body { font-family: Arial, sans-serif; padding: 20px; }
        h2 { text-align: center; margin-bottom: 10px; }
        .info { text-align: center; margin-bottom: 20px; color: #666; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background-color: #f5f7fa; }
        .sign-col { width: 100px; text-align: center; }
        @media print { .no-print { display: none; } }
      </style>
    </head>
    <body>
      <h2>${data.courseName} - 签到表</h2>
      <div class="info">
        ${data.classDate} ${data.startTime}-${data.endTime} | 
        教练：${data.coachName || '-'} | 
        人数：${data.members?.length || 0}/${schedule.maxCapacity || 0}
      </div>
      <button class="no-print" onclick="window.print()">打印</button>
      <table>
        <thead>
          <tr>
            <th>序号</th>
            <th>学员姓名</th>
            <th>会员编号</th>
            <th>家长电话</th>
            <th class="sign-col">签到</th>
          </tr>
        </thead>
        <tbody>
          ${data.members?.map((student, index) => `
            <tr>
              <td>${index + 1}</td>
              <td>${student.memberName}</td>
              <td>${student.memberNo || '-'}</td>
              <td>${student.parentPhone || '-'}</td>
              <td class="sign-col">□</td>
            </tr>
          `).join('') || '<tr><td colspan="5" style="text-align:center;color:#999;">暂无预约学员</td></tr>'}
        </tbody>
      </table>
    </body>
    </html>
  `
  printWindow.document.write(html)
  printWindow.document.close()
}

onMounted(() => {
  fetchScheduleList()
  fetchCourseList()
  fetchCoachList()
})
</script>

<template>
  <div class="course-schedule-page">
    <h2 class="page-title">排课管理</h2>
    
    <el-card>
      <template #header>
        <div class="schedule-header">
          <div class="week-nav">
            <el-button @click="handlePrevWeek"><el-icon><ArrowLeft /></el-icon></el-button>
            <span class="week-title">{{ weekDays[0]?.date }} 至 {{ weekDays[6]?.date }}</span>
            <el-button @click="handleNextWeek"><el-icon><ArrowRight /></el-icon></el-button>
          </div>
          <div v-if="canEditSchedule">
            <el-button type="success" @click="handleCopyLastWeek">复制上周</el-button>
            <el-button type="primary" @click="handleAddSchedule">新增排课</el-button>
          </div>
        </div>
      </template>
      
      <div class="schedule-grid">
        <div v-for="day in weekDays" :key="day.date" class="day-column">
          <div class="day-header">
            <div class="day-name">{{ day.dayName }}</div>
            <div class="day-date">{{ day.date }}</div>
          </div>
          <div class="day-content">
            <div
              v-for="schedule in getScheduleByDate(day.date)"
              :key="schedule.id"
              class="schedule-item"
              :class="{ 'is-cancelled': schedule.status === 0 }"
            >
              <div class="schedule-time">{{ schedule.startTime }}-{{ schedule.endTime }}</div>
              <div class="schedule-course">{{ schedule.courseName }}</div>
              <div class="schedule-info">{{ schedule.bookedCount || 0 }}/{{ schedule.maxCapacity || schedule.maxStudents || 10 }}人</div>
              <div v-if="schedule.status === 0" class="cancelled-tag">已取消</div>
              <div v-else class="schedule-actions">
                <el-button
                  v-if="canCheckIn"
                  type="success"
                  link
                  size="small"
                  @click.stop="handleOpenCheckIn(schedule)"
                >上课签到</el-button>
                <el-button
                  type="primary"
                  link
                  size="small"
                  @click.stop="handlePrintSignInSheet(schedule)"
                >打印签到表</el-button>
                <el-button
                  v-if="canEditSchedule"
                  type="danger"
                  link
                  size="small"
                  @click.stop="handleCancelSchedule(schedule)"
                >取消</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="scheduleDialogVisible" title="新增排课" width="500px">
      <el-form :model="scheduleForm" label-width="100px">
        <el-form-item label="课程" required>
          <el-select v-model="scheduleForm.courseId" placeholder="请选择课程">
            <el-option
              v-for="item in courseList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" required>
          <el-date-picker v-model="scheduleForm.classDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
          <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" required>
              <el-time-picker v-model="scheduleForm.startTime" value-format="HH:mm:ss" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间">
              <div v-if="selectedCourse && scheduleForm.startTime" class="end-time-display">
                <span class="auto-end-time">{{ computedEndTime }}</span>
                <span class="duration-hint">（课程时长 {{ selectedCourse.duration || 60 }} 分钟）</span>
              </div>
              <span v-else class="duration-hint">选择课程和开始时间后自动计算</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="最大人数">
          <el-input-number v-model="scheduleForm.maxCapacity" :min="1" />
        </el-form-item>
        <el-form-item label="教练">
          <el-select v-model="scheduleForm.coachName" placeholder="请选择教练" clearable filterable>
            <el-option
              v-for="item in coachList"
              :key="item.id"
              :label="item.realName"
              :value="item.realName"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="教室">
          <el-input v-model="scheduleForm.classroom" placeholder="请输入教室/场地" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scheduleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitSchedule">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="checkInDialogVisible" :title="`上课签到 - ${currentSchedule?.courseName}`" width="700px">
      <div v-if="bookingList.length === 0" class="empty-booking">
        <el-empty description="暂无可签到的预约学员" />
      </div>
      <el-table v-else :data="bookingList" stripe>
        <el-table-column prop="memberName" label="学员姓名" width="120" />
        <el-table-column prop="memberPhone" label="联系电话" />
        <el-table-column prop="bookingTime" label="预约时间" width="160" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleCheckIn(row)">签到</el-button>
            <el-button type="warning" size="small" @click="handleLeave(row)">请假</el-button>
            <el-button type="danger" size="small" @click="handleAbsent(row)">缺席</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<style scoped>
.course-schedule-page {
  width: 100%;
}

.page-title {
  margin-bottom: 20px;
  font-size: 20px;
  color: #303133;
}

.schedule-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.week-nav {
  display: flex;
  align-items: center;
  gap: 15px;
}

.week-title {
  font-size: 16px;
  font-weight: bold;
}

.schedule-grid {
  display: flex;
  gap: 15px;
  min-height: 400px;
  padding: 10px 0;
}

.day-column {
  flex: 1;
  min-width: 160px;
  display: flex;
  flex-direction: column;
}

.day-header {
  text-align: center;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 12px;
  border: 1px solid #e4e7ed;
}

.day-name {
  font-weight: bold;
  font-size: 14px;
}

.day-date {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.day-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.schedule-item {
  padding: 15px;
  cursor: pointer;
  position: relative;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  background-color: #fff;
  transition: all 0.3s;
  margin-bottom: 12px;
  height: 160px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
}

.schedule-item:last-child {
  margin-bottom: 0;
}

.schedule-item:hover {
  border-color: #409EFF;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.schedule-item.is-cancelled {
  opacity: 0.5;
  background-color: #f5f7fa;
  border-color: #c0c4cc;
}

.schedule-time {
  font-size: 14px;
  color: #409EFF;
  font-weight: bold;
}

.schedule-course {
  font-size: 16px;
  margin: 8px 0;
  font-weight: 500;
}

.schedule-info {
  font-size: 13px;
  color: #909399;
}

.cancelled-tag {
  position: absolute;
  top: 5px;
  right: 5px;
  font-size: 10px;
  color: #f56c6c;
  border: 1px solid #f56c6c;
  padding: 2px 4px;
  border-radius: 2px;
}

.schedule-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
  flex-wrap: wrap;
}

.empty-booking {
  padding: 40px 0;
}

.auto-end-time {
  color: #409eff;
  font-weight: bold;
  font-size: 15px;
}

.duration-hint {
  color: #909399;
  font-size: 13px;
  margin-left: 4px;
}

.end-time-display {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

:deep(.el-card) {
  width: 100%;
}
</style>
