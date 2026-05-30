import request from '../utils/request'

export const memberApi = {
  // 分页查询
  page: (params) => request.get('/api/member/page', { params }),
  
  // 查询所有（使用分页接口获取全部）
  list: () => request.get('/api/member/page', { params: { current: 1, size: 1000 } }).then(res => res.records || []),
  
  // 获取详情
  getById: (id) => request.get(`/api/member/${id}`),
  
  // 新增
  create: (data) => request.post('/api/member', data),
  
  // 更新
  update: (id, data) => request.put(`/api/member/${id}`, data),
  
  // 删除
  delete: (id) => request.delete(`/api/member/${id}`),
  
  // 变更状态
  changeStatus: (id, status, reason) => 
    request.put(`/api/member/${id}/status`, null, { params: { status, reason } }),
  
  // 课时不足预警
  getLowHoursMembers: (threshold = 5) => 
    request.get('/api/member/low-hours', { params: { threshold } }),
  
  // 批量导入
  batchImport: (data) => request.post('/api/member/batch-import', data),

  // 获取状态变更记录（静默处理404，后端可能还未完全部署）
  getStatusLogs: (id) => request.get(`/api/member/${id}/status-logs`, { silentError: true })
}

export const parentApi = {
  // 获取会员家长列表
  getByMemberId: (memberId) => request.get(`/api/parent/member/${memberId}`),
  
  // 新增家长
  create: (data) => request.post('/api/parent', data),
  
  // 更新家长
  update: (id, data) => request.put(`/api/parent/${id}`, data),
  
  // 删除家长
  delete: (id) => request.delete(`/api/parent/${id}`)
}

export const courseHourApi = {
  // 查询会员课时记录
  getByMemberId: (memberId) => request.get(`/api/course-hour/member/${memberId}`),
  
  // 获取剩余课时
  getRemaining: (memberId) => request.get(`/api/course-hour/remaining/${memberId}`),
  
  // 获取课时明细（带余额）
  getDetail: (memberId) => request.get(`/api/course-hour/detail/${memberId}`),
  
  // 购买课时
  purchase: (data) => request.post('/api/course-hour/purchase', data)
}
