import request from '../utils/request'

export const statisticsApi = {
  // 会员状态分布
  getMemberStatus: () => request.get('/api/statistics/member-status'),
  
  // 会员增长趋势
  getMemberGrowth: (startDate, endDate) => 
    request.get('/api/statistics/member-growth', { params: { startDate, endDate } }),
  
  // 会员年龄分布
  getMemberAge: () => request.get('/api/statistics/member-age'),
  
  // 物资库存统计
  getMaterialStock: () => request.get('/api/statistics/material-stock'),
  
  // 收入趋势
  getIncomeTrend: (startDate, endDate) => 
    request.get('/api/statistics/income-trend', { params: { startDate, endDate } }),
  
  // 课时消耗统计
  getHourConsumption: (startDate, endDate) => 
    request.get('/api/statistics/hour-consumption', { params: { startDate, endDate } }),
  
  // 课程预约统计
  getCourseBooking: (startDate, endDate) => 
    request.get('/api/statistics/course-booking', { params: { startDate, endDate } }),
  
  // 预约时段分布
  getBookingTime: (startDate, endDate) => 
    request.get('/api/statistics/booking-time', { params: { startDate, endDate } })
}

export const dashboardApi = {
  // 首页统计数据
  getDashboard: () => request.get('/api/user/dashboard')
}
