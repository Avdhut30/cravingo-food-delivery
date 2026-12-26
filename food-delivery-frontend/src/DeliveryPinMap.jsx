import React, { useEffect, useRef, useState } from 'react'
import { MapPin } from 'lucide-react'
import { validCoordinates } from './preciseLocation.js'
import 'leaflet/dist/leaflet.css'

export default function DeliveryPinMap({form,setForm,accuracy,disabled,onManualChange}) {
 const [open,setOpen]=useState(false), [ready,setReady]=useState(false), [error,setError]=useState('')
 const container=useRef(null), resources=useRef(null), latest=useRef(null)
 latest.current={form,setForm,accuracy,disabled,onManualChange}
 useEffect(()=>{
  if(!open) return
  let active=true
  import('leaflet').then(module=>{
   if(!active) return
   const L=module.default || module
   const map=L.map(container.current,{scrollWheelZoom:false}).setView([20.5937,78.9629],4)
   const tiles=L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener noreferrer">OpenStreetMap</a> contributors'}).addTo(map)
   tiles.on('tileerror',()=>{if(active)setError('Map images could not load. Check your connection or enter coordinates manually.')})
   const icon=L.divIcon({className:'delivery-map-marker',html:'<span aria-hidden="true"></span>',iconSize:[28,36],iconAnchor:[14,34]})
   const marker=L.marker([0,0],{icon,draggable:true,title:'Delivery entrance',alt:'Delivery entrance pin'})
   const circle=L.circle([0,0],{radius:0,weight:1,color:'#2563eb',fillOpacity:0.12,interactive:false})
   const select=latlng=>{
    if(latest.current.disabled) return
    latest.current.onManualChange()
    latest.current.setForm(previous=>({...previous,latitude:latlng.lat,longitude:latlng.lng}))
   }
   map.on('click',event=>select(event.latlng))
   marker.on('dragend',()=>select(marker.getLatLng()))
   resources.current={map,marker,circle,select}
   setReady(true)
   resources.current.cleanup=()=>map.remove()
  }).catch(()=>{if(active)setError('The map could not open. Enter coordinates manually instead.')})
  return()=>{active=false;resources.current?.cleanup();resources.current=null}
 },[open])
 useEffect(()=>{
  const r=resources.current
  if(!r) return
  if(!validCoordinates(form.latitude,form.longitude)){r.marker.remove();r.circle.remove();return}
  const point=[Number(form.latitude),Number(form.longitude)]
  r.marker.setLatLng(point).addTo(r.map)
  if(disabled) r.marker.dragging.disable();else r.marker.dragging.enable()
  if(accuracy>0){r.circle.setLatLng(point).setRadius(accuracy).addTo(r.map);r.map.fitBounds(r.circle.getBounds(),{padding:[20,20],maxZoom:18,animate:false})}
  else {r.circle.remove();r.map.setView(point,18,{animate:false})}
 },[form.latitude,form.longitude,accuracy,disabled,ready])
 return <div className="delivery-pin-map">
  {!open ? <><button type="button" className="btn-secondary" onClick={()=>setOpen(true)}><MapPin size={16}/>{validCoordinates(form.latitude,form.longitude)?'Check location on map':'Choose location on map'}</button><p>Move the entrance pin if your device cannot locate you accurately.</p></> : <>
   <div ref={container} className="delivery-leaflet-map" role="region" aria-label="Delivery entrance map"/>
   <p>Zoom to your building, then click the map or drag the pin to its entrance.{accuracy>0 && ' The blue circle shows the device\'s reported accuracy.'}</p>
   <button className="btn-secondary" type="button" disabled={!ready || disabled} onClick={()=>resources.current.select(resources.current.map.getCenter())}>Use map centre</button>
   <small>Map tiles are provided by OpenStreetMap. Enter street and flat details below.</small>
  </>}
  {error && <p className="address-location-notice" role="alert">{error}</p>}
 </div>
}
