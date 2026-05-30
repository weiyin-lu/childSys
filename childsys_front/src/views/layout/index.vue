<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElNotification, ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'
import { authApi } from '../../api'
import { wsClient, WS_MESSAGE_TYPES } from '../../utils/websocket'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const isCollapse = ref(false)
const user = computed(() => userStore.userInfo || {})

let unsubscribeList = []

onMounted(() => {
  wsClient.connect()

  unsubscribeList = [
    wsClient.on(WS_MESSAGE_TYPES.MEMBER_STATUS_CHANGE, (data) => {
      ElNotification({ title: '会员状态变更', message: `会员 ${data.memberName} 状态变更`, type: 'info' })
    }),
    wsClient.on(WS_MESSAGE_TYPES.COURSE_HOUR_CHANGE, (data) => {
      ElNotification({ title: '课时变动', message: `会员 ${data.memberName} 课时变动 ${data.hours}`, type: 'success' })
    }),
    wsClient.on(WS_MESSAGE_TYPES.BOOKING_STATUS_CHANGE, (data) => {
      ElNotification({ title: '预约状态变更', message: `预约状态: ${data.status}`, type: 'info' })
    }),
    wsClient.on(WS_MESSAGE_TYPES.STOCK_CHANGE, (data) => {
      ElNotification({ title: '库存变动', message: `${data.materialName} 库存变动 ${data.quantity}`, type: 'warning' })
    }),
    wsClient.on(WS_MESSAGE_TYPES.REPAIR_STATUS_CHANGE, (data) => {
      ElNotification({ title: '维修状态变更', message: `维修状态: ${data.status}`, type: 'info' })
    })
  ]
})

onUnmounted(() => {
  unsubscribeList.forEach(unsubscribe => unsubscribe())
  wsClient.disconnect()
})

const activeMenu = computed(() => route.path)
const userRole = computed(() => userStore.role || '')

// 菜单权限配置
const menuConfig = [
  { path: '/dashboard', title: '首页', icon: 'HomeFilled', roles: ['ADMIN', 'STAFF', 'COACH'] },
  {
    path: '/member',
    title: '会员管理',
    icon: 'UserFilled',
    roles: ['ADMIN', 'STAFF', 'COACH'],
    children: [
      { path: '/member/list', title: '会员列表', roles: ['ADMIN', 'STAFF', 'COACH'] },
      { path: '/member/hours', title: '课时管理', roles: ['ADMIN', 'STAFF'] }
    ]
  },
  {
    path: '/course',
    title: '课程管理',
    icon: 'Calendar',
    roles: ['ADMIN', 'STAFF', 'COACH'],
    children: [
      { path: '/course/list', title: '课程列表', roles: ['ADMIN', 'STAFF', 'COACH'] },
      { path: '/course/schedule', title: '排课管理', roles: ['ADMIN', 'STAFF'] },
      { path: '/course/booking', title: '课程预约', roles: ['ADMIN', 'STAFF', 'COACH'] }
    ]
  },
  {
    path: '/material',
    title: '物资管理',
    icon: 'Box',
    roles: ['ADMIN', 'STAFF', 'COACH'],
    children: [
      { path: '/material/list', title: '物资列表', roles: ['ADMIN', 'STAFF', 'COACH'] },
      { path: '/material/stock', title: '库存管理', roles: ['ADMIN', 'STAFF'] },
      { path: '/material/repair', title: '维修管理', roles: ['ADMIN', 'STAFF'] }
    ]
  },
  { path: '/supplier', title: '供应商管理', icon: 'OfficeBuilding', roles: ['ADMIN', 'STAFF'] },
  { path: '/user', title: '账号管理', icon: 'Setting', roles: ['ADMIN'] }
]

// 检查权限
const hasPermission = (roles) => {
  const role = userRole.value
  if (!role) return false
  if (!roles || roles.length === 0) return true
  if (role === 'ADMIN') return true
  return roles.includes(role)
}

// 过滤后的菜单
const menuItems = computed(() => {
  const result = []
  for (const item of menuConfig) {
    if (!hasPermission(item.roles)) continue
    
    if (item.children) {
      const visibleChildren = item.children.filter(child => hasPermission(child.roles))
      if (visibleChildren.length === 0) continue
      result.push({ ...item, children: visibleChildren })
    } else {
      result.push({ ...item })
    }
  }
  return result
})

const handleCommand = (command) => {
  if (command === 'logout') {
    handleLogout()
  } else if (command === 'changePassword') {
    handleOpenChangePassword()
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确认退出登录？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
  })
}

// 修改密码
const changePasswordDialogVisible = ref(false)
const changePasswordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const handleOpenChangePassword = () => {
  changePasswordForm.oldPassword = ''
  changePasswordForm.newPassword = ''
  changePasswordForm.confirmPassword = ''
  changePasswordDialogVisible.value = true
}

const handleChangePassword = async () => {
  if (!changePasswordForm.oldPassword) {
    ElMessage.warning('请输入原密码')
    return
  }
  if (!changePasswordForm.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (changePasswordForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少6位')
    return
  }
  if (changePasswordForm.newPassword !== changePasswordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  
  await authApi.changePassword(user.value.id, changePasswordForm.oldPassword, changePasswordForm.newPassword)
  ElMessage.success('密码修改成功，请重新登录')
  changePasswordDialogVisible.value = false
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="aside">
      <div class="logo">
        <span v-if="!isCollapse">体适能管理</span>
        <el-icon v-else><Box /></el-icon>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <template v-for="item in menuItems" :key="item.path">
          <el-sub-menu v-if="item.children" :index="item.path">
            <template #title>
              <el-icon>
                <component :is="item.icon" />
              </el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <el-icon>
              <component :is="item.icon" />
            </el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>
        <div class="header-right">
          <span class="username">{{ user.realName || user.username }}</span>
          <el-dropdown @command="handleCommand">
            <el-icon class="user-icon"><User /></el-icon>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="changePassword">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <!-- 修改密码弹窗 -->
  <el-dialog v-model="changePasswordDialogVisible" title="修改密码" width="400px">
    <el-form label-width="100px">
      <el-form-item label="原密码" required>
        <el-input v-model="changePasswordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
      </el-form-item>
      <el-form-item label="新密码" required>
        <el-input v-model="changePasswordForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
      </el-form-item>
      <el-form-item label="确认新密码" required>
        <el-input v-model="changePasswordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="changePasswordDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleChangePassword">确认</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100vw;
  max-width: 100%;
}

.aside {
  background-color: #304156;
  transition: width 0.3s;
  flex-shrink: 0;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #1f2d3d;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  height: 60px;
  flex-shrink: 0;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.username {
  color: #606266;
  font-size: 14px;
}

.user-icon {
  font-size: 20px;
  color: #606266;
  cursor: pointer;
}

.main {
  background-color: #f0f2f5;
  padding: 15px;
  overflow-y: auto;
  width: 100%;
  box-sizing: border-box;
}

:deep(.el-main) {
  --el-main-padding: 0;
}

:deep(.el-container) {
  width: 100%;
}

/* 平板4:3适配 */
@media screen and (max-aspect-ratio: 4/3) {
  .aside {
    width: 180px !important;
  }
  
  .aside.is-collapse {
    width: 64px !important;
  }
  
  .main {
    padding: 10px;
  }
}

/* 小屏幕适配 */
@media screen and (max-width: 1024px) {
  .aside {
    width: 160px !important;
  }
  
  .logo {
    font-size: 14px;
  }
  
  .main {
    padding: 10px;
  }
}
</style>
