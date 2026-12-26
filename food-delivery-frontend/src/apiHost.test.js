import test from 'node:test'
import assert from 'node:assert/strict'
import {chooseApiHost} from './apiHost.js'
const locationFor=origin=>({origin,protocol:new URL(origin).protocol,hostname:new URL(origin).hostname})
test('phones use the app origin and a single backend proxy port',()=>{
 assert.equal(chooseApiHost({location:locationFor('http://192.168.0.109:4002')}),'http://192.168.0.109:4002/backend')
 assert.equal(chooseApiHost({location:locationFor('http://localhost:4002')}),'http://localhost:4002/backend')
})
test('HTTPS stays HTTPS and stale phone loopback settings do not point at the phone itself',()=>{
 assert.equal(chooseApiHost({location:locationFor('https://demo.example'),savedHost:'http://localhost:8082'}),'https://demo.example/backend')
 assert.equal(chooseApiHost({location:locationFor('http://192.168.0.109:4002'),savedHost:'http://127.0.0.1:8082'}),'http://192.168.0.109:4002/backend')
})
test('valid custom hosts remain supported and legacy API paths normalize',()=>{
 assert.equal(chooseApiHost({location:locationFor('http://localhost:4002'),savedHost:'http://localhost:8082/'}),'http://localhost:8082')
 assert.equal(chooseApiHost({location:locationFor('https://demo.example'),configuredHost:'https://api.example/api/users'}),'https://api.example')
 assert.equal(chooseApiHost({location:locationFor('https://demo.example'),configuredHost:'same-origin'}),'https://demo.example/backend')
})
