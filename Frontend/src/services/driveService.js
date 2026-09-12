import api from './api'

export const driveService = {
  list: () => api.get('/drives'),
  create: (drive) => api.post('/drives', drive),
  update: (id, drive) => api.put(`/drives/${id}`, drive),
  applicants: (id, params) => api.get(`/drives/${id}/applicants`, { params }),
}
