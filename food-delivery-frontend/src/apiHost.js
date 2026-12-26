export function chooseApiHost({location,savedHost,configuredHost}) {
 const origin=location && /^https?:$/.test(location.protocol) ? location.origin : null
 const fallback=origin ? `${origin}/backend` : 'http://localhost:8082'
 const loopback=host=>['localhost','127.0.0.1','[::1]'].includes(host)
 const usable=value=>{
  try {
   const url=new URL(value)
   if(!['http:','https:'].includes(url.protocol) || url.username || url.password)return null
   if(location?.protocol==='https:' && url.protocol==='http:')return null
   if(location?.hostname && !loopback(location.hostname) && loopback(url.hostname))return null
   return url
  } catch {return null}
 }
 if(savedHost){const saved=usable(savedHost);if(saved)return saved.href.replace(/\/+$/,'')}
 if(configuredHost && configuredHost!=='same-origin') {
  const configured=usable(configuredHost)
  if(configured)return configured.pathname.replace(/\/+$/,'')==='/backend' ? `${configured.origin}/backend` : configured.origin
 }
 return fallback
}
