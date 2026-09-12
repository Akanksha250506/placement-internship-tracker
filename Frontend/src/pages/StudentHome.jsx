import { useAuth } from '../context/AuthContext'

export default function StudentHome() {
  const { user, logout } = useAuth()
  return <main className="auth-page"><div className="auth-card"><div className="brand auth-brand"><div className="brand-mark">P</div><div><strong>Pathway</strong><span>Placement office</span></div></div><div className="eyebrow">Student workspace</div><h1>Welcome, {user?.name}</h1><p>Your student account is active. Your placement profile and opportunities will appear here.</p><button className="button primary auth-submit" onClick={logout}>Sign out</button></div></main>
}
