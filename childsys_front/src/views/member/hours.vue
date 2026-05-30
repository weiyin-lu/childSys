<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { memberApi, courseHourApi, courseApi } from '../../api'
import { dictUtils } from '../../api/dict'

const route = useRoute()
const router = useRouter()
const memberId = route.query.memberId

const loading = ref(false)
const memberInfo = ref(null)
const hourRecords = ref([])
const purchaseDialogVisible = ref(false)
const courseList = ref([])

const purchaseForm = reactive({
  memberId: memberId,
  courseId: undefined,
  hours: 10,
  amount: 0,
  validDays: 365,
  paymentMethod: 'CASH',
  remark: ''
})

// 选中的课程信息
const selectedCourse = computed(() => {
  if (!purchaseForm.courseId) return null
  return courseList.value.find(c => c.id === purchaseForm.courseId) || null
})

// 课程单价
const courseUnitPrice = computed(() => {
  return selectedCourse.value?.price || 0
})

// 根据课时和单价自动计算金额
const computedAmount = computed(() => {
  if (courseUnitPrice.value > 0 && purchaseForm.hours > 0) {
    return courseUnitPrice.value * purchaseForm.hours
  }
  return 0
})

// 选中的会员ID（可被路由参数或用户选择改变）
const selectedMemberId = ref(memberId)

// 监听选中的会员变化，自动加载数据
watch(selectedMemberId, (newId) => {
  if (newId) {
    fetchMemberInfo(newId)
    fetchHourRecords(newId)
  } else {
    memberInfo.value = null
    hourRecords.value = []
  }
})

// 当路由的 memberId 变化时更新选中会员
watch(() => route.query.memberId, (newId) => {
  if (newId && newId !== selectedMemberId.value) {
    selectedMemberId.value = newId
  }
})

// 监听课时数量变化，自动更新金额
watch(() => purchaseForm.hours, (val) => {
  if (courseUnitPrice.value > 0 && val > 0) {
    purchaseForm.amount = courseUnitPrice.value * val
  } else if (!purchaseForm.courseId) {
    // 未选课程时保持原样
  }
})

// 监听课程切换，重新计算金额
watch(() => purchaseForm.courseId, (courseId) => {
  if (courseId && purchaseForm.hours > 0) {
    const course = courseList.value.find(c => c.id === courseId)
    if (course?.price > 0) {
      purchaseForm.amount = course.price * purchaseForm.hours
    }
  }
})

// 会员列表（用于选择）
const memberList = ref([])
const memberSearchText = ref('')

// 过滤后的会员选项
const filteredMemberOptions = computed(() => {
  const search = memberSearchText.value.toLowerCase().trim()
  if (!search) {
    return memberList.value.map(m => ({
      label: m.name + ' (' + m.memberNo + ')',
      value: m.id,
      name: m.name,
      memberNo: m.memberNo
    }))
  }
  return memberList.value.filter(m => {
    return m.name?.toLowerCase().includes(search) ||
           m.memberNo?.toLowerCase().includes(search) ||
           m.phone?.includes(search)
  }).map(m => ({
    label: m.name + ' (' + m.memberNo + ')',
    value: m.id,
    name: m.name,
    memberNo: m.memberNo
  }))
})

const paymentOptions = [
  { label: '现金', value: 'CASH' },
  { label: '微信', value: 'WECHAT' },
  { label: '支付宝', value: 'ALIPAY' },
  { label: '银行卡', value: 'CARD' }
]

const fetchMemberInfo = async (id) => {
  const targetId = id || memberId
  if (!targetId) return
  const res = await memberApi.getById(targetId)
  memberInfo.value = res
}

const fetchHourRecords = async (id) => {
  const targetId = id || memberId
  if (!targetId) {
    hourRecords.value = []
    return
  }
  loading.value = true
  try {
    const res = await courseHourApi.getByMemberId(targetId)
    hourRecords.value = res
  } finally {
    loading.value = false
  }
}

const fetchCourseList = async () => {
  try {
    const res = await courseApi.list()
    courseList.value = res || []
  } catch {
    courseList.value = []
  }
}

const handlePurchase = async () => {
  // 验证必填字段
  if (!purchaseForm.memberId) {
    ElMessage.warning('请选择购买会员')
    return
  }
  if (!purchaseForm.courseId) {
    ElMessage.warning('请选择课程')
    return
  }
  if (!purchaseForm.hours || purchaseForm.hours < 1) {
    ElMessage.warning('请输入课时数量')
    return
  }
  
  // 构建提交数据
  const submitData = {
    memberId: purchaseForm.memberId,
    courseId: purchaseForm.courseId,
    recordType: 1,
    hours: purchaseForm.hours,
    amount: purchaseForm.amount,
    validUntil: null,
    paymentMethod: purchaseForm.paymentMethod,
    remark: purchaseForm.remark
  }
  
  try {
    await courseHourApi.purchase(submitData)
    ElMessage.success('课时购买成功')
    purchaseDialogVisible.value = false
    // 使用购买的会员ID刷新数据，而不是路由中的memberId
    await fetchHourRecords(purchaseForm.memberId)
    await fetchMemberInfo(purchaseForm.memberId)
  } catch (e) {
    // 错误已在请求拦截器中提示，这里不再重复处理
  }
}

const searchMemberId = ref('')
const memberLoading = ref(false)

const handleMemberSearch = async (query) => {
  memberSearchText.value = query
  if (!query || query.length < 1) {
    memberList.value = []
    return
  }
  memberLoading.value = true
  try {
    // 使用分页接口搜索会员 - 分别按姓名和编号搜索
    const [resByName, resByNo] = await Promise.all([
      memberApi.page({ current: 1, size: 10, name: query }),
      memberApi.page({ current: 1, size: 10, memberNo: query })
    ])
    // 合并结果并去重
    const records = [...(resByName.records || []), ...(resByNo.records || [])]
    const uniqueMap = new Map()
    records.forEach(m => uniqueMap.set(m.id, m))
    memberList.value = Array.from(uniqueMap.values())
  } finally {
    memberLoading.value = false
  }
}

const handleOpenPurchase = async () => {
  // 加载课程列表
  await fetchCourseList()
  
  // 如果有当前会员，先加载当前会员
  const currentId = selectedMemberId.value || memberId
  if (currentId) {
    try {
      const member = await memberApi.getById(currentId)
      memberList.value = [member]
      purchaseForm.memberId = currentId
    } catch (e) {
      purchaseForm.memberId = ''
    }
  } else {
    purchaseForm.memberId = ''
  }
  purchaseForm.courseId = undefined
  purchaseForm.hours = 10
  purchaseForm.amount = 0
  purchaseForm.validDays = 365
  purchaseForm.paymentMethod = 'CASH'
  purchaseForm.remark = ''
  purchaseDialogVisible.value = true
}

const getHourTypeLabel = (type) => {
  return dictUtils.formatCourseHourType(type)
}

const getHourTypeTag = (type) => {
  const tags = { 1: 'success', 2: 'danger', 3: 'warning' }
  return tags[type] || 'info'
}

const handleSelectMember = async (id) => {
  if (!id) return
  selectedMemberId.value = id
  // 同时更新查询参数（但不触发重新加载）
  router.replace({ query: { ...route.query, memberId: id } })
}

const handleBack = () => {
  if (memberId) {
    router.push(`/member/detail/${memberId}`)
  } else {
    router.push('/member/list')
  }
}

onMounted(() => {
  if (memberId) {
    selectedMemberId.value = memberId
    fetchMemberInfo()
    fetchHourRecords()
  }
})
</script>

<template>
  <div class="member-hours-page">
    <!-- 未选择会员时显示搜索 -->
    <div v-if="!selectedMemberId" class="member-select-section">
      <h2 class="page-title">课时管理</h2>
      <el-card>
        <div class="member-select-content">
          <h3>请选择要查看的会员</h3>
          <el-select
            v-model="searchMemberId"
            placeholder="请输入姓名/编号/手机号搜索"
            filterable
            remote
            :remote-method="handleMemberSearch"
            :loading="memberLoading"
            style="width: 100%"
            @change="handleSelectMember"
          >
            <el-option
              v-for="item in filteredMemberOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </div>
      </el-card>
    </div>
    
    <!-- 已选择会员时显示课时管理内容 -->
    <template v-else>
      <div class="page-header">
        <div>
          <h2 class="page-title">课时管理</h2>
          <p class="member-info">
            {{ memberInfo?.name || '' }} ({{ memberInfo?.memberNo || '' }}) - 剩余课时: 
            <span class="highlight">{{ memberInfo?.remainingHours || 0 }}</span>
          </p>
        </div>
        <div>
          <el-button type="primary" @click="handleOpenPurchase">购买课时</el-button>
          <el-button @click="handleBack">返回</el-button>
        </div>
      </div>
      
      <el-card>
        <template #header>
          <span>课时变动记录</span>
        </template>
        <el-table :data="hourRecords" v-loading="loading" stripe>
          <el-table-column prop="createTime" label="时间" width="160" />
          <el-table-column prop="hours" label="课时变动" width="100">
            <template #default="{ row }">
              <span :class="row.hours > 0 ? 'text-success' : 'text-danger'">
                {{ row.hours > 0 ? '+' : '' }}{{ row.hours }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getHourTypeTag(row.recordType)">{{ getHourTypeLabel(row.recordType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="课程" min-width="140">
            <template #default="{ row }">
              {{ row.courseName || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="{ row }">
              {{ row.amount ? '¥' + row.amount.toFixed(2) : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="160" />
        </el-table>
      </el-card>
    </template>

    <el-dialog v-model="purchaseDialogVisible" title="购买课时" width="550px">
      <el-form :model="purchaseForm" label-width="100px">
        <!-- 选择购买会员 -->
        <el-form-item label="购买会员" required>
          <el-select
            v-model="purchaseForm.memberId"
            placeholder="请输入姓名/编号/手机号搜索"
            filterable
            clearable
            remote
            :remote-method="handleMemberSearch"
            :loading="memberLoading"
            style="width: 100%"
          >
            <el-option
              v-for="item in filteredMemberOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <!-- 选择课程 -->
        <el-form-item label="选择课程" required>
          <el-select
            v-model="purchaseForm.courseId"
            placeholder="请选择课程（按单价计算）"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.name + ' (¥' + (course.price || 0) + '/节)'"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <!-- 单价提示 -->
        <el-form-item v-if="selectedCourse" label="课程单价">
          <span class="unit-price">¥{{ courseUnitPrice }} / 节</span>
        </el-form-item>
        <el-form-item label="课时数量">
          <el-input-number v-model="purchaseForm.hours" :min="1" />
        </el-form-item>
        <!-- 计算出的金额（只读） -->
        <el-form-item v-if="selectedCourse" label="应付金额">
          <span class="total-amount">¥{{ computedAmount.toFixed(2) }}</span>
        </el-form-item>
        <el-form-item v-else label="金额">
          <el-input-number v-model="purchaseForm.amount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="有效期(天)">
          <el-input-number v-model="purchaseForm.validDays" :min="1" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="purchaseForm.paymentMethod">
            <el-option
              v-for="item in paymentOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="purchaseForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="purchaseDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePurchase">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.member-hours-page {
  width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  color: #303133;
  margin: 0 0 5px 0;
}

.member-info {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.highlight {
  color: #409EFF;
  font-weight: bold;
  font-size: 18px;
}

.text-success {
  color: #67c23a;
}

.text-danger {
  color: #f56c6c;
}

.unit-price {
  color: #e6a23c;
  font-size: 16px;
  font-weight: bold;
}

.total-amount {
  color: #f56c6c;
  font-size: 16px;
  font-weight: bold;
}

.member-select-section {
  margin-bottom: 20px;
}

.member-select-section h2 {
  margin-bottom: 15px;
}

.member-select-content {
  padding: 10px 0;
}

.member-select-content h3 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #303133;
}

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}
</style>
