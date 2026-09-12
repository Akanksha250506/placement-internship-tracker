import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { applicationService } from '../services/applicationService'
import { driveService } from '../services/driveService'
import { roundService } from '../services/roundService'

const statuses = ['APPLIED', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED']
const roundStatuses = ['PENDING', 'SCHEDULED', 'PASSED', 'FAILED']
const errorMessage = (error) => error?.response?.data?.message || 'Something went wrong. Please try again.'

function ApplicantRounds({ applicant, onStatusChange, updating }) {
  const [expanded, setExpanded] = useState(false)
  const [rounds, setRounds] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(null)

  const toggle = () => {
    setExpanded((current) => !current)
    if (!expanded && !rounds.length) {
      setLoading(true)
      roundService.list(applicant.applicationId).then(({ data }) => setRounds(data)).catch((err) => setError(errorMessage(err))).finally(() => setLoading(false))
    }
  }
  const updateRound = async (round, changes) => {
    setSaving(round.id)
    setError('')
    try {
      const { data } = await roundService.update(round.id, { status: changes.status ?? round.status, scheduledDate: changes.scheduledDate ?? round.scheduledDate, remarks: changes.remarks ?? round.remarks })
      setRounds((current) => current.map((item) => item.id === round.id ? data : item))
    } catch (err) { setError(errorMessage(err)) } finally { setSaving(null) }
  }

  return <>
    <tr>
      <td><button className="expand-button" onClick={toggle} aria-label={`${expanded ? 'Collapse' : 'Expand'} interview rounds`}>{expanded ? '−' : '+'}</button><div className="entity-cell applicant-entity"><div className="person-logo">{applicant.studentName?.slice(0, 1)}</div><div><strong>{applicant.studentName}</strong><small>{applicant.email}</small></div></div></td>
      <td>{applicant.cgpa}</td><td><span className="soft-tag">{applicant.branch}</span></td>
      <td><div className="score"><strong>{applicant.atsScore ?? '—'}</strong><div><i style={{ width: `${Math.min(applicant.atsScore || 0, 100)}%` }} /></div></div></td>
      <td>{applicant.appliedDate ? new Date(applicant.appliedDate).toLocaleDateString() : '—'}</td>
      <td><select className={`status-select ${applicant.status?.toLowerCase()}`} disabled={updating === applicant.applicationId} value={applicant.status} onChange={(event) => onStatusChange(applicant.applicationId, event.target.value)}>{statuses.map((status) => <option key={status} value={status}>{status.replaceAll('_', ' ')}</option>)}</select></td>
    </tr>
    {expanded && <tr className="rounds-row"><td colSpan="6"><div className="rounds-panel"><div className="rounds-heading"><strong>Interview rounds</strong><span>Progress is independent of the overall application status.</span></div>{loading && <div className="rounds-loading">Loading rounds...</div>}{error && <div className="rounds-error">{error}</div>}{!loading && !error && rounds.map((round) => <div className="round-row" key={round.id}><div className="round-name"><strong>{round.roundName}</strong><span>Round {round.roundOrder}</span></div><span className={`round-status ${round.status.toLowerCase()}`}>{round.status}</span><select value={round.status} disabled={saving === round.id} onChange={(event) => updateRound(round, { status: event.target.value })}>{roundStatuses.map((status) => <option key={status}>{status}</option>)}</select><input type="date" value={round.scheduledDate || ''} disabled={saving === round.id} onChange={(event) => updateRound(round, { scheduledDate: event.target.value || null })} /><input className="round-remarks" value={round.remarks || ''} disabled={saving === round.id} placeholder="Remarks" onChange={(event) => setRounds((current) => current.map((item) => item.id === round.id ? { ...item, remarks: event.target.value } : item))} onBlur={(event) => updateRound(round, { remarks: event.target.value })} /></div>)}</div></td></tr>}
  </>
}

export default function ApplicantsRoundsPage() {
  const { id } = useParams()
  const [applicants, setApplicants] = useState([]); const [minAtsScore, setMinAtsScore] = useState(''); const [sort, setSort] = useState('ats_desc'); const [loading, setLoading] = useState(true); const [error, setError] = useState(''); const [updating, setUpdating] = useState(null)
  const load = () => { setLoading(true); driveService.applicants(id, { ...(minAtsScore ? { minAtsScore } : {}), sort }).then(({ data }) => setApplicants(data)).catch((err) => setError(errorMessage(err))).finally(() => setLoading(false)) }
  useEffect(load, [id, minAtsScore, sort])
  const updateStatus = async (applicationId, status) => { setUpdating(applicationId); try { await applicationService.updateStatus(applicationId, status); setApplicants((current) => current.map((applicant) => applicant.applicationId === applicationId ? { ...applicant, status } : applicant)) } catch (err) { setError(errorMessage(err)) } finally { setUpdating(null) } }
  return <div className="applicants-view"><div className="page-header"><div><div className="eyebrow">Drives / Applicants</div><h1>Applicant review</h1><p>Rank candidates and track each interview round independently.</p></div><Link className="button secondary" to="/admin/drives">← Back to drives</Link></div><div className="filter-bar"><div className="filter-label">FILTER APPLICANTS</div><label>Minimum ATS <input type="number" min="0" max="100" value={minAtsScore} onChange={(event) => setMinAtsScore(event.target.value)} placeholder="Any" /></label><label>Sort <select value={sort} onChange={(event) => setSort(event.target.value)}><option value="ats_desc">ATS score: high to low</option><option value="">Application date</option></select></label><span className="result-count">{applicants.length} applicants</span></div>{error && <div className="inline-error">{error}</div>}<div className="panel table-panel">{loading ? <div className="state-message"><span className="loader" /> Loading data...</div> : applicants.length ? <div className="table-scroll"><table><thead><tr><th>Applicant</th><th>CGPA</th><th>Branch</th><th>ATS score</th><th>Applied</th><th>Status</th></tr></thead><tbody>{applicants.map((applicant) => <ApplicantRounds key={applicant.applicationId} applicant={applicant} onStatusChange={updateStatus} updating={updating} />)}</tbody></table></div> : <div className="empty-state"><div className="empty-symbol">○</div><strong>No applicants found</strong><span>Try changing the ATS filter or check back after applications arrive.</span></div>}</div></div>
}
