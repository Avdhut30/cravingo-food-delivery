import test from 'node:test'
import assert from 'node:assert/strict'
import { acquirePreciseLocation } from './preciseLocation.js'

test('keeps the most accurate fix and clears the watch when target is reached', () => {
 let success, options, cleared=[], positions=[], complete
 const geo={watchPosition(fn,err,opts){success=fn;options=opts;return 7},clearWatch(id){cleared.push(id)}}
 acquirePreciseLocation(geo,{onPosition:p=>positions.push(p.coords.accuracy),onComplete:p=>complete=p,onError:()=>assert.fail()})
 for(const accuracy of [80,25,50,8,3]) success({coords:{latitude:18.52,longitude:73.85,accuracy}})
 assert.deepEqual(positions,[80,25,8]);assert.equal(complete.coords.accuracy,8)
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
