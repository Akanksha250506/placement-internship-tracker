import api from './api'

export const studentPortalService = {
  getProfile: () => api.get('/student/profile'),
  updateProfile: (data) => api.put('/student/profile', data),
  uploadResume: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/student/resume', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
  getEligibleDrives: () => api.get('/student/drives/eligible'),
  applyToDrive: (driveId) => api.post(`/student/apply/${driveId}`),
  getMyApplications: () => api.get('/student/applications'),
  getApplicationHistory: (id) => api.get(`/student/applications/${id}/history`),
  getOfferLetter: (id) => api.get(`/student/applications/${id}/offer-letter`, { responseType: 'blob' }),
  getNotifications: () => api.get('/student/notifications'),
  markNotificationRead: (id) => api.put(`/student/notifications/${id}/read`),
}