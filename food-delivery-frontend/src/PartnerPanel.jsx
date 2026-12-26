import { ORDER_REFRESH_EVENT } from './useOrderLiveUpdates'
import { ShareLocation } from './LocationMap'
import React, { useEffect, useState, useRef } from 'react'
import { getPartnerPanel, advancePartnerOrder } from './api'
import OwnerMenu from './OwnerMenu'
import DeliveryAssignment from './DeliveryAssignment'
export default function PartnerPanel({ role, onMenuChanged, liveStatus }) {
 const delivery = role === 'DELIVERY_BOY'
 const [tab,setTab] = useState('orders')
 const [data,setData] = useState(null), [error,setError] = useState(''), [busy,setBusy] = useState(false)
 const active=useRef(true),pending=useRef(false),queued=useRef(false)
 const load = async (quiet=false) => {
  if(pending.current){queued.current=true;return}pending.current=true
  if(!quiet)setBusy(true)
  try{const result=await getPartnerPanel(delivery);if(active.current){setData(result);setError('')}}catch(e){if(active.current)setError(e.message)}finally{pending.current=false;if(active.current){setBusy(false);if(queued.current){queued.current=false;queueMicrotask(()=>load(true))}}}
 }
 useEffect(() => {
  active.current=true;setData(null);load()
  const refresh=()=>{if(!document.hidden)load(true)}
  const timer=setInterval(refresh,10000)
  window.addEventListener(ORDER_REFRESH_EVENT,refresh);window.addEventListener('focus',refresh);document.addEventListener('visibilitychange',refresh)
  return()=>{active.current=false;clearInterval(timer);window.removeEventListener(ORDER_REFRESH_EVENT,refresh);window.removeEventListener('focus',refresh);document.removeEventListener('visibilitychange',refresh)}
 },[role])
 const advance = async (order,status) => { setBusy(true); try { await advancePartnerOrder(delivery,order.id,status); await load() } catch(e) { setError(e.message); setBusy(false) } }
 const next = delivery ? {PREPARING:'OUT_FOR_DELIVERY',OUT_FOR_DELIVERY:'DELIVERED'} : {PLACED:'CONFIRMED',CONFIRMED:'PREPARING'}
 return <section className="partner-panel"><span className="eyebrow">CRAVINGO PARTNERS</span><h1>{delivery ? 'Delivery partner panel' : 'Restaurant owner panel'}</h1><p>{delivery ? 'Manage your assigned pickups and deliveries.' : 'Accept incoming orders and manage kitchen preparation.'}</p><p className="live-order-status" role="status">{liveStatus==='live' ? 'Live updates connected.' : 'Automatic refresh is active.'}</p><div className="partner-panel-tabs">{!delivery && <><button className={`filter-pill ${tab === 'orders' ? 'active' : ''}`} onClick={() => setTab('orders')}>Orders</button><button className={`filter-pill ${tab === 'menu' ? 'active' : ''}`} onClick={() => setTab('menu')}>Manage menu</button></>}</div>{!delivery && tab === 'menu' ? <OwnerMenu onChanged={onMenuChanged}/> : <><button className="filter-pill" disabled={busy} onClick={()=>load()}>{busy ? 'Loading...' : 'Refresh orders'}</button>{error && <p role="alert">{error}</p>}{data && !data.linked && <div className="menu-empty"><h2>Complete partner onboarding</h2><p>An administrator must link your account email to a {delivery ? 'delivery partner profile' : 'restaurant record'} before work appears here.</p></div>}{data?.linked && <>{delivery && <ShareLocation/>}<div className="discovery-toolbar"><strong>{data.orders.filter(o => !['DELIVERED','CANCELLED'].includes(o.status)).length} active orders</strong><span>{data.orders.filter(o => o.status === 'DELIVERED').length} delivered</span></div>{data.orders.length === 0 && <p>No orders assigned yet.</p>}<div className="restaurant-grid">{data.orders.map(order => <article className="restaurant-choice" key={order.id}><strong>Order #{order.id}</strong><span>{order.restaurant}</span><span>{order.status.replaceAll('_',' ')}</span><span>INR {Number(order.total || 0).toFixed(2)}</span>{delivery && <p>{order.address || 'Delivery address unavailable'}</p>}{!delivery && ['CONFIRMED','PREPARING'].includes(order.status) && <DeliveryAssignment orderId={order.id} onAssigned={load}/>} {!delivery && order.status==='PLACED' && <button className="btn-danger" disabled={busy} onClick={()=>{if(window.confirm('Reject this order?'))advance(order,'CANCELLED')}}>Reject order</button>}{next[order.status] && <button className="btn-primary" disabled={busy} onClick={() => advance(order,next[order.status])}>Mark {next[order.status].replaceAll('_',' ').toLowerCase()}</button>}</article>)}</div></>}</>}</section>
}
