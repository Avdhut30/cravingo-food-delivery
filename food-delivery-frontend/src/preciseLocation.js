export function acquirePreciseLocation(geolocation, { onPosition, onComplete, onError, duration = 20000 }) {
 let watch, timer, best, stopped = false
 const stop = () => {
  stopped = true
  clearTimeout(timer)
  if (watch != null) geolocation.clearWatch(watch)
 }
 const finish = () => {stop();onComplete(best)}
 timer = setTimeout(finish, duration)
 watch = geolocation.watchPosition(position => {
  if(stopped) return
  const {latitude, longitude, accuracy} = position.coords
  if(!Number.isFinite(latitude) || !Number.isFinite(longitude) || Math.abs(latitude)>90 || Math.abs(longitude)>180 || !Number.isFinite(accuracy) || accuracy<0) return
  if(!best || accuracy < best.coords.accuracy) {best=position;onPosition(position)}
  if(accuracy <= 10) finish()
 }, error => {if(!stopped) {stop();onError(error,best)}}, {enableHighAccuracy:true,maximumAge:0,timeout:20000})
 if(stopped && watch != null) geolocation.clearWatch(watch)
 return stop
}
