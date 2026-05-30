// 系统字典数据 - 与后端保持一致

export const memberStatus = {
  0: '意向客户',
  1: '体验会员',
  2: '正式会员',
  3: '暂停会员',
  4: '已退会'
}

export const userRole = {
  ADMIN: '管理员',
  COACH: '教练',
  STAFF: '工作人员'
}

export const commonStatus = {
  0: '停用',
  1: '启用'
}

export const bookingStatus = {
  0: '已预约',
  1: '已签到',
  2: '已请假',
  3: '缺席'
}

export const paymentMethod = {
  CASH: '现金',
  WECHAT: '微信',
  ALIPAY: '支付宝',
  CARD: '银行卡'
}

export const gender = {
  0: '女',
  1: '男'
}

export const repairType = {
  REPAIR: '维修',
  SCRAP: '报废'
}

export const repairStatus = {
  0: '待审批',
  1: '已批准',
  2: '已完成'
}

export const courseHourType = {
  PURCHASE: '购买',
  CONSUME: '消耗',
  REFUND: '退款',
  ADJUST: '调整'
}

export const materialBusinessType = {
  PURCHASE: '采购入库',
  DONATION: '捐赠入库',
  USE: '领用出库',
  LOSS: '损耗出库'
}

// 通用获取标签方法
export const getLabel = (dict, value) => {
  return dict[value] || value
}
