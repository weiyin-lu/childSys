<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../stores/user'
import { materialApi, materialCategoryApi } from '../../api'
import { dictUtils } from '../../api/dict'

const router = useRouter()
const userStore = useUserStore()

// 权限控制
const canEdit = computed(() => userStore.hasPermission(['ADMIN', 'STAFF']))
const canDelete = computed(() => userStore.hasPermission(['ADMIN']))
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const categoryList = ref([])

const queryParams = reactive({
  current: 1,
  size: 10,
  name: '',
  categoryId: undefined,
  status: undefined
})

const form = reactive({
  id: undefined,
  name: '',
  categoryId: undefined,
  specification: '',
  brand: '',
  supplierId: undefined,
  stock: 0,
  warningStock: 5,
  status: 1
})

const statusOptions = [
  { label: '停用', value: 0 },
  { label: '启用', value: 1 }
]

const fetchData = async () => {
  loading.value = true
  try {
    const res = await materialApi.page(queryParams)
    tableData.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  const res = await materialCategoryApi.listEnabled()
  categoryList.value = res
}

const handleSearch = () => {
  queryParams.current = 1
  fetchData()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.categoryId = undefined
  queryParams.status = undefined
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增物资'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑物资'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该物资？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await materialApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchData()
  })
}

const handleStatusChange = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  await materialApi.changeStatus(row.id, newStatus)
  row.status = newStatus
  ElMessage.success('状态更新成功')
}

const handleViewDetail = (row) => {
  router.push(`/material/detail/${row.id}`)
}

const resetForm = () => {
  form.id = undefined
  form.name = ''
  form.categoryId = undefined
  form.specification = ''
  form.brand = ''
  form.supplierId = undefined
  form.stock = 0
  form.warningStock = 5
  form.status = 1
}

const handleSubmit = async () => {
  if (isEdit.value) {
    await materialApi.update(form.id, form)
    ElMessage.success('更新成功')
  } else {
    // 新增时不传 id，让后端雪花算法生成
    const { id, ...dataWithoutId } = form
    await materialApi.create(dataWithoutId)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  fetchData()
}

const getCategoryName = (categoryId) => {
  const category = categoryList.value.find(item => item.id === categoryId)
  return category ? category.name : '-'
}

const getStockType = (row) => {
  if (row.stock <= 0) return 'danger'
  if (row.stock <= row.warningStock) return 'warning'
  return 'success'
}

onMounted(() => {
  fetchData()
  fetchCategories()
})
</script>

<template>
  <div class="material-list-page">
    <h2 class="page-title">物资列表</h2>
    
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="物资名称">
          <el-input v-model="queryParams.name" placeholder="请输入物资名称" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="请选择分类" clearable>
            <el-option
              v-for="item in categoryList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>物资列表</span>
          <el-button v-if="canEdit" type="primary" @click="handleAdd">新增物资</el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column type="index" width="60" />
        <el-table-column prop="name" label="物资名称" min-width="160" />
        <el-table-column label="分类" min-width="120">
          <template #default="{ row }">
            {{ getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="specification" label="规格" min-width="140" />
        <el-table-column prop="brand" label="品牌" min-width="120" />
        <el-table-column prop="stock" label="库存" width="100">
          <template #default="{ row }">
            <el-tag :type="getStockType(row)">{{ row.stock }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warningStock" label="预警值" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              :disabled="!canEdit"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">详情</el-button>
            <el-button v-if="canEdit" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="canDelete" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="fetchData"
        @size-change="fetchData"
        class="pagination"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="物资名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option
              v-for="item in categoryList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="form.specification" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="form.brand" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="库存">
              <el-input-number v-model="form.stock" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预警值">
              <el-input-number v-model="form.warningStock" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.material-list-page {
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

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}
</style>
