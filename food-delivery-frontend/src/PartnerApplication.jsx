import React, { useState } from 'react'
import { ArrowRight, CheckCircle2 } from 'lucide-react'
import * as api from './api'

export default function PartnerApplication({ portal, config, navigate }) {
  const owner = portal === 'owner'
  const storageKey = `cravingo_application_${portal}`
  const [form, setForm] = useState({ name:'', email:'', mobile:'', password:'', confirm:'', restaurantName:'', description:'', shopNo:'', street:'', area:'', city:'', state:'', pincode:'', latitude:'', longitude:'', vehicleType:'MOTORCYCLE', vehicleNumber:'' })
  const [reference, setReference] = useState(() => { try { return localStorage.getItem(storageKey) || '' } catch { return '' } })
  const [receipt, setReceipt] = useState(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [host, setHost] = useState(api.getApiHost())
  const [submitted, setSubmitted] = useState(false)
  const update = (key, value) => setForm(previous => ({ ...previous, [key]:value }))
  const field = (key, label, type = 'text', extra = {}) => <label className="form-field" htmlFor={`application-${key}`}><span>{label}</span><input id={`application-${key}`} required type={type} value={form[key]} onChange={event => update(key,event.target.value)} {...extra}/></label>
  async function apply(event) {
    event.preventDefault(); if (busy) return
    setError(''); setBusy(true)
    try {
      if (form.password !== form.confirm) throw new Error('Passwords must match.')
      api.setApiHost(host)
      const { confirm, ...fields } = form
      const body = { ...fields, role:config.role, email:form.email.trim(), shopNo:owner ? Number(form.shopNo) : null, latitude:owner ? Number(form.latitude) : null, longitude:owner ? Number(form.longitude) : null }
      const result = await api.request('/api/onboarding/applications', { method:'POST', headers:{Authorization:''}, body })
      setReceipt(result); setReference(result.reference); setSubmitted(true)
      setForm(previous => ({ ...previous, password:'', confirm:'' }))
      try { localStorage.setItem(storageKey,result.reference) } catch { /* The reference is also displayed for manual saving. */ }
    } catch (failure) { setError(failure.message) } finally { setBusy(false) }
  }
  async function check(event) {
    event.preventDefault(); if (busy) return
    setError(''); setReceipt(null); setBusy(true)
    try {
      api.setApiHost(host)
      const result = await api.request(`/api/onboarding/applications/${encodeURIComponent(reference.trim())}`, { headers:{Authorization:''} })
      if (result.role !== config.role) throw new Error('This reference belongs to a different panel. Check it from the matching signup page.')
      setReceipt(result)
    } catch (failure) { setError(failure.message) } finally { setBusy(false) }
  }
  return <div className="auth-card partner-application">
    <div className="auth-mode-tabs"><button disabled={busy} onClick={() => navigate(`${portal}-login`)}>Log in</button><button className="active" disabled={busy} onClick={() => {setSubmitted(false);setError('')}}>Sign up</button></div>
    <h2>{config.label} application</h2><p>Submit your details for admin review. Once approved, log in with the email and password you choose here.</p>
    {error && <p role="alert" className="login-error">{error}</p>}
    {submitted ? <div className="application-submitted"><CheckCircle2 size={30}/><h3>Application submitted</h3><p>Your account will be activated after approval. Save your reference below to check progress from any device.</p></div> : <form onSubmit={apply}>
      <fieldset disabled={busy}>
        <h3 className="application-section-title">Your details</h3>
        {field('name','Full name','text',{autoComplete:'name',maxLength:120})}
        {field('email','Email address','email',{autoComplete:'email',maxLength:254})}
        {field('mobile','Mobile number','tel',{pattern:'[0-9]{10}',maxLength:10,autoComplete:'tel',title:'Enter a 10-digit mobile number'})}
        {field('password','Choose a password','password',{minLength:8,maxLength:72,autoComplete:'new-password'})}
        {field('confirm','Confirm password','password',{minLength:8,maxLength:72,autoComplete:'new-password'})}
        <h3 className="application-section-title">{owner ? 'Restaurant details' : 'Delivery profile'}</h3>
        {owner ? <>
          {field('restaurantName','Restaurant name','text',{maxLength:180})}
          {field('description','Cuisine and restaurant description','text',{maxLength:255})}
          {field('shopNo','Shop / unit number','number',{min:1,step:1})}
          {field('street','Street','text',{maxLength:200})}{field('area','Area','text',{maxLength:120})}
          {field('city','City','text',{maxLength:120})}{field('state','State','text',{maxLength:120})}
          {field('pincode','Pincode','text',{pattern:'[1-9][0-9]{5}',maxLength:6,inputMode:'numeric'})}
          <p className="application-help">Enter your kitchen’s dispatch coordinates for delivery distance calculations.</p>
          <div className="form-grid-2">{field('latitude','Latitude','number',{min:-90,max:90,step:'any'})}{field('longitude','Longitude','number',{min:-180,max:180,step:'any'})}</div>
        </> : <>
          {field('city','Delivery city','text',{maxLength:120})}
          <label className="form-field" htmlFor="application-vehicleType"><span>Vehicle type</span><select id="application-vehicleType" value={form.vehicleType} onChange={event => update('vehicleType',event.target.value)}>{['MOTORCYCLE','SCOOTER','BICYCLE','CAR'].map(type => <option key={type} value={type}>{type[0]+type.slice(1).toLowerCase()}</option>)}</select></label>
          {field('vehicleNumber',form.vehicleType === 'BICYCLE' ? 'Bicycle identifier' : 'Vehicle registration number','text',{maxLength:40})}
        </>}
        <button className="btn-primary auth-submit" type="submit">{busy ? 'Submitting…' : 'Submit application'}<ArrowRight size={17}/></button>
      </fieldset>
    </form>}
    <section className="application-tracking" aria-label="Check application status">
      <h3>Check application status</h3><p>Keep this reference private. It lets you view your application status and review note.</p>
      <form onSubmit={check}><label className="form-field" htmlFor="application-reference"><span>Application reference</span><input id="application-reference" required value={reference} onChange={event => setReference(event.target.value)} disabled={busy}/></label><button className="btn-secondary" disabled={busy || !reference.trim()}>{busy ? 'Please wait…' : 'Check status'}</button></form>
      {receipt && <div className="application-receipt" role="status"><strong>{receipt.status}</strong><code>{receipt.reference}</code><p>{receipt.status === 'PENDING' ? 'Awaiting admin review. Login becomes available after approval.' : receipt.status === 'APPROVED' ? 'Your account and partner profile are ready. You can log in now.' : 'Your application was rejected. Contact an administrator before applying again.'}</p>{receipt.reviewNote && <p><b>Admin note:</b> {receipt.reviewNote}</p>}{receipt.status === 'APPROVED' && <button className="btn-primary" onClick={() => navigate(`${portal}-login`)}>Go to login <ArrowRight size={16}/></button>}</div>}
    </section>
    <details className="connection-settings"><summary>Connection settings</summary><label className="form-field" htmlFor="application-host"><span>Backend URL</span><input id="application-host" type="url" value={host} disabled={busy} onChange={event => setHost(event.target.value)}/></label></details>
  </div>
}
