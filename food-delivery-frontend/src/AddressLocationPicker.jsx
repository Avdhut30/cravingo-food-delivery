import React, { useEffect, useRef, useState } from 'react'
import { loadMaps } from './LocationMap'
import DeliveryPinMap from './DeliveryPinMap'
import { validCoordinates } from './preciseLocation.js'

export default function AddressLocationPicker({ form, setForm, disabled, onManualChange, accuracy }) {
 const container = useRef(null), resources = useRef(null), latest = useRef(null)
 const [ready,setReady] = useState(false)
 const [error, setError] = useState(''), [suggestion, setSuggestion] = useState(null)
 const [search, setSearch] = useState(''), [searching, setSearching] = useState(false)
 const revision = useRef(0)
 const valid = validCoordinates(form.latitude,form.longitude)
 latest.current = { form, setForm, disabled, onManualChange }
 const key = import.meta.env.VITE_GOOGLE_MAPS_API_KEY
 useEffect(() => {
  if (!key) return
  let active = true
  loadMaps().then(maps => {
   if (!active) return
   const map = new maps.Map(container.current, { center: {lat:20.5937,lng:78.9629}, zoom:5, mapId:import.meta.env.VITE_GOOGLE_MAPS_MAP_ID || 'DEMO_MAP_ID', streetViewControl:false })
   const marker = new maps.marker.AdvancedMarkerElement({ map, gmpDraggable:true, title:'Delivery entrance: drag to adjust' })
   const circle = new maps.Circle({map,radius:0,clickable:false,strokeColor:'#2563eb',fillColor:'#2563eb',fillOpacity:0.12})
   const select = position => {
    if (latest.current.disabled) return
    latest.current.onManualChange()
    latest.current.setForm(previous => ({...previous,latitude:position.lat,longitude:position.lng}))
   }
   const click = map.addListener('click', event => { if(event.latLng) select(event.latLng.toJSON()) })
   const drag = () => { const p = marker.position; if(p) select({lat:typeof p.lat === 'function' ? p.lat() : p.lat,lng:typeof p.lng === 'function' ? p.lng() : p.lng}) }
   marker.addEventListener('gmp-dragend', drag)
   resources.current = {map,marker,circle,maps,select}
   setReady(true);setError('')
   resources.current.cleanup = () => {click.remove();marker.removeEventListener('gmp-dragend',drag);marker.map=null;circle.setMap(null)}
  }).catch(() => {if(active) setError('The map is temporarily unavailable. Use your current location or enter coordinates manually.')})
  return () => {active=false;revision.current++;resources.current?.cleanup?.();resources.current=null}
 }, [key])
 useEffect(() => {
  const r=resources.current
  if(!r) return
  r.marker.gmpDraggable=!disabled
  if(!valid) {r.marker.position=null;r.circle.setRadius(0);return}
  const position={lat:Number(form.latitude),lng:Number(form.longitude)}
  r.marker.position=position;r.circle.setCenter(position);r.circle.setRadius(accuracy || 0)
  if(accuracy>0) r.map.fitBounds(r.circle.getBounds(),30)
  else {r.map.panTo(position);r.map.setZoom(18)}
 }, [form.latitude,form.longitude,valid,disabled,ready,accuracy])
 useEffect(() => {revision.current++;setSuggestion(null)},[form.latitude,form.longitude])
 async function findAddress() {
  const request=++revision.current
  setSearching(true);setError('');setSuggestion(null)
  try {
   const maps=await loadMaps()
   const result=await new maps.Geocoder().geocode({address:search})
   if(request!==revision.current) return
   const location=result.results[0]?.geometry.location
   if(!location) throw Error()
   resources.current?.select(location.toJSON())
  } catch {if(request===revision.current) setError('Address not found. Try a nearby street or use GPS.')}
  finally {setSearching(false)}
 }
 async function suggestAddress() {
  const request=++revision.current
  setSearching(true);setError('')
  try {
   const maps=await loadMaps()
   const result=await new maps.Geocoder().geocode({location:{lat:Number(form.latitude),lng:Number(form.longitude)}})
   if(request!==revision.current) return
   const address=result.results[0]
   if(!address) throw Error()
   const get=type=>address.address_components.find(c=>c.types.includes(type))?.long_name || ''
   setSuggestion({label:address.formatted_address,fields:{street:get('route'),area:get('sublocality_level_1') || get('sublocality'),city:get('locality') || get('administrative_area_level_2'),state:get('administrative_area_level_1'),pincode:get('postal_code')}})
  } catch {if(request===revision.current) setError('Could not suggest an address. Enter the address fields manually.')}
  finally {setSearching(false)}
 }
 return <section className="location-map-card address-map-picker" aria-label="Choose delivery location">
  {key && <h3>Fine-tune your entrance</h3>}
  {key ? <>
   <label className="form-field"><span>Search street, area or address</span><input value={search} onChange={e=>setSearch(e.target.value)} onKeyDown={e=>{if(e.key==='Enter'){e.preventDefault();if(!disabled && !searching && search.trim()) findAddress()}}}/></label>
   <button type="button" className="btn-secondary" disabled={disabled || searching || !search.trim()} onClick={findAddress}>Find on map</button>
   <div ref={container} className="google-map" style={{height:300,marginTop:12}} aria-label="Delivery location map"/>
   <p>Click the map or drag the pin to your building entrance. Confirm the street and house details below.</p>
   <button type="button" className="btn-secondary" disabled={disabled || searching || !valid} onClick={suggestAddress}>{searching?'Looking up address…':'Suggest address from pin'}</button>
   {suggestion && <div><p>{suggestion.label}</p><button className="btn-secondary" type="button" onClick={()=>{setForm(previous=>({...previous,...Object.fromEntries(Object.entries(suggestion.fields).filter(([,value])=>value))}));setSuggestion(null)}}>Use suggested address</button></div>}
  </> : <DeliveryPinMap form={form} setForm={setForm} accuracy={accuracy} disabled={disabled} onManualChange={onManualChange}/>}
  {error && <p role="alert">{error}</p>}
 </section>
}
