import api from './api'

export const companyService = {
  list: () => api.get('/companies'),
  create: (company) => api.post('/companies', company),
  update: (id, company) => api.put(`/companies/${id}`, company),
  remove: (id) => api.delete(`/companies/${id}`),
}
