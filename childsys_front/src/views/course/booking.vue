<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../stores/user'
import { memberApi, courseScheduleApi, courseBookingApi } from '../../api'
import { dictUtils } from '../../api/dict'

const userStore = useUserStore()
const loading = ref(false)

// 权限控制
const userRole = computed(() => userStore.userInfo?.role || '')
const canBook = computed(() => ['ADMIN', 'STAFF'].includes(userRole.value))
const canCheckIn = computed(() => ['ADMIN', 'COACH'].includes(userRole.value))

const scheduleList = ref([])
const memberList = ref([])
const selectedSchedule = ref(null)
const bookingList = ref([])

// 新增预约弹窗
const createBookingDialogVisible = ref(false)
const createBookingForm = reactive({
  scheduleId: undefined,
  memberId: undefined,
  remark: ''
})

// 预约详情弹窗
const bookingDetailDialogVisible = ref(false)

const queryParams = reactive({
  date: ''
})

const fetchMemberList = async () => {
  const res = await memberApi.list()
  memberList.value = res
}

const memberOptions = computed(() => {
  return memberList.value.map(item => ({
    label: item.name,
    value: item.id
  }))
})

const scheduleOptions = computed(() => {
  return scheduleList.value.map(item => ({
    label: `${item.courseName} - ${item.classDate} ${item.startTime}`,
    value: item.id
  }))
})

const fetchScheduleList = async () => {
  loading.value = true
  try {
    let startDate, endDate
    if (queryParams.date) {
      // 查询指定日期所在周的排课
      const date = new Date(queryParams.date)
      const dayOfWeek = date.getDay() || 7
      const monday = new Date(date)
      monday.setDate(date.getDate() - dayOfWeek + 1)
      const sunday = new Date(monday)
      sunday.setDate(monday.getDate() + 6)
      startDate = monday.toISOString().split('T')[0]
      endDate = sunday.toISOString().split('T')[0]
    } else {
      // 查询当前周的排课
      const today = new Date()
      const dayOfWeek = today.getDay() || 7
      const monday = new Date(today)
      monday.setDate(today.getDate() - dayOfWeek + 1)
      const sunday = new Date(monday)
      sunday.setDate(monday.getDate() + 6)
      startDate = monday.toISOString().split('T')[0]
      endDate = sunday.toISOString().split('T')[0]
    }
    const res = await courseScheduleApi.getByDateRange(startDate, endDate)
    scheduleList.value = res || []
  } finally {
    loading.value = false
  }
}

const handleOpenCreateBooking = () => {
  createBookingForm.scheduleId = undefined
  createBookingForm.memberId = undefined
  createBookingForm.remark = ''
  createBookingDialogVisible.value = true
}

const handleSubmitCreateBooking = async () => {
  // 验证必填字段
  if (!createBookingForm.scheduleId) {
    ElMessage.warning('请选择排课')
    return
  }
  if (!createBookingForm.memberId) {
    ElMessage.warning('请选择会员')
    return
  }
  
  const submitData = {
    scheduleId: createBookingForm.scheduleId,
    memberId: createBookingForm.memberId
  }
  try {
    await courseBookingApi.book(submitData)
    ElMessage.success('预约成功')
    createBookingDialogVisible.value = false
    // 如果当前有选中的排课，刷新预约列表
    if (selectedSchedule.value) {
      fetchBookingList(selectedSchedule.value.id)
    }
  } catch (e) {
    // 错误已在响应拦截器中显示
  }
}

const handleViewBooking = async (schedule) => {
  selectedSchedule.value = schedule
  await fetchBookingList(schedule.id)
  bookingDetailDialogVisible.value = true
}

const fetchBookingList = async (scheduleId) => {
  const res = await courseBookingApi.getByScheduleId(scheduleId)
  bookingList.value = res || []
}

const handleCheckIn = async (booking) => {
  await courseBookingApi.checkIn(booking.id)
  ElMessage.success('签到成功')
  fetchBookingList(selectedSchedule.value.id)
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
    fetchBookingList(selectedSchedule.value.id)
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
  fetchBookingList(selectedSchedule.value.id)
}

const handleCancelBooking = async (booking) => {
  const { value: reason } = await ElMessageBox.prompt('请输入取消原因（选填）', '取消预约', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入原因'
  }).catch(() => {})
  
  await courseBookingApi.cancel(booking.id, reason || '')
  ElMessage.success('取消预约成功')
  fetchBookingList(selectedSchedule.value.id)
}

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'success', 3: 'danger', 4: 'warning' }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  return dictUtils.formatBookingStatus(status)
}

const handleSearch = () => {
  fetchScheduleList()
}

onMounted(() => {
  fetchMemberList()
  fetchScheduleList()
})
</script>

<template>
  <div class="course-booking-page">
    <h2 class="page-title">预约管理</h2>
    
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="日期">
          <el-date-picker v-model="queryParams.date" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>本周排课及预约情况</span>
          <el-button v-if="canBook" type="primary" @click="handleOpenCreateBooking">新增预约</el-button>
        </div>
      </template>
      
      <el-table :data="scheduleList" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="classDate" label="日期" width="120" />
        <el-table-column prop="startTime" label="时间" width="120">
          <template #default="{ row }">
            {{ row.startTime }}-{{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="courseName" label="课程" min-width="160" />
        <el-table-column prop="coachName" label="教练" min-width="120" />
        <el-table-column prop="classroom" label="教室" min-width="120" />
        <el-table-column prop="bookedCount" label="已预约" width="90" />
        <el-table-column prop="maxCapacity" label="最大人数" width="100" />
        <el-table-column label="预约状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.bookedCount >= (row.maxCapacity || row.maxStudents) ? 'danger' : 'success'">
              {{ row.bookedCount >= (row.maxCapacity || row.maxStudents) ? '已满' : '可预约' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewBooking(row)">查看预约</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 预约详情弹窗 -->
    <el-dialog v-model="bookingDetailDialogVisible" :title="`${selectedSchedule?.courseName} - 预约列表`" width="700px">
      <div v-if="selectedSchedule" class="booking-header">
        <p>日期：{{ selectedSchedule.classDate }} {{ selectedSchedule.startTime }}-{{ selectedSchedule.endTime }}</p>
        <p>教练：{{ selectedSchedule.coachName || '-' }} | 教室：{{ selectedSchedule.classroom || '-' }}</p>
        <p>已预约：{{ bookingList.length }}/{{ selectedSchedule.maxCapacity || selectedSchedule.maxStudents || 10 }}人</p>
      </div>
      <el-divider />
      <el-table :data="bookingList" stripe size="small">
        <el-table-column prop="memberName" label="会员姓名" width="120" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button v-if="row.status === 1 && canCheckIn" type="success" link size="small" @click="handleCheckIn(row)">签到</el-button>
            <el-button v-if="row.status === 1 && canCheckIn" type="warning" link size="small" @click="handleLeave(row)">请假</el-button>
            <el-button v-if="row.status === 1 && canCheckIn" type="danger" link size="small" @click="handleAbsent(row)">缺席</el-button>
            <el-button v-if="row.status === 1 && canBook" type="info" link size="small" @click="handleCancelBooking(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 新增预约弹窗 -->
    <el-dialog v-model="createBookingDialogVisible" title="新增预约" width="500px">
      <el-form :model="createBookingForm" label-width="100px">
        <el-form-item label="选择排课" required>
          <el-select-v2
            v-model="createBookingForm.scheduleId"
            placeholder="请选择课程排课"
            :options="scheduleOptions"
            filterable
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="选择会员" required>
          <el-select-v2
            v-model="createBookingForm.memberId"
            placeholder="请选择会员"
            :options="memberOptions"
            filterable
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createBookingForm.remark" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createBookingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitCreateBooking">确认预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.course-booking-page {
  width: 100%;
}

.page-title {
  margin-bottom: 20px;
  font-size: 20px;
  color: #303133;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.booking-header {
  margin-bottom: 15px;
}

.booking-header h4 {
  margin: 0 0 5px 0;
}

.booking-header p {
  margin: 0;
  color: #909399;
}

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}
</style>
