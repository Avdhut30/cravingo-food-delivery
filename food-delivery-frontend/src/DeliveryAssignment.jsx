import React, {useEffect,useState} from 'react'
import * as api from './api'
export default function DeliveryAssignment({orderId,admin=false,onAssigned}) {
 const [partners,setPartners]=useState([]),[selected,setSelected]=useState(''),[error,setError]=useState(''),[busy,setBusy]=useState(false),[message,setMessage]=useState('')
 const base=admin?'/api/admin':'/api/owner/panel'
 async function load(){setBusy(true);setError('');try{setPartners(await api.request(`${base}/delivery-partners`))}catch(e){setError(e.message)}finally{setBusy(false)}}
 useEffect(()=>{load()},[admin])
 async function assign(event){event.preventDefault();if(busy)return;setBusy(true);setError('');try{const result=await api.request(`${base}/orders/${orderId}/assignment`,{method:'POST',body:{partnerId:Number(selected)}});setMessage(`Assigned to ${result.partnerName}`);onAssigned?.()}catch(e){setError(e.message)}finally{setBusy(false)}}
 return <form className="delivery-assignment" onSubmit={assign}><label htmlFor={`assign-${orderId}`}>Delivery partner</label><select id={`assign-${orderId}`} required disabled={busy} value={selected} onChange={e=>setSelected(e.target.value)}><option value="">Choose a delivery partner</option>{partners.map(p=><option key={p.id} value={p.id}>{p.name} · {p.vehicleType}</option>)}</select><button className="btn-secondary" disabled={busy||!selected}>{busy?'Saving…':'Assign delivery'}</button><button className="application-text-link" type="button" disabled={busy} onClick={load}>Refresh partners</button>{!busy&&!partners.length&&<p>No active delivery partners available. Approve a delivery application first.</p>}{error&&<p role="alert" className="login-error">{error}</p>}{message&&<p role="status">{message}</p>}</form>
}
