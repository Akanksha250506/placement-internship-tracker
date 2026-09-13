import { NavLink, Outlet, Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const navItems = [
  { to: '/admin', label: 'Overview', icon: '⌂', end: true },
  { to: '/admin/companies', label: 'Companies', icon: '▣' },
  { to: '/admin/drives', label: 'Drives', icon: '↗' },
  { to: '/admin/applications', label: 'Applications', icon: '≡' },
  { to: '/admin/students', label: 'Students', icon: '♙' },
]

export default function AdminLayout() {
  const { user, logout } = useAuth()
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">P</div>
          <div>
            <strong>Pathway</strong>
            <span>Placement office</span>
          </div>
        </div>
        <div className="sidebar-label">Workspace</div>
        <nav className="main-nav">
          {navItems.map((item) => (
            <NavLink key={item.to} to={item.to} end={item.end} className={({ isActive }) => isActive ? 'nav-item active' : 'nav-item'}>
              <span className="nav-icon">{item.icon}</span>
              {item.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div className="profile-mark">TP</div>
          <div><strong>Placement team</strong><span>Administrator</span></div>
          <NavLink to="/account" className={({ isActive }) => isActive ? 'nav-item active account-link' : 'nav-item account-link'}>⚙</NavLink>
        </div>
      </aside>
      <main className="main-content">
        <header className="topbar">
          <div className="breadcrumb">ADMINISTRATION <span>/</span> <strong>PLACEMENT OFFICE</strong></div>
          <div className="topbar-actions"><span className="connection-dot" /> {user?.name || 'Admin'} <Link className="text-button" to="/account">Account</Link><button className="text-button" onClick={logout}>Sign out</button><span className="avatar">{user?.name?.slice(0, 1) || 'T'}</span></div>
        </header>
        <div className="page-content"><Outlet /></div>
      </main>
    </div>
  )
}
