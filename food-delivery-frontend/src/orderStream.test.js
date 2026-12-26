import test from 'node:test'
import assert from 'node:assert/strict'
import {readOrderEvents,subscribeOrderEvents} from './orderStream.js'
const body=chunks=>new ReadableStream({start(controller){for(const text of chunks)controller.enqueue(new TextEncoder().encode(text));controller.close()}})
test('SSE parses split frames, CRLF, comments and heartbeat events',async()=>{
 const events=[]
 await readOrderEvents(body([':keepalive\r\neve','nt: ready\r\ndata: {}\r\n\r','\nevent: orders-changed\ndata: {}\n\nevent: heartbeat\ndata: {}\n\n']),event=>events.push(event))
 assert.deepEqual(events,['ready','orders-changed','heartbeat'])
})
test('incomplete events are not dispatched and oversized frames are rejected',async()=>{
 let calls=0
 await readOrderEvents(body(['event: orders-changed\ndata: {}']),()=>calls++)
 assert.equal(calls,0)
 await assert.rejects(readOrderEvents(body(['x'.repeat(70000)]),()=>{}))
})
test('stream authentication is sent in headers, and stopping cancels the connection',async()=>{
 let controller,request,changes=0,states=[]
 const stream=new ReadableStream({start(value){controller=value}})
 const stop=subscribeOrderEvents({url:'http://localhost/events',headers:{Authorization:'Basic test'},onChange:()=>changes++,onConnection:state=>states.push(state),fetcher:async(url,options)=>{request={url,options};return new Response(stream,{headers:{'Content-Type':'text/event-stream'}})}})
 controller.enqueue(new TextEncoder().encode('event: ready\ndata: {}\n\nevent: orders-changed\ndata: {}\n\n'))
 await new Promise(resolve=>setTimeout(resolve,5))
 stop();controller.close()
 assert.equal(changes,2);assert.deepEqual(states,['live'])
 assert.equal(request.options.headers.Authorization,'Basic test');assert.ok(request.options.signal.aborted)
 assert.equal(new URL(request.url).search,'')
})
test('unauthorized streams use fallback without endlessly retrying credentials',async()=>{
 let states=[],requests=0
 const stop=subscribeOrderEvents({url:'http://localhost/events',headers:{},onChange:()=>assert.fail(),onConnection:state=>states.push(state),fetcher:async()=>{requests++;return new Response('',{status:401})}})
 await new Promise(resolve=>setTimeout(resolve,5));stop()
 assert.equal(requests,1);assert.deepEqual(states,['fallback'])
})
