export async function readOrderEvents(body,onEvent) {
 const reader=body.getReader(), decoder=new TextDecoder()
 let buffer='',event='message',data=[]
 try {
  for (;;) {
   const chunk=await reader.read();if(chunk.done)break
   buffer+=decoder.decode(chunk.value,{stream:true})
   if(buffer.length>65536)throw Error('Event frame too large')
   let end
   while((end=buffer.indexOf('\n'))!==-1) {
    const line=buffer.slice(0,end).replace(/\r$/,'');buffer=buffer.slice(end+1)
    if(!line){if(data.length)onEvent(event);event='message';data=[]}
    else if(line.startsWith('event:'))event=line.slice(6).trim()
    else if(line.startsWith('data:')){data.push(line.slice(5));if(data.join('').length>65536)throw Error('Event frame too large')}
   }
  }
 } finally {try{await reader.cancel()}catch{}reader.releaseLock()}
}

export function subscribeOrderEvents({url,headers,onChange,onConnection=()=>{},fetcher=fetch}) {
 let stopped=false,controller,retryTimer,idleTimer,delay=1000
 const connect=async()=>{
  if(stopped)return
  controller=new AbortController();let retry=true
  const keepAlive=()=>{clearTimeout(idleTimer);idleTimer=setTimeout(()=>controller.abort(),45000)}
  keepAlive()
  try {
   const response=await fetcher(url,{headers:{...headers,Accept:'text/event-stream'},signal:controller.signal,cache:'no-store'})
   if(response.status===401 || response.status===403){retry=false;throw Error('Sign in required')}
   if(!response.ok || !response.body || !response.headers.get('content-type')?.includes('text/event-stream'))throw Error('Live updates unavailable')
   await readOrderEvents(response.body,event=>{
    if(stopped)return
    keepAlive()
    if(event==='ready'){delay=1000;onConnection('live');onChange()}
    else if(event==='orders-changed')onChange()
   })
  } catch {/* Polling continues independently when streaming is unavailable. */}
  finally {
   clearTimeout(idleTimer)
   if(!stopped){onConnection('fallback');if(retry){retryTimer=setTimeout(connect,delay);delay=Math.min(delay*2,30000)}}
  }
 }
 connect()
 return()=>{stopped=true;clearTimeout(idleTimer);clearTimeout(retryTimer);controller?.abort()}
}
