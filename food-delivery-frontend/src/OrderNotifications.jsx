import { ORDER_REFRESH_EVENT } from './useOrderLiveUpdates'
import React, { useEffect, useRef, useState } from 'react'
import { Bell, CheckCheck, ChevronRight, PackageCheck, X } from 'lucide-react'
import * as api from './api'
import { detectOrderUpdates } from './orderStatusUpdates.js'

export default function OrderNotifications({ userId, onOrders, onViewOrders, liveStatus }) {
 const [items,setItems] = useState([]), [open,setOpen] = useState(false)
 const [connection,setConnection] = useState('connecting'), [announcement,setAnnouncement] = useState('')
 const root = useRef(null), trigger = useRef(null), closeButton = useRef(null)
 const callbacks = useRef({onOrders,onViewOrders})
 callbacks.current = {onOrders,onViewOrders}
 useEffect(() => {
  let active=true, snapshot=null, timer, controller, pending=false, queued=false, sequence=0
  const refresh = async () => {
   if (!active || document.hidden) return
   if(pending){queued=true;return}
   clearTimeout(timer);pending=true
   controller=new AbortController()
   const timeout=setTimeout(()=>controller.abort(),12000)
   try {
    const orders=await api.request('/api/orders',{signal:controller.signal})
    if (!active) return
    const result=detectOrderUpdates(snapshot,orders,userId)
    snapshot=result.snapshot
    callbacks.current.onOrders(orders.filter(order=>order.userId==null || String(order.userId)===String(userId)))
    setConnection('connected')
    if(result.updates.length) {
     const now=new Date().toISOString()
     const fresh=result.updates.map(update=>({...update,id:`${Date.now()}-${sequence++}`,createdAt:now,read:false}))
     setItems(previous=>[...fresh.reverse(),...previous].slice(0,50))
     setAnnouncement(fresh.length===1 ? `Order #${fresh[0].orderId}: ${fresh[0].title}. ${fresh[0].message}` : `${fresh.length} new order updates. Open notifications for details.`)
    }
   } catch {if(active) setConnection('offline')}
   finally {clearTimeout(timeout);pending=false;if(active){if(queued){queued=false;queueMicrotask(refresh)}else timer=setTimeout(refresh,10000)}}
  }
  const resume = () => {if(!document.hidden) refresh()}
  refresh()
  window.addEventListener(ORDER_REFRESH_EVENT,resume);window.addEventListener('focus',resume);document.addEventListener('visibilitychange',resume)
  return () => {active=false;clearTimeout(timer);controller?.abort();window.removeEventListener(ORDER_REFRESH_EVENT,resume);window.removeEventListener('focus',resume);document.removeEventListener('visibilitychange',resume)}
 }, [userId])
 useEffect(() => {
  if(!open) return
  closeButton.current?.focus()
  const dismiss=event=>{if(!root.current?.contains(event.target))setOpen(false)}
  const keyboard=event=>{if(event.key==='Escape'){setOpen(false);trigger.current?.focus()}}
  document.addEventListener('pointerdown',dismiss);document.addEventListener('keydown',keyboard)
  return()=>{document.removeEventListener('pointerdown',dismiss);document.removeEventListener('keydown',keyboard)}
 },[open])
 const unread=items.filter(item=>!item.read).length
 const markRead=()=>setItems(previous=>previous.map(item=>({...item,read:true})))
 const view=()=>{markRead();setOpen(false);callbacks.current.onViewOrders()}
 return <div ref={root} className="order-notifications">
  <span className="sr-only" role="status" aria-live="polite">{announcement}</span>
  <button ref={trigger} className="notification-trigger" type="button" aria-label={`Order notifications${unread ? `, ${unread} unread` : ''}`} aria-expanded={open} aria-controls="order-notification-panel" onClick={()=>setOpen(value=>!value)}><Bell size={19}/>{unread>0 && <span className="notification-count">{unread>9?'9+':unread}</span>}</button>
  {open && <section id="order-notification-panel" className="notification-panel" aria-label="Order notifications">
   <header><div><span className="notification-eyebrow">YOUR ORDERS</span><h2>Notifications <span>{unread>0 ? `${unread} new` : 'All caught up'}</span></h2></div><button ref={closeButton} className="btn-close" type="button" aria-label="Close notifications" onClick={()=>{setOpen(false);trigger.current?.focus()}}><X size={17}/></button></header>
   <p className={`notification-connection ${connection}`} role="status">{connection==='offline' ? 'Updates paused. We will retry automatically.' : connection==='connecting' ? 'Connecting to your orders...' : liveStatus==='live' ? 'Live updates connected.' : 'Order updates refresh automatically while this page is open.'}</p>
   {items.length>0 ? <><div className="notification-actions"><button type="button" disabled={!unread} onClick={markRead}><CheckCheck size={14}/> Mark all as read</button></div><ul className="notification-list">{items.map(item=><li key={item.id} className={item.read?'read':'unread'}><button type="button" onClick={view}><span className={`notification-icon ${item.status}`}><PackageCheck size={18}/></span><span><strong>{item.title}<small>Order #{item.orderId}</small></strong><span className="notification-message">{item.message}</span><time dateTime={item.createdAt}>{new Date(item.createdAt).toLocaleTimeString([],{hour:'2-digit',minute:'2-digit'})}</time></span>{!item.read && <i aria-label="Unread"/>}</button></li>)}</ul></> : <div className="notification-empty"><span><Bell size={25}/></span><h3>You're all caught up</h3><p>New updates will appear here as your order makes its way to you.</p></div>}
   <footer><button type="button" onClick={view}>View my orders <ChevronRight size={15}/></button><small>Updates are kept for this signed-in session.</small></footer>
  </section>}
 </div>
}
