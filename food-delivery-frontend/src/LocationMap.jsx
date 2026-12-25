import React, {useEffect,useRef,useState} from 'react'
import * as api from './api'
let loader
export function loadMaps() {
 if(window.google?.maps) return Promise.resolve(window.google.maps)
 if(!loader) loader=new Promise((resolve,reject)=>{
  const script=document.createElement('script')
  const fail=()=>{clearTimeout(timer);script.remove();loader=null;reject(Error('Google Maps could not load'))}
  const timer=setTimeout(fail,20000)
  window.cravingoMapReady=()=>{clearTimeout(timer);resolve(window.google.maps)}
  script.src=`https://maps.googleapis.com/maps/api/js?key=${encodeURIComponent(import.meta.env.VITE_GOOGLE_MAPS_API_KEY)}&loading=async&callback=cravingoMapReady&libraries=marker`
  script.onerror=fail;document.head.append(script)
 })
 return loader
}
export default function LocationMap({restaurant,orderId}) {
 const ref=useRef(null), [tracking,setTracking]=useState(null),[error,setError]=useState('')
 const key=import.meta.env.VITE_GOOGLE_MAPS_API_KEY
 useEffect(()=>{if(!orderId)return;let active=true; const refresh=()=>api.request(`/api/orders/${orderId}/tracking`).then(data=>{if(active)setTracking(data)}).catch(e=>{if(active)setError(e.message)});refresh();const timer=setInterval(refresh,15000);return()=>{active=false;clearInterval(timer)}},[orderId])
 const kitchen=tracking?.restaurant || restaurant
 useEffect(()=>{let active=true;let markers=[];if(!key || !kitchen || kitchen.latitude==null || kitchen.longitude==null)return;loadMaps().then(maps=>{if(!active)return; const center={lat:Number(kitchen.latitude),lng:Number(kitchen.longitude)}; const map=new maps.Map(ref.current,{center,zoom:15,mapId:import.meta.env.VITE_GOOGLE_MAPS_MAP_ID || 'DEMO_MAP_ID'});markers.push(new maps.marker.AdvancedMarkerElement({map,position:center,title:kitchen.name || 'Restaurant'}));if(tracking?.driver){const position={lat:tracking.driver.latitude,lng:tracking.driver.longitude};markers.push(new maps.marker.AdvancedMarkerElement({map,position,title:'Delivery partner (latest GPS report)'}));const bounds=new maps.LatLngBounds();bounds.extend(center);bounds.extend(position);map.fitBounds(bounds,60)}}).catch(e=>setError(e.message));return()=>{active=false;markers.forEach(m=>m.map=null)}},[key,kitchen?.latitude,kitchen?.longitude,tracking?.driver?.updatedAt])
 return <section className="location-map-card"><h3>{orderId?'Delivery tracking':'Restaurant location'}</h3>{!key?<p>Google Maps is awaiting configuration.</p>:!kitchen?<p>Restaurant coordinates unavailable.</p>:<div ref={ref} className="google-map" aria-label="Restaurant and delivery partner map"/>}{error&&<p role="alert">{error}</p>}{orderId&&<p>{tracking?.driver?`GPS accuracy: approximately ${Math.round(tracking.driver.accuracy)} m. Updated ${new Date(tracking.driver.updatedAt).toLocaleTimeString()}.`:'Live location unavailable. Tracking appears during delivery when the assigned partner shares a recent GPS position.'}</p>}<small>Sample restaurant coordinates are illustrative. GPS accuracy depends on the device and signal.</small></section>
}
export function ShareLocation() {
 const [sharing,setSharing]=useState(false),[message,setMessage]=useState(''); const watch=useRef(null)
 useEffect(()=>()=>{if(watch.current!=null)navigator.geolocation.clearWatch(watch.current)},[])
 const stop=async(preserveMessage)=>{if(watch.current!=null)navigator.geolocation.clearWatch(watch.current);watch.current=null;setSharing(false);try{await api.request('/api/delivery/location',{method:'DELETE'});setMessage(preserveMessage || 'Location sharing stopped')}catch(e){setMessage(e.message)}}
 return <section className="location-map-card"><h3>Share delivery location</h3><p>While this page is open, share GPS updates with customers whose active deliveries are assigned to you.</p><button className="filter-pill" onClick={()=>{if(sharing){stop();return}if(!navigator.geolocation){setMessage('Geolocation is unavailable');return}setSharing(true);watch.current=navigator.geolocation.watchPosition(position=>api.request('/api/delivery/location',{method:'PUT',body:{latitude:position.coords.latitude,longitude:position.coords.longitude,accuracy:position.coords.accuracy}}).then(()=>setMessage('GPS position shared')).catch(e=>setMessage(e.message)),e=>{setMessage(e.message);stop(e.message)},{enableHighAccuracy:true,maximumAge:10000,timeout:20000})}}>{sharing?'Stop sharing':'Enable GPS sharing'}</button><p role="status">{message}</p></section>
}
