import { test } from 'node:test'
import assert from 'node:assert/strict'
import { parseRoute, tabPath } from './navigation.js'
test('home, navigation, restaurant deep links and unknown pages resolve consistently', () => {
 assert.deepEqual(parseRoute(''), {tab:'home',restaurantId:null})
 for (const tab of ['home','menu','orders','reviews','admin','tester','partner']) assert.equal(parseRoute('#'+tabPath(tab)).tab,tab)
 assert.deepEqual(parseRoute('#/restaurants/123'),{tab:'menu',restaurantId:'123'})
 assert.equal(parseRoute('#/missing').tab,'not-found')
})
test('all four panels have distinct login and signup deep links', () => {
 for (const panel of ['customer','admin','owner','delivery']) for (const mode of ['login','signup']) {
  const tab = `${panel}-${mode}`
  assert.equal(tabPath(tab),`/${panel}/${mode}`)
  assert.deepEqual(parseRoute(`#/${panel}/${mode}`),{tab,restaurantId:null})
 }
 assert.equal(parseRoute('#/unknown/login').tab,'not-found')
 assert.equal(parseRoute('#/admin/reset').tab,'not-found')
})
