<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { memberApi, courseHourApi, fileApi } from '../../api'
import { dictUtils } from '../../api/dict'

const route = useRoute()
const router = useRouter()
// 会员ID（字符串形式，避免雪花ID精度丢失）
const memberId = route.params.id

const loading = ref(false)
const memberDetail = ref(null)
const parents = ref([])
const statusLogs = ref([])
const hourRecords = ref([])



const fetchMemberDetail = async () => {
  loading.value = true
  try {
    const res = await memberApi.getById(memberId)
    memberDetail.value = res
    parents.value = res.parents || []
  } finally {
    loading.value = false
  }
}

const fetchStatusLogs = async () => {
  try {
    const res = await memberApi.getStatusLogs(memberId)
    statusLogs.value = res
  } catch {
    statusLogs.value = []
  }
}

const fetchHourRecords = async () => {
  const res = await courseHourApi.getByMemberId(memberId)
  hourRecords.value = res
}

const getStatusLabel = (status) => {
  return dictUtils.formatMemberStatus(status)
}

const getStatusType = (status) => {
  const types = ['info', 'warning', 'success', 'danger', 'info']
  return types[status] || 'info'
}

const getHourTypeLabel = (type) => {
  return dictUtils.formatCourseHourType(type)
}

const getHourTypeTag = (type) => {
  const tags = { 1: 'success', 2: 'danger', 3: 'warning' }
  return tags[type] || 'info'
}

const handleBack = () => {
  router.push('/member/list')
}

const handleGoToHours = () => {
  router.push(`/member/hours?memberId=${memberId}`)
}

const handleGoToParents = () => {
  router.push(`/member/parents?memberId=${memberId}`)
}

const handleAvatarUpload = async (file) => {
  try {
    const res = await fileApi.uploadAvatar(file.raw)
    memberDetail.value.avatar = res.url
    await memberApi.update(memberId, { avatar: res.url })
    ElMessage.success('头像上传成功')
  } catch (error) {
    ElMessage.error('头像上传失败')
  }
}

onMounted(() => {
  Promise.all([
    fetchMemberDetail(),
    fetchStatusLogs(),
    fetchHourRecords()
  ])
})
</script>

<template>
  <div class="member-detail-page" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">会员详情</h2>
      <el-button @click="handleBack">返回列表</el-button>
    </div>
    
    <el-tabs v-if="memberDetail">
      <el-tab-pane label="基本信息">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>档案信息</span>
              <el-button type="primary" link @click="handleGoToParents">管理家长</el-button>
            </div>
          </template>
          <div class="avatar-section">
            <el-upload
              class="avatar-uploader"
              action="#"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleAvatarUpload"
              accept="image/*"
            >
              <el-avatar
                :size="80"
                :src="memberDetail.avatar || '/default-avatar.png'"
                class="member-avatar"
              >
                {{ memberDetail.name?.charAt(0) }}
              </el-avatar>
              <div class="avatar-tip">点击更换头像</div>
            </el-upload>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="会员编号">{{ memberDetail.memberNo }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ memberDetail.name }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ memberDetail.gender === 1 ? '男' : '女' }}</el-descriptions-item>
            <el-descriptions-item label="出生日期">{{ memberDetail.birthDate }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(memberDetail.status)">{{ getStatusLabel(memberDetail.status) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="剩余课时">
              <span class="highlight">{{ memberDetail.remainingHours }}</span>
              <el-button type="primary" link size="small" @click="handleGoToHours">管理课时</el-button>
            </el-descriptions-item>
          </el-descriptions>
          
          <el-divider />
          <h4>健康信息</h4>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="体能备注">{{ memberDetail.physicalRemark || '-' }}</el-descriptions-item>
            <el-descriptions-item label="过敏史">{{ memberDetail.allergyInfo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="特殊注意事项">{{ memberDetail.specialNotes || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
        
        <el-card class="mt-20">
          <template #header>
            <span>家长信息</span>
          </template>
          <el-table :data="parents" stripe>
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="phone" label="联系电话" width="150" />
            <el-table-column prop="relation" label="关系" width="100" />
            <el-table-column label="紧急联系人" width="100">
              <template #default="{ row }">
                {{ row.isEmergency === 1 ? '是' : '否' }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="课时记录">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>课时变动记录</span>
              <el-button type="primary" @click="handleGoToHours">购买课时</el-button>
            </div>
          </template>
          <el-table :data="hourRecords" stripe>
            <el-table-column prop="createTime" label="时间" width="160" />
            <el-table-column prop="hours" label="课时变动" width="100">
              <template #default="{ row }">
                <span :class="row.hours > 0 ? 'text-success' : 'text-danger'">
                  {{ row.hours > 0 ? '+' : '' }}{{ row.hours }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getHourTypeTag(row.recordType)">{{ getHourTypeLabel(row.recordType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" />
          </el-table>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="状态变更记录">
        <el-card>
          <template #header>
            <span>会员状态历史</span>
          </template>
          <el-table :data="statusLogs" stripe v-if="statusLogs.length > 0">
            <el-table-column prop="createTime" label="时间" width="160" />
            <el-table-column label="变更" width="200">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.oldStatus)" size="small">{{ getStatusLabel(row.oldStatus) }}</el-tag>
                <span style="margin: 0 6px; color: #909399;">→</span>
                <el-tag :type="getStatusType(row.newStatus)" size="small">{{ getStatusLabel(row.newStatus) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operatorName" label="操作人" width="120" />
            <el-table-column prop="reason" label="原因" />
          </el-table>
          <el-empty v-else description="暂无状态变更记录" />
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.member-detail-page {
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
  margin: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mt-20 {
  margin-top: 20px;
}

.highlight {
  color: #409EFF;
  font-weight: bold;
  font-size: 18px;
  margin-right: 10px;
}

.text-success {
  color: #67c23a;
}

.text-danger {
  color: #f56c6c;
}

.text-gray {
  color: #909399;
  font-size: 12px;
}

.avatar-section {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.avatar-uploader {
  text-align: center;
}

.member-avatar {
  cursor: pointer;
  border: 2px solid #e4e7ed;
  transition: border-color 0.3s;
}

.member-avatar:hover {
  border-color: #409EFF;
}

.avatar-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}
</style>
