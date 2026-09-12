import api from './api'

export const applicationService = {
  updateStatus: (id, status) => api.put(`/applications/${id}/status`, { status }),
}
