import React, { useEffect, useState } from 'react'
import * as api from './api'

export default function OnboardingReview({ onApproved }) {
  const [applications, setApplications] = useState([])
  const [filter, setFilter] = useState('PENDING')
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [selection, setSelection] = useState(null)
  const [note, setNote] = useState('')
  async function load() {
    setLoading(true); setError('')
    try { setApplications(await api.request('/api/admin/onboarding/applications')) }
    catch (failure) { setError(failure.message) } finally { setLoading(false) }
  }
  useEffect(() => { load() }, [])
  async function decide(event) {
    event.preventDefault(); if (busy || !selection) return
    setBusy(true); setError(''); setMessage('')
    try {
      await api.request(`/api/admin/onboarding/applications/${selection.application.id}/decision`, {method:'POST',body:{status:selection.status,note}})
      setMessage(selection.status === 'APPROVED' ? 'Application approved. The account and linked partner profile have been created.' : 'Application rejected. The applicant can view your note using their reference.')
      const approved = selection.status === 'APPROVED'
      setSelection(null); setNote(''); await load()
      if (approved) await onApproved()
    } catch (failure) { setError(failure.message) } finally { setBusy(false) }
  }
  const visible = applications.filter(item => filter === 'ALL' || item.status === filter)
  return <section className="onboarding-review">
    <div className="onboarding-heading"><div><h2>Partner applications</h2><p>Review restaurant owners and delivery partners before activating their accounts.</p></div><button className="btn-secondary" disabled={loading || busy} onClick={load}>Refresh</button></div>
    <div className="onboarding-filters" aria-label="Filter applications">{['PENDING','APPROVED','REJECTED','ALL'].map(status => <button key={status} disabled={busy} aria-pressed={filter === status} className={`filter-pill ${filter === status ? 'active' : ''}`} onClick={() => setFilter(status)}>{status[0]+status.slice(1).toLowerCase()} ({applications.filter(item => status === 'ALL' || item.status === status).length})</button>)}</div>
    {error && <p className="login-error" role="alert">{error}</p>}{message && <p className="auth-success" role="status">{message}</p>}
    {loading ? <p role="status">Loading applications…</p> : !visible.length ? <div className="menu-empty"><h3>No {filter === 'ALL' ? '' : filter.toLowerCase()} applications</h3><p>New applications will appear here when partners submit their signup forms.</p></div> : <div className="onboarding-list">{visible.map(application => <article className="onboarding-card" key={application.id}>
      <header><div><span className="eyebrow">{application.role === 'OWNER' ? 'RESTAURANT OWNER' : 'DELIVERY PARTNER'}</span><h3>{application.role === 'OWNER' ? application.restaurantName : application.name}</h3></div><span className={`application-status status-${application.status.toLowerCase()}`}>{application.status}</span></header>
      <dl><div><dt>Applicant</dt><dd>{application.name}</dd></div><div><dt>Email</dt><dd>{application.email}</dd></div><div><dt>Mobile</dt><dd>{application.mobile}</dd></div><div><dt>Submitted</dt><dd>{new Date(application.createdAt).toLocaleString()}</dd></div>
      {application.role === 'OWNER' ? <><div><dt>Restaurant description</dt><dd>{application.description}</dd></div><div><dt>Dispatch address</dt><dd>{application.shopNo}, {application.street}, {application.area}, {application.city}, {application.state} {application.pincode}</dd></div><div><dt>Coordinates</dt><dd>{application.latitude}, {application.longitude}</dd></div></> : <><div><dt>Delivery city</dt><dd>{application.city}</dd></div><div><dt>Vehicle</dt><dd>{application.vehicleType} · {application.vehicleNumber}</dd></div></>}
      {application.reviewedAt && <div><dt>Reviewed</dt><dd>{new Date(application.reviewedAt).toLocaleString()} by {application.reviewedBy}</dd></div>}{application.reviewNote && <div><dt>Review note</dt><dd>{application.reviewNote}</dd></div>}</dl>
      {application.status === 'PENDING' && <div className="home-actions"><button className="btn-primary" disabled={busy} onClick={() => { setSelection({application,status:'APPROVED'}); setNote(''); setError('') }}>Review approval</button><button className="btn-secondary" disabled={busy} onClick={() => { setSelection({application,status:'REJECTED'}); setNote(''); setError('') }}>Reject</button></div>}
    </article>)}</div>}
    {selection && <div className="modal-backdrop"><section className="modal-box" role="dialog" aria-modal="true" aria-labelledby="decision-title"><h2 id="decision-title">{selection.status === 'APPROVED' ? 'Approve' : 'Reject'} {selection.application.name}?</h2><p className="application-help">{selection.status === 'APPROVED' ? `This creates the ${selection.application.role === 'OWNER' ? 'owner account, restaurant, and dispatch address. The restaurant starts closed until its menu is ready.' : 'delivery account and an active delivery profile.'}` : 'No account will be created. Explain what the applicant needs to resolve.'}</p><form onSubmit={decide}><label className="form-field" htmlFor="review-note">Note visible to the applicant {selection.status === 'REJECTED' ? '(required)' : '(optional)'}<textarea id="review-note" autoFocus maxLength={1000} required={selection.status === 'REJECTED'} value={note} disabled={busy} onChange={event => setNote(event.target.value)}/></label>{error && <p role="alert" className="login-error">{error}</p>}<div className="home-actions"><button className="btn-primary" disabled={busy || (selection.status === 'REJECTED' && !note.trim())}>{busy ? 'Saving…' : 'Confirm decision'}</button><button type="button" className="btn-secondary" disabled={busy} onClick={() => { setSelection(null); setError('') }}>Cancel</button></div></form></section></div>}
  </section>
}
