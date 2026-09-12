import api from './api'

export const applicationHistoryService = {
  list: (applicationId) => api.get(`/applications/${applicationId}/history`),
}
