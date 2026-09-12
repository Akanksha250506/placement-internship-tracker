import api from './api'

export const studentService = {
  list: () => api.get('/students'),
  update: (id, student) => api.put(`/students/${id}`, student),
  setBlocked: (id, blocked) => api.put(`/students/${id}/block?blocked=${blocked}`),
}
