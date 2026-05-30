import request from '../utils/request'

export const signInSheetApi = {
  // 获取签到表数据
  getData: (scheduleId) => request.get(`/api/sign-in-sheet/data/${scheduleId}`),
  
  // 下载签到表PDF
  downloadPdf: (scheduleId) => 
    request.get(`/api/sign-in-sheet/pdf/${scheduleId}`, { responseType: 'blob' })
}
