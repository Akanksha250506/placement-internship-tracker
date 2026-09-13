import api from './api'

export const accountService = {
  getProfile: () => api.get('/account/profile'),
  updateProfile: (data) => api.put('/account/profile', data),
  changePassword: (data) => api.put('/account/change-password', data),
}
