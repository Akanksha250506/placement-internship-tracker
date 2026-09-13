import { useEffect, useState } from 'react'
import { studentPortalService } from '../services/studentPortalService'
import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip, Legend } from 'recharts'

const errorMessage = (error) => error?.response?.data?.message || 'Something went wrong. Please try again.'

function PageHeader({ title, description }) {
  return (
    <div className="page-header">
      <div>
        <h1>{title}</h1>
        {description && <p>{description}</p>}
      </div>
    </div>
  )
}

function StateMessage({ loading, error, isEmpty, emptyText, children }) {
  if (loading) return <div className="state-message"><span className="loader" /> Loading...</div>
  if (error) return <div className="state-message error-state"><strong>Could not load this view</strong><span>{error}</span></div>
  if (isEmpty) return <div className="empty-state"><strong>Nothing here yet</strong><span>{emptyText}</span></div>
  return children
}

export function StudentProfile() {
  const [form, setForm] = useState({ cgpa: '', branch: '', passingYear: '', skills: '', phone: '' })
  const [resumeUrl, setResumeUrl] = useState(null)
  const [file, setFile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const [message, setMessage] = useState('')

  useEffect(() => {
    studentPortalService.getProfile()
      .then(({ data }) => {
        setForm({
          cgpa: data.cgpa ?? '',
          branch: data.branch ?? '',
          passingYear: data.passingYear ?? '',
          skills: data.skills ?? '',
          phone: data.phone ?? '',
        })
        setResumeUrl(data.resumeUrl || null)
      })
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false))
  }, [])

  const submit = async (e) => {
    e.preventDefault()
    setSaving(true)
    setError('')
    setMessage('')
    try {
      await studentPortalService.updateProfile({
        ...form,
        cgpa: Number(form.cgpa),
        passingYear: Number(form.passingYear),
      })
      setMessage('Profile saved.')
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  const uploadResume = async () => {
    if (!file) return
    setError('')
    try {
      const { data } = await studentPortalService.uploadResume(file)
      setResumeUrl(data.resumeUrl || data.url || 'uploaded')
      setMessage('Resume uploaded.')
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <>
      <PageHeader title="My profile" description="Keep your placement details current." />
      <StateMessage loading={loading} error={error}>
        <form onSubmit={submit} className="form-grid">
          <label className="field">
            <span>CGPA</span>
            <input type="number" step="0.01" min="0" max="10" value={form.cgpa}
              onChange={(e) => setForm({ ...form, cgpa: e.target.value })} />
          </label>
          <label className="field">
            <span>Branch</span>
            <input value={form.branch} onChange={(e) => setForm({ ...form, branch: e.target.value })} />
          </label>
          <label className="field">
            <span>Passing year</span>
            <input type="number" value={form.passingYear}
              onChange={(e) => setForm({ ...form, passingYear: e.target.value })} />
          </label>
          <label className="field">
            <span>Phone</span>
            <input value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          </label>
          <label className="field wide">
            <span>Skills</span>
            <textarea rows="3" value={form.skills} onChange={(e) => setForm({ ...form, skills: e.target.value })} />
          </label>
          <button type="submit" className="button primary" disabled={saving}>
            {saving ? 'Saving...' : 'Save profile'}
          </button>
        </form>
        {message && <p className="inline-success">{message}</p>}

        <h2>Resume</h2>
        <p>{resumeUrl ? `Uploaded: ${resumeUrl}` : 'No resume uploaded.'}</p>
        <input type="file" accept="application/pdf" onChange={(e) => setFile(e.target.files[0])} />
        <button className="button secondary" onClick={uploadResume} disabled={!file}>Upload resume</button>
      </StateMessage>
    </>
  )
}

export function BrowseDrives() {
  const [drives, setDrives] = useState([])
  const [applied, setApplied] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    studentPortalService.getEligibleDrives()
      .then(({ data }) => setDrives(Array.isArray(data) ? data : []))
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false))
  }, [])

  const apply = async (driveId) => {
    try {
      await studentPortalService.applyToDrive(driveId)
      setApplied((current) => ({ ...current, [driveId]: true }))
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <>
      <PageHeader title="Eligible drives" description="Opportunities that match your profile." />
      {error && <div className="inline-error">{error}</div>}
      <StateMessage loading={loading} error="" isEmpty={!loading && drives.length === 0}
        emptyText="No eligible drives right now. Check back later or update your profile.">
        <div className="table-scroll">
          <table>
            <thead>
              <tr><th>Role</th><th>Company</th><th>Package</th><th>Deadline</th><th></th></tr>
            </thead>
            <tbody>
              {drives.map((drive) => (
                <tr key={drive.id}>
                  <td>{drive.role}</td>
                  <td>{drive.companyName}</td>
                  <td>{drive.packageAmount}</td>
                  <td>{drive.deadline}</td>
                  <td>
                    {applied[drive.id] || drive.alreadyApplied
                      ? <span className="soft-tag">Applied</span>
                      : <button className="button primary" onClick={() => apply(drive.id)}>Apply</button>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </StateMessage>
    </>
  )
}

export function MyApplications() {
  const [applications, setApplications] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [historyFor, setHistoryFor] = useState(null)
  const [history, setHistory] = useState([])
  const [historyLoading, setHistoryLoading] = useState(false)
  const [downloadingId, setDownloadingId] = useState(null)

  useEffect(() => {
    studentPortalService.getMyApplications()
      .then(({ data }) => setApplications(Array.isArray(data) ? data : []))
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false))
  }, [])

  const openHistory = async (app) => {
    setHistoryFor(app)
    setHistoryLoading(true)
    setHistory([])
    try {
      const { data } = await studentPortalService.getApplicationHistory(app.id)
      setHistory(Array.isArray(data) ? data : [])
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setHistoryLoading(false)
    }
  }

  const downloadOfferLetter = async (app) => {
    setDownloadingId(app.id)
    setError('')
    try {
      const response = await studentPortalService.getOfferLetter(app.id)
      const objectUrl = URL.createObjectURL(response.data)
      const link = document.createElement('a')
      link.href = objectUrl
      link.download = `offer_letter_${app.id}.pdf`
      document.body.appendChild(link)
      link.click()
      link.remove()
      URL.revokeObjectURL(objectUrl)
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setDownloadingId(null)
    }
  }

  return (
    <>
      <PageHeader title="My applications" description="Track the status of every drive you've applied to." />
      {error && <div className="inline-error">{error}</div>}
      <StateMessage loading={loading} error="" isEmpty={!loading && applications.length === 0}
        emptyText="You haven't applied to any drives yet.">
        <div className="table-scroll">
          <table>
            <thead>
              <tr><th>Role</th><th>Company</th><th>Status</th><th>Applied</th><th></th></tr>
            </thead>
            <tbody>
              {applications.map((app) => (
                <tr key={app.id}>
                  <td>{app.driveRole || app.role}</td>
                  <td>{app.companyName}</td>
                  <td><span className="soft-tag">{app.status}</span></td>
                  <td>{app.appliedDate ? new Date(app.appliedDate).toLocaleDateString() : '—'}</td>
                  <td>
                    <button className="text-button" onClick={() => openHistory(app)}>View Timeline</button>
                    {app.status === 'SELECTED' && (
                      <button className="text-button" disabled={downloadingId === app.id}
                        onClick={() => downloadOfferLetter(app)}>
                        {downloadingId === app.id ? 'Downloading...' : 'Download Offer Letter'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </StateMessage>

      {historyFor && (
        <div className="modal-backdrop" onMouseDown={(e) => e.target === e.currentTarget && setHistoryFor(null)}>
          <div className="modal">
            <div className="modal-header">
              <h2>Timeline — {historyFor.driveRole || historyFor.role}</h2>
              <button className="close-button" onClick={() => setHistoryFor(null)} aria-label="Close">×</button>
            </div>
            {historyLoading ? (
              <div className="state-message"><span className="loader" /> Loading timeline...</div>
            ) : history.length === 0 ? (
              <div className="empty-state"><strong>No history yet</strong></div>
            ) : (
              <ul className="timeline-list">
                {history.map((entry, index) => (
                  <li key={entry.id || index}>
                    <strong>{entry.status}</strong>
                    <span>{entry.changedAt ? new Date(entry.changedAt).toLocaleString() : ''}</span>
                    {entry.remarks && <p>{entry.remarks}</p>}
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
      )}
    </>
  )
}

export function StudentNotifications() {
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = () => {
    setLoading(true)
    studentPortalService.getNotifications()
      .then(({ data }) => setNotifications(Array.isArray(data) ? data : []))
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false))
  }
  useEffect(load, [])

  const markRead = async (id) => {
    try {
      await studentPortalService.markNotificationRead(id)
      setNotifications((current) => current.map((n) => n.id === id ? { ...n, read: true } : n))
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <>
      <PageHeader title="Notifications" description="Updates about your applications." />
      <StateMessage loading={loading} error={error} isEmpty={!loading && !error && notifications.length === 0}
        emptyText="No notifications yet.">
        <ul className="notification-list">
          {notifications.map((n) => (
            <li key={n.id} className={n.read ? 'read' : 'unread'} onClick={() => !n.read && markRead(n.id)}>
              <span>{n.message}</span>
              <small>{n.createdAt ? new Date(n.createdAt).toLocaleString() : ''}</small>
            </li>
          ))}
        </ul>
      </StateMessage>
    </>
  )
}

export function StudentDashboard() {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    studentPortalService.getDashboardStats()
      .then(({ data }) => setStats(data))
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false))
  }, [])

  const colors = ['#e2614d', '#e6a84f', '#397d72', '#6b7fd7', '#c67d9d']
  const chartData = stats
    ? Object.entries(stats.statusSummary || {}).map(([name, value]) => ({ name, value }))
    : []

  return (
    <>
      <PageHeader title="Dashboard" description="A quick look at your placement activity." />
      <StateMessage loading={loading} error={error}>
        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-label">Applications submitted</div>
            <div className="stat-value">{stats?.totalApplications ?? 0}</div>
          </div>
          <div className="stat-card">
            <div className="stat-label">Upcoming deadlines</div>
            <div className="stat-value">{stats?.upcomingDeadlines ?? 0}</div>
            <div className="stat-note">within the next 14 days</div>
          </div>
        </div>
        <div className="panel chart-panel" style={{ marginTop: '1.5rem' }}>
          <h2>Status breakdown</h2>
          {chartData.length ? (
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie data={chartData} dataKey="value" nameKey="name" innerRadius={55} outerRadius={88} paddingAngle={3}>
                  {chartData.map((entry, index) => <Cell key={entry.name} fill={colors[index % colors.length]} />)}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          ) : (
            <p>No applications yet.</p>
          )}
        </div>
      </StateMessage>
    </>
  )
}