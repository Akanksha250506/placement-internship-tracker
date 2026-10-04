import axios from 'axios'

let authToken = null

const api = axios.create({
 baseURL: 'https://placement-internship-tracker-production-b408.up.railway.app/api',
  headers: { 'Content-Type': 'application/json' },
})

api.setAuthToken = (token) => { authToken = token }
api.interceptors.request.use((config) => {
  if (authToken) config.headers.Authorization = `Bearer ${authToken}`
  return config
})

export default api
