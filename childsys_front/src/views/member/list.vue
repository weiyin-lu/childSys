 <script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../stores/user'
import { memberApi } from '../../api'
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

const queryParams = reactive({
  current: 1,
  size: 10,
  name: '',
  memberNo: '',
  status: undefined
})

const form = reactive({
  id: undefined,
  name: '',
  memberNo: '',
  gender: 1,
  birthDate: '',
  photo: '',
  physicalRemark: '',
  allergyInfo: '',
  specialNotes: '',
  status: 2,
  parents: []
})

const statusOptions = [
  { label: '意向客户', value: 0 },
  { label: '体验会员', value: 1 },
  { label: '正式会员', value: 2 },
  { label: '暂停会员', value: 3 },
  { label: '已退会', value: 4 }
]

const genderOptions = [
  { label: '男', value: 1 },
  { label: '女', value: 0 }
]

const fetchData = async () => {
  loading.value = true
  try {
    const res = await memberApi.page(queryParams)
    tableData.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.current = 1
  fetchData()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.memberNo = ''
  queryParams.status = undefined
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增会员'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑会员'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该会员？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await memberApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchData()
  })
}

const handleViewDetail = (row) => {
  // ID已经是字符串形式，直接传入URL
  router.push(`/member/detail/${row.id}`)
}

const resetForm = () => {
  form.id = undefined
  form.name = ''
  form.memberNo = ''
  form.gender = 1
  form.birthDate = ''
  form.photo = ''
  form.physicalRemark = ''
  form.allergyInfo = ''
  form.specialNotes = ''
  form.status = 2
  form.parents = []
}

// 生成会员编号（用于显示，实际由后端生成）
const generateMemberNo = () => {
  const date = new Date()
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const random = String(Math.floor(Math.random() * 1000)).padStart(3, '0')
  return `M${year}${month}${day}${random}`
}

const handleSubmit = async () => {
  if (isEdit.value) {
    await memberApi.update(form.id, form)
    ElMessage.success('更新成功')
  } else {
    // 新增时不传 id 和 memberNo，让后端自动生成
    const { id, memberNo, ...dataWithoutId } = form
    await memberApi.create(dataWithoutId)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  fetchData()
}

// 批量导入
const importDialogVisible = ref(false)
const importFileList = ref([])
const importLoading = ref(false)

const handleOpenImport = () => {
  importFileList.value = []
  importDialogVisible.value = true
}

const handleImportSubmit = async () => {
  if (importFileList.value.length === 0) {
    ElMessage.warning('请选择要导入的文件')
    return
  }
  
  importLoading.value = true
  try {
    const file = importFileList.value[0].raw
    const reader = new FileReader()
    reader.onload = async (e) => {
      try {
        const jsonData = JSON.parse(e.target.result)
        if (!Array.isArray(jsonData)) {
          ElMessage.error('文件格式错误：必须是JSON数组')
          importLoading.value = false
          return
        }
        const res = await memberApi.batchImport(jsonData)
        ElMessage.success(`成功导入 ${res} 条会员数据`)
        importDialogVisible.value = false
        fetchData()
      } catch (error) {
        ElMessage.error('文件解析失败，请检查JSON格式')
      } finally {
        importLoading.value = false
      }
    }
    reader.readAsText(file)
  } catch (error) {
    ElMessage.error('文件读取失败')
    importLoading.value = false
  }
}

const downloadTemplate = () => {
  const template = [
    {
      name: '张三',
      memberNo: 'M2024001',
      gender: 1,
      birthDate: '2018-01-01',
      physicalRemark: '身体健康',
      allergyInfo: '无',
      specialNotes: '无',
      status: 2,
      parents: [
        {
          name: '张大三',
          phone: '13800138001',
          relation: 'FATHER',
          emergencyContact: '1'
        }
      ]
    }
  ]
  const blob = new Blob([JSON.stringify(template, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '会员导入模板.json'
  link.click()
  URL.revokeObjectURL(url)
}

const handleAddParent = () => {
  form.parents.push({
    name: '',
    phone: '',
    emergencyContact: '',
    relation: ''
  })
}

const handleRemoveParent = (index) => {
  form.parents.splice(index, 1)
}

const getStatusLabel = (status) => {
  return dictUtils.formatMemberStatus(status)
}

const getStatusType = (status) => {
  const types = ['info', 'warning', 'success', 'danger', 'info']
  return types[status] || 'info'
}

// 变更会员状态
const statusDialogVisible = ref(false)
const statusForm = reactive({
  memberId: undefined,
  memberName: '',
  status: undefined,
  reason: ''
})

const handleOpenStatusChange = (row) => {
  statusForm.memberId = row.id
  statusForm.memberName = row.name
  statusForm.status = row.status
  statusForm.reason = ''
  statusDialogVisible.value = true
}

const handleStatusChangeSubmit = async () => {
  await memberApi.changeStatus(statusForm.memberId, statusForm.status, statusForm.reason)
  ElMessage.success('状态变更成功')
  statusDialogVisible.value = false
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<template>
  <div class="member-list-page">
    <h2 class="page-title">会员列表</h2>
    
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="姓名">
          <el-input v-model="queryParams.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="会员编号">
          <el-input v-model="queryParams.memberNo" placeholder="请输入编号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 160px">
            <el-option label="意向客户" :value="0" />
            <el-option label="体验会员" :value="1" />
            <el-option label="正式会员" :value="2" />
            <el-option label="暂停会员" :value="3" />
            <el-option label="已退会" :value="4" />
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
          <span>会员列表</span>
          <div>
            <el-button v-if="canEdit" type="success" @click="handleOpenImport" style="margin-right: 10px;">批量导入</el-button>
            <el-button v-if="canEdit" type="primary" @click="handleAdd">新增会员</el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column type="index" width="60" />
        <el-table-column prop="memberNo" label="会员编号" min-width="140" />
        <el-table-column prop="name" label="姓名" min-width="120" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="birthDate" label="出生日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remainingHours" label="剩余课时" width="100" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">详情</el-button>
            <el-button v-if="canEdit" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="canEdit" type="warning" link @click="handleOpenStatusChange(row)">变更状态</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="0">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
        </el-row>
        <!-- 新增时显示状态选择，编辑时隐藏（使用专门的状态变更按钮） -->
        <el-form-item v-if="!isEdit" label="会员状态">
          <el-select v-model="form.status" placeholder="请选择会员状态" style="width: 100%">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="体能备注">
          <el-input v-model="form.physicalRemark" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="过敏史">
          <el-input v-model="form.allergyInfo" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="特殊注意事项">
          <el-input v-model="form.specialNotes" type="textarea" :rows="2" />
        </el-form-item>
        
        <el-divider>家长信息</el-divider>
        <div v-for="(parent, index) in form.parents" :key="index" class="parent-item">
          <el-row :gutter="10">
            <el-col :span="6">
              <el-input v-model="parent.name" placeholder="姓名" />
            </el-col>
            <el-col :span="6">
              <el-input v-model="parent.phone" placeholder="联系电话" />
            </el-col>
            <el-col :span="6">
              <el-input v-model="parent.relation" placeholder="关系" />
            </el-col>
            <el-col :span="6">
              <el-button type="danger" link @click="handleRemoveParent(index)">删除</el-button>
            </el-col>
          </el-row>
        </div>
        <el-button type="primary" link @click="handleAddParent">+ 添加家长</el-button>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>

    <!-- 批量导入弹窗 -->
    <el-dialog v-model="importDialogVisible" title="批量导入会员" width="500px">
      <el-alert
        title="导入说明"
        description="请上传JSON格式的文件，文件内容必须是会员对象数组。点击下载模板查看格式。"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      />
      <el-form label-width="100px">
        <el-form-item label="模板下载">
          <el-button type="primary" link @click="downloadTemplate">下载导入模板</el-button>
        </el-form-item>
        <el-form-item label="选择文件" required>
          <el-upload
            v-model:file-list="importFileList"
            accept=".json"
            :auto-upload="false"
            :limit="1"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">只能上传JSON文件</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleImportSubmit" :loading="importLoading">开始导入</el-button>
      </template>
    </el-dialog>

    <!-- 变更会员状态弹窗 -->
    <el-dialog v-model="statusDialogVisible" title="变更会员状态" width="500px">
      <el-form :model="statusForm" label-width="100px">
        <el-form-item label="会员姓名">
          <el-input v-model="statusForm.memberName" disabled />
        </el-form-item>
        <el-form-item label="新状态" required>
          <el-select v-model="statusForm.status" placeholder="请选择新状态" style="width: 100%">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="变更原因">
          <el-input v-model="statusForm.reason" type="textarea" :rows="3" placeholder="请输入状态变更原因（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStatusChangeSubmit">确认变更</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.member-list-page {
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

.parent-item {
  margin-bottom: 10px;
}

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}
</style>
