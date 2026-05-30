<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { courseApi, courseScheduleApi, courseCategoryApi, fileApi } from '../../api'
import { dictUtils } from '../../api/dict'

const route = useRoute()
const router = useRouter()
const courseId = route.params.id

const loading = ref(false)
const courseDetail = ref(null)
const courseStats = ref({})
const courseSchedules = ref([])
const categoryList = ref([])

const fetchCourseDetail = async () => {
  loading.value = true
  try {
    const res = await courseApi.getById(courseId)
    courseDetail.value = res
  } finally {
    loading.value = false
  }
}

const fetchCourseStats = async () => {
  // 课程统计API待后端提供
  const res = {}
  courseStats.value = res
}

const fetchCourseSchedules = async () => {
  const res = await courseScheduleApi.getByCourseId(courseId)
  courseSchedules.value = res
}

const fetchCategories = async () => {
  const res = await courseCategoryApi.list()
  categoryList.value = res
}

const getCategoryName = (categoryId) => {
  const category = categoryList.value.find(item => item.id === categoryId)
  return category ? category.name : '-'
}

const handleBack = () => {
  router.push('/course/list')
}

const handleGoToSchedule = () => {
  router.push('/course/schedule')
}

const handleCoverUpload = async (file) => {
  try {
    const res = await fileApi.uploadCourseCover(file.raw)
    courseDetail.value.coverImage = res.url
    await courseApi.update(courseId, { coverImage: res.url })
    ElMessage.success('封面上传成功')
  } catch (error) {
    ElMessage.error('封面上传失败')
  }
}

onMounted(() => {
  Promise.all([
    fetchCourseDetail(),
    fetchCourseStats(),
    fetchCourseSchedules(),
    fetchCategories()
  ])
})
</script>

<template>
  <div class="course-detail-page" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">课程详情</h2>
      <div>
        <el-button type="primary" @click="handleGoToSchedule">去排课</el-button>
        <el-button @click="handleBack">返回列表</el-button>
      </div>
    </div>
    
    <el-tabs v-if="courseDetail">
      <el-tab-pane label="基本信息">
        <el-card>
          <div class="cover-section">
            <el-upload
              class="cover-uploader"
              action="#"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleCoverUpload"
              accept="image/*"
            >
              <div class="cover-wrapper">
                <el-image
                  v-if="courseDetail.coverImage"
                  :src="courseDetail.coverImage"
                  fit="cover"
                  class="course-cover"
                />
                <div v-else class="cover-placeholder">
                  <el-icon :size="40"><Picture /></el-icon>
                  <span>点击上传封面</span>
                </div>
                <div class="cover-overlay">
                  <el-icon><Upload /></el-icon>
                  <span>更换封面</span>
                </div>
              </div>
            </el-upload>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="课程名称">{{ courseDetail.name }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ getCategoryName(courseDetail.categoryId) }}</el-descriptions-item>
            <el-descriptions-item label="适合年龄">{{ courseDetail.minAge }}-{{ courseDetail.maxAge }}岁</el-descriptions-item>
            <el-descriptions-item label="时长">{{ courseDetail.duration }}分钟</el-descriptions-item>
            <el-descriptions-item label="最大人数">{{ courseDetail.maxStudents }}人</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="courseDetail.status === 1 ? 'success' : 'info'">
                {{ courseDetail.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
          <el-divider />
          <h4>课程描述</h4>
          <p>{{ courseDetail.description || '暂无描述' }}</p>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="统计数据" v-if="courseStats">
        <el-card>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-statistic title="总排课次数" :value="courseStats.totalSchedules || 0" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="总预约人数" :value="courseStats.totalBookings || 0" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="平均出勤率" :value="courseStats.attendanceRate || 0" suffix="%" />
            </el-col>
          </el-row>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="近期排课">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>排课记录</span>
              <el-button type="primary" @click="handleGoToSchedule">新增排课</el-button>
            </div>
          </template>
          <el-table :data="courseSchedules" stripe>
            <el-table-column prop="scheduleDate" label="日期" width="120" />
            <el-table-column prop="startTime" label="开始时间" width="100" />
            <el-table-column prop="endTime" label="结束时间" width="100" />
            <el-table-column prop="bookedCount" label="已预约" width="80" />
            <el-table-column prop="maxStudents" label="最大人数" width="80" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="row.status === 0 ? 'success' : 'danger'">
                  {{ row.status === 0 ? '正常' : '已取消' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.course-detail-page {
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

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}

.cover-section {
  margin-bottom: 20px;
}

.cover-uploader {
  display: inline-block;
}

.cover-wrapper {
  position: relative;
  width: 300px;
  height: 180px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  border: 1px dashed #d9d9d9;
}

.course-cover {
  width: 100%;
  height: 100%;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  background-color: #f5f7fa;
}

.cover-placeholder span {
  margin-top: 8px;
  font-size: 14px;
}

.cover-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
}

.cover-wrapper:hover .cover-overlay {
  opacity: 1;
}

.cover-overlay span {
  margin-top: 8px;
  font-size: 14px;
}
</style>
