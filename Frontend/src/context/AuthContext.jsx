import { createContext, useContext, useState } from 'react'
import api from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const login = (auth) => { api.setAuthToken(auth.token); setUser(auth) }
  const logout = () => { api.setAuthToken(null); setUser(null) }
  const updateUser = (updates) => {
    setUser((current) => {
      if (!current) return current
      if (updates.token) api.setAuthToken(updates.token)
      return { ...current, ...updates }
    })
  }
  return <AuthContext.Provider value={{ user, login, logout, updateUser }}>{children}</AuthContext.Provider>
}

export function useAuth() { return useContext(AuthContext) }