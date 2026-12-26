import { test } from 'node:test'
import assert from 'node:assert/strict'
import { setApiHost, getApiHost, setCredentials, request, executeRawRequest } from './api.js'

test('saving the API host persists it without an undefined variable', () => {
  const values = new Map()
  globalThis.window = {}
  globalThis.localStorage = { setItem: (key, value) => values.set(key, value) }
  setApiHost('http://localhost:8082/')
  assert.equal(getApiHost(), 'http://localhost:8082')
  assert.equal(values.get('food_delivery_api_host'), 'http://localhost:8082')
  delete globalThis.window
  delete globalThis.localStorage
})
test('API failures preserve status for login error handling', async () => {
 const originalFetch = globalThis.fetch
 globalThis.fetch = async () => new Response('',{status:401})
 try {
  await assert.rejects(request('/api/auth/me'), error => error.status === 401)
 } finally { globalThis.fetch = originalFetch }
})

test('API requests and the tester send credentials, and clearing removes them', async () => {
  const originalFetch = globalThis.fetch
  const calls = []
  globalThis.fetch = async (url, config) => {
    calls.push({ url, config })
    return new Response(JSON.stringify({ status: 'UP' }), { status: 200 })
  }
  try {
    setCredentials('admin@foodapp.local', 'FoodApp@2026!')
    await request('/api/auth/me')
    await executeRawRequest({ path: '/api/auth/me' })
    const expected = `Basic ${Buffer.from('admin@foodapp.local:FoodApp@2026!').toString('base64')}`
    assert.equal(calls[0].config.headers.Authorization, expected)
    assert.equal(calls[1].config.headers.Authorization, expected)
    setCredentials('', '')
    await request('/')
    assert.equal(calls[2].config.headers.Authorization, undefined)
  } finally {
    globalThis.fetch = originalFetch
    setCredentials('', '')
  }
})


test('delivery errors retain structured distance details for checkout diagnostics', async () => {
 const originalFetch=globalThis.fetch
 const details={message:'Address is outside the delivery radius',code:'OUTSIDE_DELIVERY_RADIUS',distance:42,maxRadius:15}
 globalThis.fetch=async()=>new Response(JSON.stringify(details),{status:400})
 try {await assert.rejects(request('/api/prices/delivery-fee'),error=>error.status===400 && error.details.distance===42 && error.details.maxRadius===15)}
 finally {globalThis.fetch=originalFetch}
})
