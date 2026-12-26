import test from 'node:test'
import assert from 'node:assert/strict'
import { acquirePreciseLocation, validCoordinates } from './preciseLocation.js'

test('keeps the most accurate fix and clears the watch when target is reached', () => {
 let success, options, cleared=[], positions=[], complete
 const geo={watchPosition(fn,err,opts){success=fn;options=opts;return 7},clearWatch(id){cleared.push(id)}}
 acquirePreciseLocation(geo,{onPosition:p=>positions.push(p.coords.accuracy),onComplete:p=>complete=p,onError:()=>assert.fail()})
 for(const accuracy of [80,45,50,8,3]) success({coords:{latitude:18.52,longitude:73.85,accuracy}})
 assert.deepEqual(positions,[80,45,8]);assert.equal(complete.coords.accuracy,8)
 assert.deepEqual(cleared,[7]);assert.equal(options.maximumAge,0);assert.equal(options.enableHighAccuracy,true)
})
test('permission failure stops tracking and returns the previous best fix', () => {
 let success, failure, result, cleared=false
 const geo={watchPosition(fn,err){success=fn;failure=err;return 2},clearWatch(){cleared=true}}
 acquirePreciseLocation(geo,{onPosition:()=>{},onComplete:()=>assert.fail(),onError:(error,best)=>result={error,best}})
 success({coords:{latitude:18,longitude:73,accuracy:40}});failure({code:1})
 assert.equal(result.best.coords.accuracy,40);assert.equal(result.error.code,1);assert.ok(cleared)
})
test('finishes after the acquisition window and ignores readings after cancellation', async () => {
 let success, completed
 const geo={watchPosition(fn){success=fn;return 1},clearWatch(){}}
 acquirePreciseLocation(geo,{duration:5,onPosition:()=>{},onComplete:p=>completed=p,onError:()=>assert.fail()})
 success({coords:{latitude:18,longitude:73,accuracy:90}})
 await new Promise(resolve=>setTimeout(resolve,20))
 assert.equal(completed.coords.accuracy,90)
 let updates=0
 const stop=acquirePreciseLocation(geo,{onPosition:()=>updates++,onComplete:()=>assert.fail(),onError:()=>assert.fail()})
 stop();success({coords:{latitude:18,longitude:73,accuracy:1}});assert.equal(updates,0)
})


test('a temporary high accuracy failure uses the standard provider instead of stopping',()=>{
 let success, failure, fallbackOptions, completed
 const geo={watchPosition(fn,err){success=fn;failure=err;return 5},clearWatch(){},getCurrentPosition(fn,err,options){fallbackOptions=options;fn({coords:{latitude:18.52,longitude:73.85,accuracy:20}})}}
 acquirePreciseLocation(geo,{onPosition:()=>{},onComplete:p=>completed=p,onError:()=>assert.fail()})
 failure({code:2})
 assert.equal(completed.coords.accuracy,20)
 assert.equal(fallbackOptions.enableHighAccuracy,false)
 assert.equal(fallbackOptions.maximumAge,0)
 success({coords:{latitude:19,longitude:74,accuracy:2}})
 assert.equal(completed.coords.accuracy,20)
})

test('no-provider results and invalid or stale readings end in an actionable timeout',async()=>{
 let success, failure, received=0, error
 const geo={watchPosition(fn,err){success=fn;failure=err;return 5},clearWatch(){}}
 acquirePreciseLocation(geo,{duration:5,onPosition:()=>received++,onComplete:()=>assert.fail(),onError:e=>error=e})
 success({coords:{latitude:undefined,longitude:null,accuracy:1}})
 success({coords:{latitude:18,longitude:73,accuracy:1},timestamp:Date.now()-120000})
 await new Promise(resolve=>setTimeout(resolve,20))
 assert.equal(received,0);assert.equal(error.code,3)
 failure({code:1});assert.equal(error.code,3)
})

test('a coarse fix remains available while fallback improves it, and cancellation ignores late fallback',async()=>{
 let success, fallbackSuccess, completed, reads=[]
 const geo={watchPosition(fn){success=fn;return 5},clearWatch(){},getCurrentPosition(fn){fallbackSuccess=fn}}
 const stop=acquirePreciseLocation(geo,{fallbackDelay:1,duration:1000,onPosition:p=>reads.push(p.coords.accuracy),onComplete:p=>completed=p,onError:()=>assert.fail()})
 success({coords:{latitude:18,longitude:73,accuracy:1500}})
 await new Promise(resolve=>setTimeout(resolve,10))
 assert.deepEqual(reads,[1500]);assert.equal(completed,undefined)
 stop();fallbackSuccess({coords:{latitude:18,longitude:73,accuracy:10}})
 assert.deepEqual(reads,[1500]);assert.equal(completed,undefined)
})

test('coordinates reject absent, blank, non-finite, and out-of-range values without rejecting zero',()=>{
 for(const pair of [[null,null],[undefined,undefined],[' ',' '],['no',20],[91,20],[18,181],[Infinity,20]]) assert.equal(validCoordinates(...pair),false)
 assert.equal(validCoordinates(0,0),true);assert.equal(validCoordinates('18.52','73.85'),true)
})
