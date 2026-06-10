<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { materialApi, materialRecordApi, materialCategoryApi } from '../../api'

const route = useRoute()
const router = useRouter()
const materialId = route.query.materialId

const loading = ref(false)
const materialInfo = ref(null)
const stockRecords = ref([])
const allMaterials = ref([])
const categoryList = ref([])
const stockDialogVisible = ref(false)
const selectedMaterialId = ref(materialId)

const stockForm = reactive({
  materialId: materialId,
  quantity: 1,
  type: 'IN',
  recordType: 'PURCHASE',
  relatedUser: '',
  remark: ''
})

const recordTypeOptions = [
  { label: '采购入库', value: 'PURCHASE', type: 'IN' },
  { label: '捐赠入库', value: 'DONATION', type: 'IN' },
  { label: '归还入库', value: 'RETURN', type: 'IN' },
  { label: '领用出库', value: 'USE', type: 'OUT' },
  { label: '损耗出库', value: 'DAMAGE', type: 'OUT' },
  { label: '维修出库', value: 'REPAIR', type: 'OUT' }
]

const filteredRecordTypes = computed(() => {
  return recordTypeOptions.filter(item => item.type === stockForm.type)
})

const fetchCategories = async () => {
  const res = await materialCategoryApi.listEnabled()
  categoryList.value = res
}

const getCategoryName = (categoryId) => {
  const category = categoryList.value.find(item => item.id === categoryId)
  return category ? category.name : '-'
}

const fetchMaterialInfo = async () => {
  if (!selectedMaterialId.value) {
    materialInfo.value = null
    return
  }
  const res = await materialApi.getById(selectedMaterialId.value)
  materialInfo.value = res
}

const fetchAllMaterials = async () => {
  const res = await materialApi.list()
  allMaterials.value = res
}

const fetchStockRecords = async () => {
  loading.value = true
  try {
    if (selectedMaterialId.value) {
      // 查询特定物资的库存记录
      const res = await materialRecordApi.getByMaterialId(selectedMaterialId.value)
      stockRecords.value = res.map(item => ({
        ...item,
        materialName: materialInfo.value?.name || '-'
      }))
    } else {
      // 查询所有物资的库存记录
      const allRecords = []
      for (const material of allMaterials.value) {
        try {
          const res = await materialRecordApi.getByMaterialId(material.id)
          res.forEach(item => {
            allRecords.push({
              ...item,
              materialName: material.name,
              materialId: material.id,
              categoryId: material.categoryId
            })
          })
        } catch (error) {
          // 忽略单个物资查询失败的错误
        }
      }
      // 按时间倒序排序
      allRecords.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
      stockRecords.value = allRecords
    }
  } finally {
    loading.value = false
  }
}

const handleMaterialChange = async (id) => {
  selectedMaterialId.value = id
  await fetchMaterialInfo()
  await fetchStockRecords()
}

// 前端业务类型 → 后端业务类型映射
const businessTypeMap = {
  'PURCHASE': 'PURCHASE_IN',
  'DONATION': 'DONATE_IN',
  'RETURN': 'RETURN_IN',
  'USE': 'USE_OUT',
  'DAMAGE': 'LOSS_OUT',
  'REPAIR': 'REPAIR_OUT'
}

const handleStockSubmit = async () => {
  // 验证必填字段
  if (!stockForm.materialId) {
    ElMessage.warning('请选择物资')
    return
  }

  // 映射前端字段到后端DTO字段
  const submitData = {
    materialId: String(stockForm.materialId),
    quantity: stockForm.quantity,
    recordType: stockForm.type === 'IN' ? 1 : 2,
    businessType: businessTypeMap[stockForm.recordType] || stockForm.recordType,
    receiver: stockForm.relatedUser,
    remark: stockForm.remark
  }

  if (stockForm.type === 'IN') {
    await materialRecordApi.stockIn(submitData)
  } else {
    await materialRecordApi.stockOut(submitData)
  }
  ElMessage.success(stockForm.type === 'IN' ? '入库成功' : '出库成功')
  stockDialogVisible.value = false
  await fetchStockRecords()
  await fetchMaterialInfo()
}

const handleOpenStock = (type = 'IN', recordType = 'PURCHASE') => {
  // 如果没有选中物资，清空materialId让用户选择
  stockForm.materialId = selectedMaterialId.value || ''
  stockForm.quantity = 1
  stockForm.type = type
  stockForm.recordType = recordType
  stockForm.relatedUser = ''
  stockForm.remark = ''
  stockDialogVisible.value = true
}

const handleBack = () => {
  if (materialId) {
    router.push(`/material/detail/${materialId}`)
  } else {
    router.push('/material/list')
  }
}

onMounted(async () => {
  await fetchCategories()
  await fetchAllMaterials()
  await fetchMaterialInfo()
  await fetchStockRecords()
})
</script>

<template>
  <div class="material-stock-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">库存管理</h2>
        <p v-if="materialInfo" class="material-info">
          {{ materialInfo.name }} - 当前库存: 
          <span class="highlight">{{ materialInfo.stock }}</span>
        </p>
        <p v-else class="material-info">全部物资 - 显示所有出入库记录</p>
      </div>
      <div>
        <el-dropdown split-button type="success" @click="handleOpenStock('IN', 'PURCHASE')">
          入库
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleOpenStock('IN', 'PURCHASE')">采购入库</el-dropdown-item>
              <el-dropdown-item @click="handleOpenStock('IN', 'DONATION')">捐赠入库</el-dropdown-item>
              <el-dropdown-item @click="handleOpenStock('IN', 'RETURN')">归还入库</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-dropdown split-button type="warning" @click="handleOpenStock('OUT', 'USE')">
          出库
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleOpenStock('OUT', 'USE')">领用出库</el-dropdown-item>
              <el-dropdown-item @click="handleOpenStock('OUT', 'DAMAGE')">损耗出库</el-dropdown-item>
              <el-dropdown-item @click="handleOpenStock('OUT', 'REPAIR')">维修出库</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button @click="handleBack">返回</el-button>
      </div>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true">
        <el-form-item label="选择物资">
          <el-select-v2
            v-model="selectedMaterialId"
            placeholder="全部物资"
            :options="allMaterials.map(item => ({ label: item.name, value: item.id }))"
            filterable
            clearable
            style="width: 240px"
            @change="handleMaterialChange"
          />
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card>
      <template #header>
        <span>出入库记录</span>
      </template>
      <el-table :data="stockRecords" v-loading="loading" stripe style="width: 100%">
        <el-table-column v-if="!selectedMaterialId" prop="materialName" label="物资名称" min-width="160" />
        <el-table-column v-if="!selectedMaterialId" label="分类" min-width="120">
          <template #default="{ row }">
            {{ getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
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
        <el-table-column prop="remark" label="备注" min-width="200" />
      </el-table>
    </el-card>

    <el-dialog v-model="stockDialogVisible" title="出入库管理" width="500px">
      <el-form :model="stockForm" label-width="100px">
        <el-form-item label="选择物资" required>
          <el-select-v2
            v-model="stockForm.materialId"
            placeholder="请选择物资"
            :options="allMaterials.map(item => ({ label: item.name, value: item.id }))"
            filterable
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="stockForm.type">
            <el-radio label="IN">入库</el-radio>
            <el-radio label="OUT">出库</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select v-model="stockForm.recordType" placeholder="请选择业务类型">
            <el-option
              v-for="item in filteredRecordTypes"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="经办人">
          <el-input v-model="stockForm.relatedUser" placeholder="请输入经办人姓名" />
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="stockForm.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="stockForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStockSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.material-stock-page {
  width: 100%;
}

.filter-card {
  margin-bottom: 20px;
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

.material-info {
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

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}
</style>
