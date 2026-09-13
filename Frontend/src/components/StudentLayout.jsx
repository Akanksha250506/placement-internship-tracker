import { NavLink, Outlet, Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
const links = [['/student/profile', 'Profile'], ['/student/drives', 'Browse Drives'], ['/student/applications', 'My Applications'], ['/student/notifications', 'Notifications']]
export default function StudentLayout() {
  const { user, logout } = useAuth()
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand"><div className="brand-mark">P</div><div><strong>Pathway</strong><span>Student portal</span></div></div>
        <div className="sidebar-label">Workspace</div>
        <nav className="main-nav">
          {links.map(([to, label]) => <NavLink key={to} to={to} className={({ isActive }) => isActive ? 'nav-item active' : 'nav-item'}>{label}</NavLink>)}
        </nav>
        <div className="sidebar-footer">
          <div className="profile-mark">{user?.name?.slice(0, 1) || 'S'}</div>
          <div><strong>{user?.name || 'Student'}</strong><span>Student</span></div>
          <NavLink to="/account" className={({ isActive }) => isActive ? 'nav-item active account-link' : 'nav-item account-link'}>⚙</NavLink>
        </div>
      </aside>
      <main className="main-content">
        <header className="topbar">
          <div className="breadcrumb">STUDENT <span>/</span> <strong>PLACEMENT PORTAL</strong></div>
          <div className="topbar-actions">{user?.name}<Link className="text-button" to="/account">Account</Link><button className="text-button" onClick={logout}>Sign out</button></div>
        </header>
        <div className="page-content"><Outlet /></div>
      </main>
    </div>
  )
}
