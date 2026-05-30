import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUser, setUser, getToken, setToken, clearAuth } from '../utils/auth'
import { authApi, userApi } from '../api'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref(getToken())
  const userInfo = ref(getUser())

  // Getters
  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value?.username || '')
  const realName = computed(() => userInfo.value?.realName || '')
  const role = computed(() => userInfo.value?.role || '')
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isStaff = computed(() => role.value === 'STAFF')
  const isCoach = computed(() => role.value === 'COACH')
  
  // 权限检查方法
  const hasRole = (roles) => {
    if (!Array.isArray(roles)) roles = [roles]
    return roles.includes(role.value)
  }
  
  // 检查是否有权限（ADMIN拥有所有权限）
  const hasPermission = (allowedRoles) => {
    if (!allowedRoles || allowedRoles.length === 0) return true
    if (role.value === 'ADMIN') return true
    return allowedRoles.includes(role.value)
  }

  // Actions
  const setUserInfo = (data) => {
    userInfo.value = data
    setUser(data)
  }

  const setTokenValue = (value) => {
    token.value = value
    setToken(value)
  }

  const login = async (loginForm) => {
    const res = await authApi.login(loginForm)
    setTokenValue(res.token)
    // 构建userInfo对象
    const userData = {
      id: res.userId,
      username: res.username,
      realName: res.realName,
      role: res.role
    }
    setUserInfo(userData)
    return res
  }

  const logout = () => {
    token.value = null
    userInfo.value = null
    clearAuth()
  }

  const fetchCurrentUser = async () => {
    const res = await userApi.getCurrent()
    setUserInfo(res)
    return res
  }

  // 初始化时从 localStorage 恢复
  const initFromStorage = () => {
    const storedToken = getToken()
    const storedUser = getUser()
    if (storedToken) {
      token.value = storedToken
    }
    if (storedUser) {
      userInfo.value = storedUser
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    username,
    realName,
    role,
    isAdmin,
    isStaff,
    isCoach,
    hasRole,
    hasPermission,
    setUserInfo,
    setTokenValue,
    login,
    logout,
    fetchCurrentUser,
    initFromStorage
  }
})
