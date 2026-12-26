export const LOCATION_SEARCH_MS = 15000

export function validCoordinates(latitude, longitude) {
 const present = value => value != null && String(value).trim() !== ''
 return present(latitude) && present(longitude) && Number.isFinite(Number(latitude)) && Number.isFinite(Number(longitude)) && Math.abs(Number(latitude)) <= 90 && Math.abs(Number(longitude)) <= 180
}

export function acquirePreciseLocation(geolocation, { onPosition, onComplete, onError, onProgress = () => {}, duration = LOCATION_SEARCH_MS, fallbackDelay = 3500 }) {
 let watch, deadline, fallbackTimer, best, stopped = false, fallbackStarted = false, lastError
 const stop = () => {
  if (stopped) return
  stopped = true
  clearTimeout(deadline);clearTimeout(fallbackTimer)
  if (watch != null) geolocation.clearWatch(watch)
 }
 const finish = () => {
  if (stopped) return
  stop()
  if (best) onComplete(best)
  else onError(lastError || {code:3,message:'Location search timed out'}, null)
 }
 const accept = position => {
  if (stopped) return
  const {latitude,longitude,accuracy} = position.coords || {}
  if (!validCoordinates(latitude,longitude) || !Number.isFinite(accuracy) || accuracy < 0) return
  if (Number.isFinite(position.timestamp) && Date.now() - position.timestamp > 60000) return
  if (!best || accuracy < best.coords.accuracy) {
   best = position
   onPosition(position)
   onProgress('refining')
  }
  if (accuracy <= 30) finish()
 }
 const fail = error => {
  if (stopped) return
  lastError = error
  if (error.code === 1) {stop();onError(error,best);return}
  // A temporary provider failure must not discard a fix or prevent fallback.
  fallback()
 }
 const fallback = () => {
  if (stopped || fallbackStarted || typeof geolocation.getCurrentPosition !== 'function') return
  fallbackStarted = true
  onProgress('fallback')
  try {geolocation.getCurrentPosition(accept, error => {
   if(stopped) return
   lastError=error
   if(error.code === 1) {stop();onError(error,best)}
  }, {enableHighAccuracy:false,maximumAge:0,timeout:Math.min(duration,8000)})}
  catch(error) {lastError={code:2,message:error.message}}
 }
 deadline = setTimeout(finish,duration)
 fallbackTimer = setTimeout(fallback,Math.min(fallbackDelay,duration))
 try {watch = geolocation.watchPosition(accept,fail,{enableHighAccuracy:true,maximumAge:0,timeout:Math.min(duration,10000)})}
 catch(error) {fail({code:2,message:error.message})}
 // Some implementations and test providers invoke callbacks synchronously.
 if(stopped && watch != null) geolocation.clearWatch(watch)
 return stop
}
