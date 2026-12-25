import React, { useState } from 'react'
import { ShoppingBag, ShieldCheck, Building, Truck, ArrowRight } from 'lucide-react'
import * as api from './api'
import { accountRole, roleDestination, requirePortalRole, loginErrorMessage } from './auth'
import PartnerApplication from './PartnerApplication'

export const portals = {
  customer: { role: 'CUSTOMER', label: 'Customer', icon: ShoppingBag, headline: 'Your next favorite meal awaits.', description: 'Save your favorites, order from local kitchens, and follow every delivery.' },
  admin: { role: 'ADMIN', label: 'Administrator', icon: ShieldCheck, headline: 'Keep every order running smoothly.', description: 'Manage accounts, restaurants, pricing, and payments from your admin panel.' },
  owner: { role: 'OWNER', label: 'Restaurant owner', icon: Building, headline: 'Great food. A growing business.', description: 'Manage incoming orders and keep your kitchen moving from your restaurant panel.' },
  delivery: { role: 'DELIVERY_BOY', label: 'Delivery partner', icon: Truck, headline: 'Bring a little joy to every doorstep.', description: 'View assigned pickups, manage deliveries, and update order progress.' }
}

const basicHeader = (email, password) => `Basic ${btoa(Array.from(new TextEncoder().encode(`${email}:${password}`), byte => String.fromCharCode(byte)).join(''))}`

export default function AuthPortal({ portal, mode, navigate, onAuthenticated, signedIn, currentRole }) {
  const config = portals[portal]
  const Icon = config.icon
  const signup = mode === 'signup'
  const staff = portal !== 'customer'
  const [form, setForm] = useState({ name: '', email: '', mobile: '', password: '', confirm: '', adminEmail: '', adminPassword: '' })
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [created, setCreated] = useState(false)
  const [host, setHost] = useState(api.getApiHost())
  const field = (key, label, type = 'text', extra = {}) => <label className="form-field" htmlFor={`portal-${key}`}><span>{label}</span><input id={`portal-${key}`} type={type} required value={form[key]} onChange={event => setForm({ ...form, [key]: event.target.value })} {...extra} /></label>

  async function submit(event) {
    event.preventDefault()
    if (busy) return
    setError(''); setBusy(true)
    try {
      api.setApiHost(host)
      const email = form.email.trim()
      if (signup && !created) {
        if (form.password !== form.confirm) throw new Error('Passwords must match.')
        const headers = { Authorization: staff ? basicHeader(form.adminEmail.trim(), form.adminPassword) : '' }
        if (staff) {
          const authorizer = await api.request('/api/auth/me', { headers })
          if (accountRole(authorizer) !== 'ADMIN') throw new Error('An existing administrator must authorize this account.')
        }
        const roles = await api.request('/api/roles', { headers })
        const role = roles.find(item => item.roleName === config.role)
        if (!role) throw new Error(`${config.label} registration is unavailable. Contact an administrator.`)
        await api.request('/api/users', { method: 'POST', headers, body: { name: form.name.trim(), email, mobile: form.mobile.trim(), password: form.password, roleId: role.roleId ?? role.id } })
        setCreated(true)
        setForm(previous => ({ ...previous, adminEmail: '', adminPassword: '', confirm: '' }))
      }
      // Validate the selected panel before changing the application's active session.
      const headers = { Authorization: basicHeader(email, form.password) }
      const identity = await api.request('/api/auth/me', { headers })
      const detected = requirePortalRole(identity, config.role)
      const users = await api.request('/api/users', { headers })
      const account = users.find(user => user.email?.toLowerCase() === identity.username.toLowerCase())
      if (!account) throw new Error('Account profile could not be loaded. Please try signing in again.')
      await onAuthenticated({ account: { ...account, role: detected }, email, password: form.password })
    } catch (failure) {
      setError(loginErrorMessage(failure, config.role))
    } finally { setBusy(false) }
  }

  return <section className="auth-page">
    <nav className="auth-portals" aria-label="Choose your panel">{Object.entries(portals).map(([key, item]) => {
      const PortalIcon = item.icon
      return <button key={key} className={`auth-portal-link ${key === portal ? 'active' : ''}`} aria-current={key === portal ? 'page' : undefined} disabled={busy} onClick={() => navigate(`${key}-${mode}`)}><PortalIcon size={18} />{item.label}</button>
    })}</nav>
    <div className="auth-layout">
      <aside className="auth-intro"><span className="auth-role-icon"><Icon size={30} /></span><span className="eyebrow">CRAVINGO · {config.label.toUpperCase()} PANEL</span><h1>{config.headline}</h1><p>{config.description}</p><div className="auth-intro-note"><ShieldCheck size={20} /><span>A dedicated space for your {staff ? 'work' : 'food journey'}.</span></div></aside>
      {signup && ['owner','delivery'].includes(portal) && !signedIn ? <PartnerApplication portal={portal} config={config} navigate={navigate} /> : <div className="auth-card">
        <div className="auth-mode-tabs"><button disabled={busy} className={!signup ? 'active' : ''} onClick={() => navigate(`${portal}-login`)}>Log in</button><button disabled={busy} className={signup ? 'active' : ''} onClick={() => navigate(`${portal}-signup`)}>Sign up</button></div>
        <h2>{config.label} {signup ? 'signup' : 'login'}</h2>
        <p>{signup ? 'Create an account for this panel.' : 'Welcome back. Sign in to your panel.'}</p>
        {!signup && ['owner','delivery'].includes(portal) && <p>Applied already? <button className="application-text-link" onClick={() => navigate(`${portal}-signup`)}>Check your application status</button></p>}
        {signedIn ? <div className="auth-session"><p>You are already signed in. Sign out from Account before switching accounts.</p><button className="btn-primary" onClick={() => navigate(roleDestination(currentRole))}>Open my panel <ArrowRight size={16} /></button></div> : <form onSubmit={submit}>
          <fieldset disabled={busy}>
            {signup && !created && field('name', 'Full name', 'text', { autoComplete: 'name' })}
            {field('email', 'Email address', 'email', { autoComplete: 'username' })}
            {signup && !created && field('mobile', 'Mobile number', 'tel', { pattern: '[0-9]{10}', maxLength: 10, autoComplete: 'tel', title: 'Enter a 10-digit mobile number' })}
            {field('password', 'Password', 'password', { autoComplete: signup && !created ? 'new-password' : 'current-password', ...(signup && !created ? { minLength: 8 } : {}) })}
            {signup && !created && field('confirm', 'Confirm password', 'password', { autoComplete: 'new-password', minLength: 8 })}
            {signup && !created && staff && <div className="auth-authorization"><h3>Administrator authorization</h3><p>An existing administrator must authorize new {config.label.toLowerCase()} accounts.{portal !== 'admin' && ' After signup, an administrator must link your account to your restaurant or delivery profile.'}</p>{field('adminEmail', 'Authorizing administrator email', 'email', { autoComplete: 'off' })}{field('adminPassword', 'Authorizing administrator password', 'password', { autoComplete: 'off' })}</div>}
            {created && <p role="status" className="auth-success">Account created. {error ? 'You can retry login below without creating another account.' : 'Opening your panel…'}</p>}
            {error && <p role="alert" className="login-error">{error}</p>}
            <button className="btn-primary auth-submit" type="submit">{busy ? 'Please wait…' : signup && !created ? `Create ${config.label.toLowerCase()} account` : 'Log in'}<ArrowRight size={17} /></button>
            <details className="connection-settings"><summary>Connection settings</summary><label className="form-field" htmlFor="portal-host"><span>Backend URL</span><input id="portal-host" type="url" required value={host} onChange={event => setHost(event.target.value)} /></label></details>
          </fieldset>
        </form>}
      </div>}
    </div>
  </section>
}
