import request from '../utils/request'

// 字典缓存
const dictCache = {}

export const dictApi = {
  // 获取所有字典
  getAll: () => request.get('/api/dict/all'),
  
  // 通用状态字典
  getCommonStatus: () => request.get('/api/dict/common-status'),
  
  // 用户角色字典
  getUserRole: () => request.get('/api/dict/user-role'),
  
  // 会员状态字典
  getMemberStatus: () => request.get('/api/dict/member-status'),
  
  // 家长关系字典
  getParentRelation: () => request.get('/api/dict/parent-relation'),
  
  // 性别字典
  getGender: () => request.get('/api/dict/gender'),
  
  // 支付方式字典
  getPaymentMethod: () => request.get('/api/dict/payment-method'),
  
  // 课时记录类型字典
  getCourseHourType: () => request.get('/api/dict/course-hour-type'),
  
  // 预约状态字典
  getBookingStatus: () => request.get('/api/dict/booking-status'),
  
  // 维修类型字典
  getRepairType: () => request.get('/api/dict/repair-type'),
  
  // 审批状态字典
  getApproveStatus: () => request.get('/api/dict/approve-status'),
  
  // 归还状态字典
  getReturnStatus: () => request.get('/api/dict/return-status'),
  
  // 物资业务类型字典
  getMaterialBusinessType: () => request.get('/api/dict/material-business-type'),
  
  // 是否字典
  getYesNo: () => request.get('/api/dict/yes-no')
}

// 字典工具函数
export const dictUtils = {
  // 加载并缓存所有字典
  async loadAllDicts() {
    const res = await dictApi.getAll()
    Object.assign(dictCache, res)
    return dictCache
  },
  
  // 获取字典项标签
  getLabel(dictName, value) {
    const dict = dictCache[dictName]
    if (!dict) return value
    const item = dict.find(d => d.value === value || d.code === value)
    return item ? item.label : value
  },
  
  // 获取字典列表
  getDict(dictName) {
    return dictCache[dictName] || []
  },
  
  // 格式化会员状态
  formatMemberStatus(status) {
    const map = { 0: '意向客户', 1: '体验会员', 2: '正式会员', 3: '暂停会员', 4: '已退会' }
    return map[status] || status
  },
  
  // 格式化通用状态
  formatCommonStatus(status) {
    return status === 1 ? '启用' : '停用'
  },
  
  // 格式化预约状态
  formatBookingStatus(status) {
    const map = { 0: '已取消', 1: '已预约', 2: '已签到', 3: '缺席', 4: '请假' }
    return map[status] || status
  },
  
  // 格式化家长关系
  formatParentRelation(relation) {
    const map = { 
      FATHER: '父亲', 
      MOTHER: '母亲', 
      GRANDPA: '爷爷', 
      GRANDMA: '奶奶',
      M_GRANDPA: '外公',
      M_GRANDMA: '外婆',
      OTHER: '其他'
    }
    return map[relation] || relation
  },
  
  // 格式化性别
  formatGender(gender) {
    return gender === 1 ? '男' : '女'
  },
  
  // 格式化支付方式
  formatPaymentMethod(method) {
    const map = { 
      CASH: '现金', 
      WECHAT: '微信', 
      ALIPAY: '支付宝', 
      BANK_CARD: '银行卡',
      OTHER: '其他'
    }
    return map[method] || method
  },
  
  // 格式化课时类型
  formatCourseHourType(type) {
    const map = { 1: '购买', 2: '消耗', 3: '返还' }
    return map[type] || type
  },
  
  // 格式化审批状态
  formatApproveStatus(status) {
    const map = { 0: '待审批', 1: '已通过', 2: '已拒绝', 3: '已完成' }
    return map[status] || status
  },
  
  // 格式化维修类型
  formatRepairType(type) {
    const map = { 1: '维修', 2: '报废' }
    return map[type] || type
  },
  
  // 格式化归还状态
  formatReturnStatus(status) {
    const map = { 0: '未归还', 1: '已归还', 2: '已损坏' }
    return map[status] || status
  },
  
  // 格式化用户角色
  formatUserRole(role) {
    const map = { ADMIN: '管理员', COACH: '教练', STAFF: '工作人员' }
    return map[role] || role
  }
}

export default dictUtils
