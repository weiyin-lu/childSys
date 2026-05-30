import request from '../utils/request'

export const fileApi = {
  // 上传头像
  uploadAvatar: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/api/file/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  
  // 上传课程封面
  uploadCourseCover: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/api/file/course-cover', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
