<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { memberApi, parentApi } from '../../api'
import { dictUtils } from '../../api/dict'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const memberId = route.query.memberId

// 权限控制 - 只有ADMIN能删除家长信息，ADMIN/STAFF能编辑
const canDelete = computed(() => userStore.hasPermission(['ADMIN']))
const canEdit = computed(() => userStore.hasPermission(['ADMIN', 'STAFF']))

const loading = ref(false)
const memberInfo = ref(null)
const parents = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

const form = reactive({
  id: undefined,
  memberId: memberId,
  name: '',
  phone: '',
  isEmergency: 0,
  relation: ''
})

const relationOptions = [
  { label: '父亲', value: 'FATHER' },
  { label: '母亲', value: 'MOTHER' },
  { label: '爷爷', value: 'GRANDPA' },
  { label: '奶奶', value: 'GRANDMA' },
  { label: '外公', value: 'M_GRANDPA' },
  { label: '外婆', value: 'M_GRANDMA' },
  { label: '其他', value: 'OTHER' }
]

const fetchMemberInfo = async () => {
  if (!memberId) return
  const res = await memberApi.getById(memberId)
  memberInfo.value = res
}

const fetchParents = async () => {
  if (!memberId) {
    parents.value = []
    return
  }
  loading.value = true
  try {
    const res = await parentApi.getByMemberId(memberId)
    parents.value = res
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增家长'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑家长'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该家长信息？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await parentApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchParents()
  })
}

const resetForm = () => {
  form.id = undefined
  form.name = ''
  form.phone = ''
  form.isEmergency = 0
  form.relation = ''
}

const handleSubmit = async () => {
  if (isEdit.value) {
    await parentApi.update(form.id, form)
    ElMessage.success('更新成功')
  } else {
    // 新增时不传 id，让后端雪花算法生成
    const { id, ...dataWithoutId } = form
    await parentApi.create(dataWithoutId)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  fetchParents()
}

const handleBack = () => {
  if (memberId) {
    router.push(`/member/detail/${memberId}`)
  } else {
    router.push('/member/list')
  }
}

onMounted(() => {
  fetchMemberInfo()
  fetchParents()
})
</script>

<template>
  <div class="member-parents-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">家长信息管理</h2>
        <p v-if="memberInfo" class="member-info">
          会员: {{ memberInfo.name }} ({{ memberInfo.memberNo }})
        </p>
      </div>
      <div>
        <el-button v-if="canEdit" type="primary" @click="handleAdd">新增家长</el-button>
        <el-button @click="handleBack">返回</el-button>
      </div>
    </div>
    
    <el-card>
      <template #header>
        <span>家长列表</span>
      </template>
      <el-table :data="parents" v-loading="loading" stripe>
        <el-table-column type="index" width="50" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="relation" label="关系" width="100">
          <template #default="{ row }">
            {{ dictUtils.formatParentRelation(row.relation) }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column label="紧急联系人" width="100">
          <template #default="{ row }">
            {{ row.isEmergency === 1 ? '是' : '否' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canEdit" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="canDelete" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="parents.length === 0 && !loading" description="暂无家长信息" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="关系" required>
          <el-select v-model="form.relation" placeholder="请选择关系">
            <el-option
              v-for="item in relationOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="紧急联系人">
          <el-radio-group v-model="form.isEmergency">
            <el-radio :value="1">是</el-radio>
            <el-radio :value="0">否</el-radio>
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
.member-parents-page {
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

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100%;
}
</style>
