import api from './api'

export const roundService = {
  list: (applicationId) => api.get(`/applications/${applicationId}/rounds`),
  update: (roundId, round) => api.put(`/rounds/${roundId}`, round),
}
