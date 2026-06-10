import request from '../utils/request'

export const materialApi = {
  // 查询所有物资
  list: () => request.get('/api/material/list'),

  // 分页查询
  page: (params) => request.get('/api/material/page', { params }),
  
  // 获取详情
  getById: (id) => request.get(`/api/material/${id}`),
  
  // 新增
  create: (data) => request.post('/api/material', data),
  
  // 更新
  update: (id, data) => request.put(`/api/material/${id}`, data),
  
  // 删除
  delete: (id) => request.delete(`/api/material/${id}`),
  
  // 变更状态
  changeStatus: (id, status) => 
    request.put(`/api/material/${id}/status`, null, { params: { status } }),
  
  // 库存预警
  getWarningStock: () => request.get('/api/material/warning-stock')
}

export const materialCategoryApi = {
  // 查询所有
  list: () => request.get('/api/material-category/list'),
  
  // 查询启用分类
  listEnabled: () => request.get('/api/material-category/enabled'),
  
  // 新增
  create: (data) => request.post('/api/material-category', data),
  
  // 更新
  update: (id, data) => request.put(`/api/material-category/${id}`, data),
  
  // 删除
  delete: (id) => request.delete(`/api/material-category/${id}`)
}

export const materialRecordApi = {
  // 查询物资记录
  getByMaterialId: (materialId) => request.get(`/api/material-record/material/${materialId}`),
  
  // 入库
  stockIn: (data) => request.post('/api/material-record/in', data),
  
  // 出库
  stockOut: (data) => request.post('/api/material-record/out', data),
  
  // 器材归还
  returnMaterial: (recordId, returnStatus, returnRemark) => 
    request.put(`/api/material-record/return/${recordId}`, null, { params: { returnStatus, returnRemark } }),
  
  // 查询待归还记录
  getPendingReturn: () => request.get('/api/material-record/pending-return')
}

export const materialRepairApi = {
  // 查询物资记录
  getByMaterialId: (materialId) => request.get(`/api/material-repair/material/${materialId}`),
  
  // 获取详情
  getById: (id) => request.get(`/api/material-repair/${id}`),
  
  // 申请维修/报废
  apply: (data) => request.post('/api/material-repair/apply', data),
  
  // 完成维修
  complete: (id, cost, repairDate) => 
    request.put(`/api/material-repair/${id}/complete`, null, { params: { cost, repairDate } }),
  
  // 审批
  approve: (id, status, approver, remark) => 
    request.put(`/api/material-repair/${id}/approve`, null, { params: { status, approver, remark } }),
  
  // 待审批列表
  getPending: () => request.get('/api/material-repair/pending')
}
