import React, { useEffect, useState } from 'react'
export function validateDemoCard(card) {
 const number = card.number.replace(/\D/g,'')
 if (!['4242424242424242','4000000000000002'].includes(number)) return 'Use a provided test card number only.'
 if (!card.name.trim()) return 'Enter a test cardholder name.'
 if (!/^\d{2}\/\d{2}$/.test(card.expiry)) return 'Enter expiry as MM/YY.'
 const [month,year] = card.expiry.split('/').map(Number)
 if (month < 1 || month > 12 || new Date(2000+year,month,1) <= new Date()) return 'Use a future expiry date.'
 if (!/^\d{3}$/.test(card.cvv)) return 'Enter a three digit test CVV.'
 return ''
}
export default function DemoPaymentFields({method,onValidity}) {
 const [card,setCard] = useState({number:'',name:'',expiry:'',cvv:''})
 const [upi,setUpi] = useState('customer@demo')
 const error = method.includes('CARD') ? validateDemoCard(card) : method === 'UPI' && !/^[a-z0-9._-]+@demo$/i.test(upi) ? 'Use a test UPI ID ending in @demo.' : ''
 const decline = method.includes('CARD') && card.number.replace(/\D/g,'') === '4000000000000002'
 useEffect(() => { onValidity({valid:!error,decline}) },[error,decline,onValidity])
 if (method === 'UPI') return <div className="demo-payment-fields"><div className="demo-qr"><img width="180" height="180" src="https://api.qrserver.com/v1/create-qr-code/?size=180x180&data=CRAVINGO-DEMO-ONLY-NO-PAYMENT" alt="Demo QR encoding CRAVINGO-DEMO-ONLY-NO-PAYMENT" /><strong>DEMO QR - NO PAYMENT</strong></div><p>This QR contains demo text. It cannot initiate a bank transfer.</p><label>Test UPI ID<input value={upi} onChange={e=>setUpi(e.target.value)} autoComplete="off" placeholder="customer@demo" /></label>{error && <p role="status">{error}</p>}</div>
 if (!method.includes('CARD')) return null
 const update = (key,value) => setCard(previous=>({...previous,[key]:value}))
 return <div className="demo-payment-fields"><button type="button" className="filter-pill" onClick={()=>setCard({number:'4242 4242 4242 4242',name:'Demo Customer',expiry:'12/30',cvv:'123'})}>Fill successful test card</button><button type="button" className="filter-pill" onClick={()=>setCard({number:'4000 0000 0000 0002',name:'Demo Customer',expiry:'12/30',cvv:'123'})}>Fill declined test card</button><label>Test card number<input value={card.number} inputMode="numeric" autoComplete="off" maxLength={19} placeholder="4242 4242 4242 4242" onChange={e=>update('number',e.target.value.replace(/\D/g,'').slice(0,16).replace(/(.{4})/g,'$1 ').trim())} /></label><label>Test cardholder name<input value={card.name} autoComplete="off" maxLength={60} onChange={e=>update('name',e.target.value)} /></label><div className="form-grid-2"><label>Expiry (MM/YY)<input value={card.expiry} maxLength={5} placeholder="12/30" onChange={e=>update('expiry',e.target.value)} /></label><label>Test CVV<input type="password" inputMode="numeric" autoComplete="off" value={card.cvv} maxLength={3} onChange={e=>update('cvv',e.target.value.replace(/\D/g,''))} /></label></div>{error && <p role="status">{error}</p>}<small>Test fields stay in this dialog and are never sent to the server.</small></div>
}
