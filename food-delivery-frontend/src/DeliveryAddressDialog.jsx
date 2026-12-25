import React, { useEffect, useRef, useState } from 'react'
import { X, MapPin, Navigation, ShieldCheck, ChevronRight } from 'lucide-react'
import AddressLocationPicker from './AddressLocationPicker'
import { acquirePreciseLocation } from './preciseLocation'
export default function DeliveryAddressDialog({ form, setForm, busy, error, onSubmit, onClose }) {
 const dialog = useRef(null)
 const [showCoordinates,setShowCoordinates] = useState(false)
 const hasCoordinates = form.latitude !== '' && form.longitude !== ''
 const cancelLocation = useRef(null)
 const [accuracy,setAccuracy] = useState(null), [locationMessage,setLocationMessage] = useState('')
 useEffect(() => () => cancelLocation.current?.(), [])
 const manualChange = () => {cancelLocation.current?.();setLocating(false);setAccuracy(null);setLocationMessage('Pin selected manually. Check your building entrance.')}
 const [locating,setLocating] = useState(false), [locationError,setLocationError] = useState('')
 useEffect(() => {
  const previous = document.activeElement
  const previousOverflow = document.body.style.overflow
  document.body.style.overflow = 'hidden'
  dialog.current.querySelector('#address-houseNo')?.focus()
  const keyboard = event => {
   if (event.key === 'Escape' && !busy) onClose()
   if (event.key !== 'Tab') return
   const nodes = [...dialog.current.querySelectorAll('button:not(:disabled),input:not(:disabled),select:not(:disabled),a[href],[tabindex="0"]')].filter(node => node.getClientRects().length > 0)
   const first = nodes[0], last = nodes[nodes.length-1]
   if (event.shiftKey && document.activeElement === first) {event.preventDefault();last?.focus()}
   else if (!event.shiftKey && document.activeElement === last) {event.preventDefault();first?.focus()}
  }
  document.addEventListener('keydown',keyboard)
  return () => {document.removeEventListener('keydown',keyboard);document.body.style.overflow=previousOverflow;previous?.focus()}
 }, [busy])
 const field = (key,label,extra={}) => <label className="form-field" htmlFor={`address-${key}`}><span>{label}</span><input id={`address-${key}`} required value={form[key]} onChange={event => {if(key === 'latitude' || key === 'longitude') manualChange();setForm(previous => ({...previous,[key]:event.target.value}))}} {...extra}/></label>
 function locate() {
  if (!navigator.geolocation || !window.isSecureContext) {setLocationError('Current location is unavailable on this connection. Open this app at localhost on this computer, or use a secure link. You can also enter coordinates manually.');return}
  cancelLocation.current?.()
  setLocating(true);setLocationError('');setAccuracy(null);setLocationMessage('Finding your location. This may take a few seconds.')
  cancelLocation.current=acquirePreciseLocation(navigator.geolocation, {
   onPosition: position => {setForm(previous => ({...previous,latitude:position.coords.latitude,longitude:position.coords.longitude}));setAccuracy(position.coords.accuracy)},
   onComplete: best => {setLocating(false);setLocationMessage(best ? 'Best GPS reading selected. Verify your entrance on the map.' : '');if(!best) setLocationError('No GPS reading received. Choose a pin or enter coordinates.')},
   onError: (failure,best) => {setLocating(false);setLocationMessage(best ? 'Best available GPS reading retained. Verify the pin.' : '');setLocationError(failure.code===1 ? 'Location permission denied. Enable it in your browser site settings, or choose a map pin.' : 'GPS unavailable or timed out. Try outdoors, choose a pin, or enter coordinates.')}
  })
 }
 return <div className="modal-backdrop" onClick={() => !busy && onClose()}><section ref={dialog} className="modal-box delivery-address-dialog" role="dialog" aria-modal="true" aria-labelledby="address-dialog-title" onClick={event => event.stopPropagation()}>
  <div className="modal-header address-dialog-header"><div className="address-heading"><span className="address-heading-icon"><MapPin size={22}/></span><div><span className="address-eyebrow">DELIVERY DETAILS</span><h2 id="address-dialog-title">Add delivery address</h2><p>A little detail helps us reach your doorstep.</p></div></div><button className="btn-close" type="button" aria-label="Close address form" disabled={busy} onClick={onClose}><X size={18}/></button></div>
  <form onSubmit={event=>{if(!hasCoordinates) {event.preventDefault();setShowCoordinates(true);setLocationError('Choose your location or enter coordinates to continue.');return}onSubmit(event)}}><fieldset className="plain-fieldset" disabled={busy}>
   <div className="address-dialog-body">
   <section className="address-section"><div className="address-section-heading"><span>01</span><div><h3>Delivery location</h3><p>Find your building, then confirm the entrance.</p></div></div>
   <button className="address-locate-button" aria-label={locating ? "Finding your location" : "Use my current location"} type="button" disabled={locating} onClick={locate}><Navigation size={19}/><span>{locating ? 'Finding your location...' : 'Use my current location'}<small>Use your device location for a faster setup</small></span><span aria-hidden="true">{locating ? '...' : <ChevronRight size={17}/>}</span></button>
   {locating && <button className="btn-secondary" type="button" onClick={()=>{cancelLocation.current?.();setLocating(false);setLocationMessage('Search stopped. Confirm your selected location.')}}>Stop GPS search</button>}
   {(locationMessage || accuracy != null) && <p className="address-location-status" role="status">{locationMessage}{accuracy != null && ` Accuracy: approximately ${Math.ceil(accuracy)} m.`}</p>}
   {accuracy > 30 && <p className="application-help">For a closer match, try outdoors or adjust the entrance pin.</p>}
   {locationError && <p role="alert" className="address-location-notice">{locationError}</p>}
   <AddressLocationPicker form={form} setForm={setForm} disabled={busy || locating} onManualChange={manualChange}/>
   <button type="button" className="address-coordinate-toggle" aria-expanded={showCoordinates} onClick={()=>setShowCoordinates(value=>!value)}>{showCoordinates ? 'Hide coordinates' : hasCoordinates ? 'Location selected - Edit coordinates' : 'Enter coordinates manually'}</button>
   <div hidden={!showCoordinates} className="address-coordinate-fields"><p>Paste the latitude and longitude of your delivery entrance.</p><div className="form-grid-2">{field('latitude','Latitude',{required:showCoordinates,type:'number',min:-90,max:90,step:'any',placeholder:'e.g. 18.520430'})}{field('longitude','Longitude',{required:showCoordinates,type:'number',min:-180,max:180,step:'any',placeholder:'e.g. 73.856744'})}</div></div>
   </section>
   <section className="address-section"><div className="address-section-heading"><span>02</span><div><h3>Address details</h3><p>Add your flat number and a nearby landmark.</p></div></div>
   <div className="form-grid-2">{field('houseNo','Flat / house number',{maxLength:100})}{field('buildingName','Building / society',{maxLength:150})}</div>
   {field('street','Street',{maxLength:200})}
   <div className="form-grid-2">{field('area','Area',{maxLength:120})}{field('landmark','Landmark (optional)',{required:false,maxLength:150})}</div>
   <div className="form-grid-2">{field('city','City',{maxLength:120})}{field('state','State',{maxLength:120})}</div>
   <div className="form-grid-2">{field('pincode','Pincode',{pattern:'[1-9][0-9]{5}',maxLength:6,inputMode:'numeric'})}<label className="form-field" htmlFor="address-type"><span>Address type</span><select id="address-type" value={form.addressType} onChange={event => setForm(previous => ({...previous,addressType:event.target.value}))}><option value="HOME">Home</option><option value="WORK">Work</option><option value="OTHER">Other</option></select></label></div>
   </section></div>
   <div className="address-dialog-footer"><p><ShieldCheck size={15}/> Used to deliver your orders</p>
   {error && <p role="alert" className="login-error">{error}</p>}
   <button className="btn-primary" type="submit" disabled={locating}>{busy ? 'Saving address...' : 'Save delivery address'}</button></div>
  </fieldset></form>
 </section></div>
}
