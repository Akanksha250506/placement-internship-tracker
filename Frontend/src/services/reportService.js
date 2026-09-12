import api from './api'

export const reportService = {
  export: (format) => api.get(`/reports/export/${format}`, { responseType: 'blob' }),
}
