import { useEffect, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { accountService } from '../services/accountService'

const errorMessage = (error) => error?.response?.data?.message || 'Something went wrong. Please try again.'

export default function AccountSettings() {
  const { user, updateUser } = useAuth()
  const [profile, setProfile] = useState({ name: '', email: '', role: '' })
  const [passwords, setPasswords] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' })
  const [loading, setLoading] = useState(true)
  const [savingProfile, setSavingProfile] = useState(false)
  const [savingPassword, setSavingPassword] = useState(false)
  const [profileMessage, setProfileMessage] = useState('')
  const [profileError, setProfileError] = useState('')
  const [passwordMessage, setPasswordMessage] = useState('')
  const [passwordError, setPasswordError] = useState('')

  useEffect(() => {
    accountService.getProfile()
      .then(({ data }) => setProfile({ name: data.name || '', email: data.email || '', role: data.role || '' }))
      .catch((err) => setProfileError(errorMessage(err)))
      .finally(() => setLoading(false))
  }, [])

  const saveProfile = async (event) => {
    event.preventDefault()
    setSavingProfile(true)
    setProfileError('')
    setProfileMessage('')
    try {
      const { data } = await accountService.updateProfile({ name: profile.name, email: profile.email })
      setProfile({ name: data.name, email: data.email, role: data.role })
      updateUser({ name: data.name, email: data.email, ...(data.token ? { token: data.token } : {}) })
      setProfileMessage('Profile updated')
    } catch (err) {
      setProfileError(errorMessage(err))
    } finally {
      setSavingProfile(false)
    }
  }

  const savePassword = async (event) => {
    event.preventDefault()
    setPasswordError('')
    setPasswordMessage('')
    if (passwords.newPassword.length < 8) {
      setPasswordError('New password must be at least 8 characters')
      return
    }
    if (passwords.newPassword !== passwords.confirmPassword) {
      setPasswordError('New password and confirmation do not match')
      return
    }
    setSavingPassword(true)
    try {
      await accountService.changePassword({
        currentPassword: passwords.currentPassword,
        newPassword: passwords.newPassword,
      })
      setPasswords({ currentPassword: '', newPassword: '', confirmPassword: '' })
      setPasswordMessage('Password updated')
    } catch (err) {
      setPasswordError(errorMessage(err))
    } finally {
      setSavingPassword(false)
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <div className="eyebrow">Account</div>
          <h1>Account settings</h1>
          <p>Update your login details. This is separate from your student placement profile.</p>
        </div>
      </div>
      {loading ? (
        <div className="state-message"><span className="loader" /> Loading account...</div>
      ) : (
        <div className="account-grid">
          <section className="panel account-panel">
            <div className="panel-heading">
              <div>
                <div className="eyebrow">Identity</div>
                <h2>Profile</h2>
              </div>
              <span className="panel-badge">{profile.role || user?.role}</span>
            </div>
            <form onSubmit={saveProfile} className="form-grid">
              <label className="field">
                <span>Name</span>
                <input required value={profile.name} onChange={(e) => setProfile({ ...profile, name: e.target.value })} />
              </label>
              <label className="field">
                <span>Email</span>
                <input required type="email" value={profile.email} onChange={(e) => setProfile({ ...profile, email: e.target.value })} />
              </label>
              <div className="field wide">
                {profileError && <div className="inline-error">{profileError}</div>}
                {profileMessage && <p className="inline-success">{profileMessage}</p>}
                <button type="submit" className="button primary" disabled={savingProfile}>
                  {savingProfile ? 'Saving...' : 'Save'}
                </button>
              </div>
            </form>
          </section>
          <section className="panel account-panel">
            <div className="panel-heading">
              <div>
                <div className="eyebrow">Security</div>
                <h2>Change password</h2>
              </div>
            </div>
            <form onSubmit={savePassword} className="form-grid">
              <label className="field wide">
                <span>Current password</span>
                <input required type="password" value={passwords.currentPassword}
                  onChange={(e) => setPasswords({ ...passwords, currentPassword: e.target.value })} />
              </label>
              <label className="field">
                <span>New password</span>
                <input required type="password" minLength={8} value={passwords.newPassword}
                  onChange={(e) => setPasswords({ ...passwords, newPassword: e.target.value })} />
              </label>
              <label className="field">
                <span>Confirm new password</span>
                <input required type="password" minLength={8} value={passwords.confirmPassword}
                  onChange={(e) => setPasswords({ ...passwords, confirmPassword: e.target.value })} />
              </label>
              <div className="field wide">
                {passwordError && <div className="inline-error">{passwordError}</div>}
                {passwordMessage && <p className="inline-success">{passwordMessage}</p>}
                <button type="submit" className="button primary" disabled={savingPassword}>
                  {savingPassword ? 'Saving...' : 'Save'}
                </button>
              </div>
            </form>
          </section>
        </div>
      )}
    </>
  )
}
