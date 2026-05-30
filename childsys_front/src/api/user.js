import request from '../utils/request'

export const userApi = {
  // 分页查询
  page: (params) => request.get('/api/user/page', { params }),
  
  // 查询所有
  list: () => request.get('/api/user/list'),
  
  // 获取当前用户
  getCurrent: () => request.get('/api/user/current'),
  
  // 获取详情
  getById: (id) => request.get(`/api/user/${id}`),
  
  // 新增
  create: (data) => request.post('/api/user', data),
  
  // 更新
  update: (id, data) => request.put(`/api/user/${id}`, data),
  
  // 删除
  delete: (id) => request.delete(`/api/user/${id}`),
  
  // 重置密码
  resetPassword: (id, newPassword) => 
    request.put(`/api/user/${id}/reset-password`, null, { params: { newPassword } })
}

export const authApi = {
  // 登录
  login: (data) => request.post('/api/auth/login', data),
  
  // 修改密码
  changePassword: (userId, oldPassword, newPassword) => 
    request.put('/api/auth/change-password', null, { params: { userId, oldPassword, newPassword } })
}
