import request from '../utils/request'

export const courseApi = {
  // 分页查询
  page: (params) => request.get('/api/course/page', { params }),
  
  // 查询所有启用课程
  list: () => request.get('/api/course/list'),
  
  // 获取详情
  getById: (id) => request.get(`/api/course/${id}`),
  
  // 新增
  create: (data) => request.post('/api/course', data),
  
  // 更新
  update: (id, data) => request.put(`/api/course/${id}`, data),
  
  // 删除
  delete: (id) => request.delete(`/api/course/${id}`),
  
  // 变更状态
  changeStatus: (id, status) => 
    request.put(`/api/course/${id}/status`, null, { params: { status } })
}

export const courseCategoryApi = {
  // 查询所有
  list: () => request.get('/api/course-category/list'),
  
  // 新增
  create: (data) => request.post('/api/course-category', data),
  
  // 更新
  update: (id, data) => request.put(`/api/course-category/${id}`, data),
  
  // 删除
  delete: (id) => request.delete(`/api/course-category/${id}`)
}

export const courseScheduleApi = {
  // 查询日期范围排课
  getByDateRange: (startDate, endDate) => 
    request.get('/api/course-schedule/date-range', { params: { startDate, endDate } }),
  
  // 查询课程排课
  getByCourseId: (courseId) => request.get(`/api/course-schedule/course/${courseId}`),
  
  // 获取详情
  getById: (id) => request.get(`/api/course-schedule/${id}`),
  
  // 新增
  create: (data) => request.post('/api/course-schedule', data),
  
  // 更新
  update: (id, data) => request.put(`/api/course-schedule/${id}`, data),
  
  // 删除
  delete: (id) => request.delete(`/api/course-schedule/${id}`),
  
  // 取消排课
  cancel: (id) => request.put(`/api/course-schedule/${id}/cancel`),
  
  // 复制上周课表
  copyLastWeek: (targetWeekStart) => 
    request.post('/api/course-schedule/copy-last-week', null, { params: { targetWeekStart } })
}

export const courseBookingApi = {
  // 查询排课预约
  getByScheduleId: (scheduleId) => request.get(`/api/course-booking/schedule/${scheduleId}`),
  
  // 查询会员预约
  getByMemberId: (memberId) => request.get(`/api/course-booking/member/${memberId}`),
  
  // 获取详情
  getById: (id) => request.get(`/api/course-booking/${id}`),
  
  // 预约课程
  book: (data) => request.post('/api/course-booking', data),
  
  // 取消预约
  cancel: (id, reason) => request.put(`/api/course-booking/${id}/cancel`, null, { params: { reason } }),
  
  // 上课签到
  checkIn: (id) => request.put(`/api/course-booking/${id}/check-in`),
  
  // 请假
  leave: (id, reason) => request.put(`/api/course-booking/${id}/leave`, null, { params: { reason } }),
  
  // 标记缺席
  absent: (id) => request.put(`/api/course-booking/${id}/absent`)
}

export const courseMaterialApi = {
  // 查询课程物资清单
  getByCourseId: (courseId) => request.get(`/api/course-material/course/${courseId}`),
  
  // 查询物资使用课程
  getByMaterialId: (materialId) => request.get(`/api/course-material/material/${materialId}`),
  
  // 添加课程物资
  create: (data) => request.post('/api/course-material', data),
  
  // 删除
  delete: (id) => request.delete(`/api/course-material/${id}`)
}
