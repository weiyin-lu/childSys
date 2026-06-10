<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { materialApi, materialCategoryApi, materialRecordApi } from '../../api'
import { dictUtils } from '../../api/dict'

const route = useRoute()
const router = useRouter()
const materialId = route.params.id

const loading = ref(false)
const materialDetail = ref(null)
const materialStats = ref({})
const materialUsageRecords = ref([])
const categoryList = ref([])

const fetchMaterialDetail = async () => {
  loading.value = true
  try {
    const res = await materialApi.getById(materialId)
    materialDetail.value = res
  } finally {
    loading.value = false
  }
}

const fetchMaterialStats = async () => {
  // 物资统计API待后端提供
  const res = {}
  materialStats.value = res
}

const fetchMaterialUsageRecords = async () => {
  const res = await materialRecordApi.getByMaterialId(materialId)
  materialUsageRecords.value = res
}

const fetchCategories = async () => {
  const res = await materialCategoryApi.listEnabled()
  categoryList.value = res
}

const getCategoryName = (categoryId) => {
  const category = categoryList.value.find(item => item.id === categoryId)
  return category ? category.name : '-'
}

const getStockType = (row) => {
  if (!row) return 'info'
  if (row.stock <= 0) return 'danger'
  if (row.stock <= row.warningStock) return 'warning'
  return 'success'
}

const handleBack = () => {
  router.push('/material/list')
}

const handleGoToStock = () => {
  router.push(`/material/stock?materialId=${materialId}`)
}

const handleGoToRepair = () => {
  router.push(`/material/repair?materialId=${materialId}`)
}

onMounted(() => {
  Promise.all([
    fetchMaterialDetail(),
    fetchMaterialStats(),
    fetchMaterialUsageRecords(),
    fetchCategories()
  ])
})
</script>

<template>
  <div class="material-detail-page" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">物资详情</h2>
      <div>
        <el-button type="primary" @click="handleGoToStock">库存管理</el-button>
        <el-button type="warning" @click="handleGoToRepair">维修管理</el-button>
        <el-button @click="handleBack">返回列表</el-button>
      </div>
    </div>
    
    <el-tabs v-if="materialDetail">
      <el-tab-pane label="基本信息">
        <el-card>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="物资名称">{{ materialDetail.name }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ getCategoryName(materialDetail.categoryId) }}</el-descriptions-item>
            <el-descriptions-item label="规格">{{ materialDetail.specification || '-' }}</el-descriptions-item>
            <el-descriptions-item label="品牌">{{ materialDetail.brand || '-' }}</el-descriptions-item>
            <el-descriptions-item label="当前库存">
              <el-tag :type="getStockType(materialDetail)">{{ materialDetail.stock }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="预警值">{{ materialDetail.warningStock }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="materialDetail.status === 1 ? 'success' : 'info'">
                {{ materialDetail.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="使用统计" v-if="materialStats">
        <el-card>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-statistic title="总入库次数" :value="materialStats.totalInCount || 0" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="总出库次数" :value="materialStats.totalOutCount || 0" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="月均使用量" :value="materialStats.monthlyUsage || 0" />
            </el-col>
          </el-row>
          <el-divider />
          <el-row :gutter="20">
            <el-col :span="8">
              <el-statistic title="维修次数" :value="materialStats.repairCount || 0" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="报废次数" :value="materialStats.scrapCount || 0" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="维修总费用" :value="materialStats.totalRepairCost || 0" prefix="¥" />
            </el-col>
          </el-row>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="使用记录">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>出入库记录</span>
              <el-button type="primary" @click="handleGoToStock">新增记录</el-button>
            </div>
          </template>
          <el-table :data="materialUsageRecords" stripe>
            <el-table-column prop="createTime" label="时间" width="160" />
            <el-table-column prop="quantity" label="数量" width="100">
              <template #default="{ row }">
                <span :class="row.recordType === 1 ? 'text-success' : 'text-danger'">
                  {{ row.recordType === 1 ? '+' : '-' }}{{ row.quantity }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="recordType" label="类型" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.recordType === 1" type="success">入库</el-tag>
                <el-tag v-else type="danger">出库</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" />
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.material-detail-page {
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

.text-success {
  color: #67c23a;
}

.text-danger {
  color: #f56c6c;
}

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}
</style>
