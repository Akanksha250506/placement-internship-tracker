import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../services/api'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const { login } = useAuth(); const navigate = useNavigate(); const [form, setForm] = useState({ email: '', password: '' }); const [error, setError] = useState(''); const [loading, setLoading] = useState(false)
  const submit = async (event) => { event.preventDefault(); setLoading(true); setError(''); try { const { data } = await api.post('/auth/login', form); login(data); navigate(data.role === 'ADMIN' ? '/admin' : '/student', { replace: true }) } catch (err) { setError(err.response?.data?.message || 'Invalid email or password') } finally { setLoading(false) } }
  return <AuthForm title="Welcome back" subtitle="Sign in to your placement office." error={error} onSubmit={submit} loading={loading} form={form} setForm={setForm} submitLabel="Sign in"><p className="auth-footer">New here? <Link to="/register">Create a student account</Link></p></AuthForm>
}

function AuthForm({ title, subtitle, error, onSubmit, loading, form, setForm, submitLabel, children }) { return <main className="auth-page"><div className="auth-card"><div className="brand auth-brand"><div className="brand-mark">P</div><div><strong>Pathway</strong><span>Placement office</span></div></div><div className="eyebrow">Secure access</div><h1>{title}</h1><p>{subtitle}</p><form onSubmit={onSubmit}><label className="field"><span>Email</span><input type="email" required value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} /></label><label className="field"><span>Password</span><input type="password" required value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} /></label>{error && <div className="inline-error">{error}</div>}<button className="button primary auth-submit" disabled={loading}>{loading ? 'Signing in...' : submitLabel}</button></form>{children}</div></main> }