import request from '../utils/request'

export const supplierApi = {
  // 分页查询
  page: (params) => request.get('/api/supplier/page', { params }),
  
  // 查询所有
  list: () => request.get('/api/supplier/list'),
  
  // 查询启用供应商
  listEnabled: () => request.get('/api/supplier/enabled'),
  
  // 获取详情
  getById: (id) => request.get(`/api/supplier/${id}`),
  
  // 新增
  create: (data) => request.post('/api/supplier', data),
  
  // 更新
  update: (id, data) => request.put(`/api/supplier/${id}`, data),
  
  // 删除
  delete: (id) => request.delete(`/api/supplier/${id}`),
  
  // 变更状态
  changeStatus: (id, status) => 
    request.put(`/api/supplier/${id}/status`, null, { params: { status } })
}
