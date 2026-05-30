<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { dashboardApi, statisticsApi, memberApi, materialApi } from '../../api'

const stats = ref({
  totalMembers: 0,
  todayCourses: 0,
  stockWarning: 0,
  todayBookings: 0
})

const memberStatusData = ref([])
const memberAgeData = ref([])
const memberGrowthData = ref({ dates: [], counts: [] })
const incomeData = ref({ dates: [], amounts: [] })

const courseBookingData = ref({ courses: [], bookingCounts: [], checkInRates: [] })
const hourConsumptionData = ref({ categories: [], consumedHours: [] })
const materialStockData = ref({ totalStock: 0, warningCount: 0, categoryStats: [] })
const bookingTimeData = ref({ timeSlots: [], bookingCounts: [] })

const lowHoursMembers = ref([])
const lowStockMaterials = ref([])

const loading = ref(false)
const warningLoading = ref(false)

const router = useRouter()

const fetchStats = async () => {
  loading.value = true
  try {
    const res = await dashboardApi.getDashboard()
    stats.value = res
  } finally {
    loading.value = false
  }
}

const fetchMemberStatus = async () => {
  const res = await statisticsApi.getMemberStatus()
  // 后端返回: { statusNames: [], counts: [], percentages: [] }
  memberStatusData.value = res.statusNames?.map((name, index) => ({
    name,
    value: res.counts?.[index] || 0
  })) || []
}

const fetchMemberAge = async () => {
  const res = await statisticsApi.getMemberAge()
  // 后端返回: { ageRanges: [], counts: [] }
  memberAgeData.value = res.ageRanges?.map((range, index) => ({
    name: range,
    value: res.counts?.[index] || 0
  })) || []
}

const fetchMemberGrowth = async () => {
  const endDate = new Date().toISOString().split('T')[0]
  const startDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
  const res = await statisticsApi.getMemberGrowth(startDate, endDate)
  // 后端返回: { dates: [], newMembers: [], totalMembers: [] }
  memberGrowthData.value = {
    dates: res.dates || [],
    counts: res.newMembers || []
  }
}

const fetchIncomeTrend = async () => {
  const endDate = new Date().toISOString().split('T')[0]
  const startDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
  const res = await statisticsApi.getIncomeTrend(startDate, endDate)
  // 后端返回: { dates: [], amounts: [], sourceDistribution: {} }
  incomeData.value = {
    dates: res.dates || [],
    amounts: res.amounts || []
  }
}

const fetchCourseBooking = async () => {
  const endDate = new Date().toISOString().split('T')[0]
  const startDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
  const res = await statisticsApi.getCourseBooking(startDate, endDate)
  // 后端返回: { courseNames: [], bookingCounts: [], checkInRates: [] }
  courseBookingData.value = {
    courses: res.courseNames || [],
    bookingCounts: res.bookingCounts || [],
    checkInRates: res.checkInRates || []
  }
}

const fetchHourConsumption = async () => {
  const endDate = new Date().toISOString().split('T')[0]
  const startDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
  const res = await statisticsApi.getHourConsumption(startDate, endDate)
  // 后端返回: { categoryNames: [], consumedHours: [], avgHoursPerTime: [] }
  hourConsumptionData.value = {
    categories: res.categoryNames || [],
    consumedHours: res.consumedHours || []
  }
}

const fetchMaterialStock = async () => {
  const res = await statisticsApi.getMaterialStock()
  // 后端返回: { categoryNames: [], totalCounts: [], warningCounts: [] }
  const categoryStats = res.categoryNames?.map((name, index) => ({
    name,
    value: res.totalCounts?.[index] || 0
  })) || []
  materialStockData.value = {
    totalStock: res.totalCounts?.reduce((a, b) => a + b, 0) || 0,
    warningCount: res.warningCounts?.reduce((a, b) => a + b, 0) || 0,
    categoryStats
  }
}

const fetchBookingTime = async () => {
  const endDate = new Date().toISOString().split('T')[0]
  const startDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
  const res = await statisticsApi.getBookingTime(startDate, endDate)
  // 后端返回: { timeSlots: [], bookingCounts: [] }
  bookingTimeData.value = {
    timeSlots: res.timeSlots || [],
    bookingCounts: res.bookingCounts || []
  }
}

const memberStatusOption = computed(() => ({
  title: { text: '会员状态分布', left: 'center' },
  tooltip: { trigger: 'item' },
  legend: { bottom: '5%' },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    data: memberStatusData.value,
    emphasis: {
      itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' }
    }
  }]
}))

const memberAgeOption = computed(() => ({
  title: { text: '会员年龄分布', left: 'center' },
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: memberAgeData.value.map(item => item.name) },
  yAxis: { type: 'value' },
  series: [{
    data: memberAgeData.value.map(item => item.value),
    type: 'bar',
    itemStyle: { color: '#409EFF' }
  }]
}))

const memberGrowthOption = computed(() => ({
  title: { text: '会员增长趋势（近30天）', left: 'center' },
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: memberGrowthData.value.dates },
  yAxis: { type: 'value' },
  series: [{
    data: memberGrowthData.value.counts,
    type: 'line',
    smooth: true,
    itemStyle: { color: '#67C23A' },
    areaStyle: { color: 'rgba(103, 194, 58, 0.2)' }
  }]
}))

const incomeOption = computed(() => ({
  title: { text: '收入趋势（近30天）', left: 'center' },
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: incomeData.value.dates },
  yAxis: { type: 'value' },
  series: [{
    data: incomeData.value.amounts,
    type: 'line',
    smooth: true,
    itemStyle: { color: '#E6A23C' },
    areaStyle: { color: 'rgba(230, 162, 60, 0.2)' }
  }]
}))

const courseBookingOption = computed(() => ({
  title: { text: '课程预约统计（近30天）', left: 'center' },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  legend: { data: ['预约数', '签到率'], bottom: '5%' },
  xAxis: { type: 'category', data: courseBookingData.value.courses, axisLabel: { rotate: 30 } },
  yAxis: [
    { type: 'value', name: '预约数' },
    { type: 'value', name: '签到率%', max: 100 }
  ],
  series: [
    {
      name: '预约数',
      type: 'bar',
      data: courseBookingData.value.bookingCounts,
      itemStyle: { color: '#409EFF' }
    },
    {
      name: '签到率',
      type: 'line',
      yAxisIndex: 1,
      data: courseBookingData.value.checkInRates,
      itemStyle: { color: '#67C23A' }
    }
  ]
}))

const hourConsumptionOption = computed(() => ({
  title: { text: '课时消耗统计（近30天）', left: 'center' },
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: hourConsumptionData.value.categories },
  yAxis: { type: 'value', name: '消耗课时' },
  series: [{
    data: hourConsumptionData.value.consumedHours,
    type: 'bar',
    itemStyle: { color: '#909399' }
  }]
}))

const materialStockOption = computed(() => ({
  title: { text: '物资库存统计', left: 'center' },
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    data: materialStockData.value.categoryStats,
    emphasis: {
      itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' }
    }
  }]
}))

const bookingTimeOption = computed(() => ({
  title: { text: '预约时段分布（近30天）', left: 'center' },
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: bookingTimeData.value.timeSlots },
  yAxis: { type: 'value', name: '预约次数' },
  series: [{
    data: bookingTimeData.value.bookingCounts,
    type: 'bar',
    itemStyle: { color: '#67C23A' }
  }]
}))

const fetchWarnings = async () => {
  warningLoading.value = true
  try {
    const [hoursRes, stockRes] = await Promise.all([
      memberApi.getLowHoursMembers(5),
      materialApi.getWarningStock()
    ])
    // 课时预警数据格式化
    lowHoursMembers.value = (hoursRes || []).map(item => ({
      id: item.id,
      name: item.name,
      remainingHours: item.remainingHours ?? item.totalHours ?? 0,
      phone: item.parentPhone || item.phone || '-'
    }))
    // 库存预警数据格式化
    lowStockMaterials.value = (stockRes || []).map(item => ({
      id: item.id,
      name: item.name,
      stock: item.stock ?? item.quantity ?? 0,
      warningStock: item.warningStock ?? item.minStock ?? 10
    }))
  } finally {
    warningLoading.value = false
  }
}

const goToMemberDetail = (id) => {
  router.push(`/member/detail/${id}`)
}

const goToMaterialDetail = (id) => {
  router.push(`/material/detail/${id}`)
}

const goToMemberHours = () => {
  router.push('/member/hours')
}

const goToMaterialStock = () => {
  router.push('/material/list')
}

onMounted(() => {
  fetchStats()
  fetchMemberStatus()
  fetchMemberAge()
  fetchMemberGrowth()
  fetchIncomeTrend()
  fetchCourseBooking()
  fetchHourConsumption()
  fetchMaterialStock()
  fetchBookingTime()
  fetchWarnings()
})
</script>

<template>
  <div class="dashboard">
    <h2 class="page-title">首页</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-item">
            <el-icon class="stat-icon" color="#409EFF"><UserFilled /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalMembers }}</div>
              <div class="stat-label">会员总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-item">
            <el-icon class="stat-icon" color="#67C23A"><Calendar /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayCourses }}</div>
              <div class="stat-label">今日课程</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-item">
            <el-icon class="stat-icon" color="#E6A23C"><Box /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.stockWarning }}</div>
              <div class="stat-label">库存预警</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-item">
            <el-icon class="stat-icon" color="#F56C6C"><Check /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayBookings }}</div>
              <div class="stat-label">今日预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row warning-row">
      <el-col :span="12">
        <el-card v-loading="warningLoading" class="warning-card">
          <template #header>
            <div class="warning-header">
              <span>课时预警</span>
              <el-tag type="danger" v-if="lowHoursMembers.length > 0">{{ lowHoursMembers.length }}人</el-tag>
              <el-button v-else link type="primary" @click="goToMemberHours">查看全部</el-button>
            </div>
          </template>
          <div class="warning-content">
            <el-empty v-if="lowHoursMembers.length === 0" description="暂无课时不足会员" />
            <el-table v-else :data="lowHoursMembers" size="small" @row-click="(row) => goToMemberDetail(row.id)" style="width: 100%">
              <el-table-column prop="name" label="会员姓名" min-width="80" />
              <el-table-column prop="remainingHours" label="剩余课时" width="90">
                <template #default="{ row }">
                  <el-tag type="danger">{{ row.remainingHours }}课时</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="phone" label="联系电话" min-width="100" show-overflow-tooltip />
            </el-table>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card v-loading="warningLoading" class="warning-card">
          <template #header>
            <div class="warning-header">
              <span>库存预警</span>
              <el-tag type="warning" v-if="lowStockMaterials.length > 0">{{ lowStockMaterials.length }}项</el-tag>
              <el-button v-else link type="primary" @click="goToMaterialStock">查看全部</el-button>
            </div>
          </template>
          <div class="warning-content">
            <el-empty v-if="lowStockMaterials.length === 0" description="暂无库存不足物资" />
            <el-table v-else :data="lowStockMaterials" size="small" @row-click="(row) => goToMaterialDetail(row.id)" style="width: 100%">
              <el-table-column prop="name" label="物资名称" min-width="100" show-overflow-tooltip />
              <el-table-column prop="stock" label="当前库存" width="90">
                <template #default="{ row }">
                  <el-tag type="warning">{{ row.stock }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="warningStock" label="预警值" width="70" />
            </el-table>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <v-chart class="chart" :option="memberStatusOption" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <v-chart class="chart" :option="memberAgeOption" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <v-chart class="chart" :option="memberGrowthOption" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <v-chart class="chart" :option="incomeOption" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <v-chart class="chart" :option="courseBookingOption" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <v-chart class="chart" :option="hourConsumptionOption" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <v-chart class="chart" :option="materialStockOption" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <v-chart class="chart" :option="bookingTimeOption" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.page-title {
  margin-bottom: 20px;
  font-size: 20px;
  color: #303133;
}

.stat-item {
  display: flex;
  align-items: center;
}

.stat-icon {
  font-size: 48px;
  margin-right: 15px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.chart-row {
  margin-top: 20px;
}

.chart {
  height: 300px;
}

.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.warning-card {
  min-height: 280px;
}

.warning-content {
  min-height: 200px;
}

.warning-card :deep(.el-card__body) {
  padding: 10px;
}

:deep(.el-table__row) {
  cursor: pointer;
}

:deep(.el-table .cell) {
  white-space: nowrap;
}
</style>
