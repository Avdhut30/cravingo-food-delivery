import React, { useEffect, useRef, useState } from 'react'
import { Plus, Pencil, Utensils } from 'lucide-react'
import * as api from './api'

const emptyDish = { foodname:'', description:'', price:'', cuisine:'', foodtype:'VEG', available:true }
export default function OwnerMenu({ onChanged }) {
  const [data,setData] = useState(null)
  const [form,setForm] = useState(emptyDish)
  const [editing,setEditing] = useState(null)
  const [loading,setLoading] = useState(true)
  const [saving,setSaving] = useState(false)
  const [error,setError] = useState('')
  const [message,setMessage] = useState('')
  const nameInput = useRef(null)
  const update = (key,value) => setForm(previous => ({...previous,[key]:value}))
  async function load() {
    setLoading(true); setError('')
    try { setData(await api.request('/api/owner/menu')) } catch(failure) { setError(failure.message) } finally { setLoading(false) }
  }
  useEffect(() => { load() }, [])
  async function save(event) {
    event.preventDefault(); if(saving) return
    setSaving(true); setError(''); setMessage('')
    try {
      const dish = await api.request(`/api/owner/menu${editing === null ? '' : `/${editing}`}`,{method:editing === null ? 'POST':'PUT',body:{...form,price:form.price}})
      setData(previous => ({...previous,items:editing === null ? [...previous.items,dish] : previous.items.map(item => item.foodid === editing ? dish : item)}))
      setMessage(editing === null ? 'Dish added to your menu.' : 'Dish updated.')
      setForm(emptyDish); setEditing(null)
      onChanged?.()
    } catch(failure) { setError(failure.message) } finally { setSaving(false) }
  }
  function edit(dish) {
    setEditing(dish.foodid); setForm({...dish,price:String(dish.price)}); setMessage(''); setError('')
    nameInput.current?.focus(); nameInput.current?.scrollIntoView({behavior:'smooth',block:'center'})
  }
  async function toggleOpen() {
    if(saving) return
    setSaving(true); setError(''); setMessage('')
    try {
      const result = await api.request('/api/owner/menu/status',{method:'PUT',body:{open:!data.open}})
      setData(previous => ({...previous,open:result.open}))
      setMessage(result.open ? 'Restaurant is open. Customers can now add your available dishes to their cart.' : 'Restaurant closed. New items cannot be added to carts.')
      onChanged?.()
    } catch(failure) { setError(failure.message) } finally { setSaving(false) }
  }
  return <section className="owner-menu">
    <div className="onboarding-heading"><div><h2>Your restaurant menu</h2><p>Add dishes with clear descriptions and prices. Changes appear in the customer menu.</p></div><button className="btn-secondary" disabled={saving || loading} onClick={load}>Refresh menu</button></div>
    {error && <p className="login-error" role="alert">{error}</p>}{message && <p className="auth-success" role="status">{message}</p>}
    {loading ? <p role="status">Loading your menu…</p> : data && <>
      <div className="owner-menu-restaurant"><Utensils size={19}/><strong>{data.restaurantName}</strong><span>{data.open ? 'Restaurant open' : 'Restaurant closed'}</span><button className="btn-secondary" disabled={saving} onClick={toggleOpen}>{saving ? 'Saving…' : data.open ? 'Close restaurant' : 'Open restaurant'}</button></div>
      {!data.open && <p className="application-help">Add your dishes, then open your restaurant when you are ready to accept orders.</p>}
      <div className="owner-menu-layout"><form className="admin-card owner-dish-form" onSubmit={save}>
        <h3>{editing === null ? 'Add a new dish' : 'Edit dish'}</h3>
        <fieldset disabled={saving}>
          <label className="form-field" htmlFor="owner-dish-name">Dish name<input id="owner-dish-name" ref={nameInput} required maxLength={120} placeholder="e.g. Paneer Butter Masala" value={form.foodname} onChange={event => update('foodname',event.target.value)}/></label>
          <label className="form-field" htmlFor="owner-dish-description">Description<textarea id="owner-dish-description" required maxLength={255} rows={4} placeholder="Describe the ingredients, flavour, and portion size" value={form.description} onChange={event => update('description',event.target.value)}/><small>{form.description.length}/255 characters</small></label>
          <div className="form-grid-2"><label className="form-field" htmlFor="owner-dish-price">Price (INR)<input id="owner-dish-price" type="number" required min="0.01" max="100000" step="0.01" placeholder="199.00" value={form.price} onChange={event => update('price',event.target.value)}/></label>
          <label className="form-field" htmlFor="owner-dish-type">Food type<select id="owner-dish-type" value={form.foodtype} onChange={event => update('foodtype',event.target.value)}><option value="VEG">Vegetarian</option><option value="NON_VEG">Non-vegetarian</option></select></label></div>
          <label className="form-field" htmlFor="owner-dish-cuisine">Cuisine<input id="owner-dish-cuisine" required maxLength={80} placeholder="e.g. North Indian" value={form.cuisine} onChange={event => update('cuisine',event.target.value)}/></label>
          <label className="owner-availability"><input type="checkbox" checked={form.available} onChange={event => update('available',event.target.checked)}/>Available to order</label>
          <div className="home-actions"><button className="btn-primary" type="submit">{saving ? 'Saving…' : editing === null ? <><Plus size={16}/>Add dish</> : 'Save changes'}</button>{editing !== null && <button className="btn-secondary" type="button" onClick={() => {setEditing(null);setForm(emptyDish);setError('')}}>Cancel</button>}</div>
        </fieldset>
      </form><div className="owner-dish-list"><h3>Menu items ({data.items.length})</h3>{data.items.length === 0 ? <div className="menu-empty"><Utensils size={28}/><h3>Your menu starts here</h3><p>Add your first dish using the form.</p></div> : data.items.map(dish => <article className="owner-dish-card" key={dish.foodid}><div className="owner-dish-heading"><div><span className={`owner-diet ${dish.foodtype === 'VEG' ? 'veg':'non-veg'}`}>{dish.foodtype === 'VEG' ? 'Vegetarian':'Non-vegetarian'}</span><h4>{dish.foodname}</h4></div><strong>{new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR'}).format(dish.price)}</strong></div><p>{dish.description}</p><div className="owner-dish-meta"><span>{dish.cuisine}</span><span>{dish.available ? 'Available':'Sold out'}</span><button className="btn-secondary" disabled={saving} onClick={() => edit(dish)} aria-label={`Edit ${dish.foodname}`}><Pencil size={14}/>Edit</button></div></article>)}</div></div>
    </>}
  </section>
}
