import test from 'node:test'
import assert from 'node:assert/strict'
import {detectOrderUpdates} from './orderStatusUpdates.js'
const order=(orderStatus,id=40,userId=1)=>({orderId:id,userId,orderStatus})
test('initial history is silent, while each observed transition produces one update',()=>{
 let result=detectOrderUpdates(null,[order('PLACED'),order('DELIVERED',41)],1)
 assert.equal(result.updates.length,0)
 for(const status of ['CONFIRMED','PREPARING','OUT_FOR_DELIVERY','DELIVERED']) {
  result=detectOrderUpdates(result.snapshot,[order(status)],1)
  assert.equal(result.updates.length,1);assert.equal(result.updates[0].status,status)
  result=detectOrderUpdates(result.snapshot,[order(status)],1)
  assert.equal(result.updates.length,0)
 }
})
test('new orders and cancellations notify, other customers and unknown statuses do not',()=>{
 const previous=detectOrderUpdates(null,[order('PLACED')],1).snapshot
 const result=detectOrderUpdates(previous,[order('CANCELLED'),order('PLACED',42),order('CONFIRMED',43,2),order('INVALID',44)],1)
 assert.deepEqual(result.updates.map(update=>update.status),['CANCELLED','PLACED'])
 assert.equal(result.snapshot.has('43'),false);assert.equal(result.snapshot.has('44'),false)
 assert.equal(previous.get('40'),'PLACED')
})
test('a missing row does not cause duplicate notifications and invalid responses preserve baseline',()=>{
 const previous=detectOrderUpdates(null,[order('PREPARING')],1).snapshot
 const empty=detectOrderUpdates(previous,[],1)
 assert.equal(detectOrderUpdates(empty.snapshot,[order('PREPARING')],1).updates.length,0)
 assert.throws(()=>detectOrderUpdates(previous,null,1))
 assert.equal(previous.get('40'),'PREPARING')
})
