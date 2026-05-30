<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { materialApi, materialRepairApi } from '../../api'
import { dictUtils } from '../../api/dict'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const materialId = route.query.materialId

// 权限控制 - 只有ADMIN能删除维修记录，ADMIN/STAFF能编辑
const canDelete = computed(() => userStore.hasPermission(['ADMIN']))
const canEdit = computed(() => userStore.hasPermission(['ADMIN', 'STAFF']))

const loading = ref(false)
const materialInfo = ref(null)
const repairList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)

const repairForm = reactive({
  id: undefined,
  materialId: materialId,
  repairDate: '',
  description: '',
  cost: 0,
  status: 0
})

const fetchMaterialInfo = async () => {
  if (!materialId) return
  const res = await materialApi.getById(materialId)
  materialInfo.value = res
}

const fetchRepairList = async () => {
  if (!materialId) {
    repairList.value = []
    return
  }
  loading.value = true
  try {
    const res = await materialRepairApi.getByMaterialId(materialId)
    repairList.value = res
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  repairForm.id = undefined
  repairForm.repairDate = ''
  repairForm.description = ''
  repairForm.cost = 0
  repairForm.status = 0
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(repairForm, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该维修记录？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await materialRepairApi.delete(row.id)
  ElMessage.success('删除成功')
  fetchRepairList()
}

const handleSubmit = async () => {
  if (isEdit.value) {
    await materialRepairApi.update(repairForm.id, repairForm)
    ElMessage.success('更新成功')
  } else {
    // 新增时不传 id，让后端雪花算法生成
    const { id, ...dataWithoutId } = repairForm
    await materialRepairApi.create(dataWithoutId)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  fetchRepairList()
}

const handleComplete = async (row) => {
  await materialRepairApi.complete(row.id)
  ElMessage.success('标记完成成功')
  fetchRepairList()
}

const handleBack = () => {
  if (materialId) {
    router.push(`/material/detail/${materialId}`)
  } else {
    router.push('/material/list')
  }
}

const getStatusType = (status) => {
  return status === 0 ? 'warning' : 'success'
}

const getStatusLabel = (status) => {
  return dictUtils.formatRepairStatus(status)
}

onMounted(() => {
  fetchMaterialInfo()
  fetchRepairList()
})
</script>

<template>
  <div class="material-repair-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">维修管理</h2>
        <p v-if="materialInfo" class="material-info">{{ materialInfo.name }}</p>
      </div>
      <div>
        <el-button v-if="canEdit" type="primary" @click="handleAdd">新增维修</el-button>
        <el-button @click="handleBack">返回</el-button>
      </div>
    </div>
    
    <el-card>
      <template #header>
        <span>维修记录</span>
      </template>
      <el-table :data="repairList" v-loading="loading" stripe>
        <el-table-column prop="repairDate" label="维修日期" width="120" />
        <el-table-column prop="description" label="维修描述" />
        <el-table-column prop="cost" label="费用" width="100">
          <template #default="{ row }">
            ¥{{ row.cost }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0 && canEdit" type="success" link @click="handleComplete(row)">完成</el-button>
            <el-button v-if="canEdit" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="canDelete" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑维修' : '新增维修'" width="500px">
      <el-form :model="repairForm" label-width="100px">
        <el-form-item label="维修日期" required>
          <el-date-picker v-model="repairForm.repairDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="维修描述" required>
          <el-input v-model="repairForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="费用">
          <el-input-number v-model="repairForm.cost" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="repairForm.status">
            <el-radio :label="0">维修中</el-radio>
            <el-radio :label="1">已完成</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.material-repair-page {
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

.material-info {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}
</style>
