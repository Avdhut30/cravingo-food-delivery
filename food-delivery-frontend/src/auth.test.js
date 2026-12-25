import {test} from 'node:test'
import assert from 'node:assert/strict'
import {accountRole,roleDestination,requirePortalRole,loginErrorMessage} from './auth.js'
test('server roles determine login destination regardless of portal preference',()=>{
 for(const [role,destination] of [['ADMIN','admin'],['OWNER','partner'],['DELIVERY_BOY','partner'],['CUSTOMER','menu']]) {
 assert.equal(roleDestination(accountRole({authorities:[{authority:'ROLE_'+role}]})),destination)
 }
 assert.throws(()=>accountRole({authorities:[]}))
})
test('unauthorized sign-in explains credentials and partner approval without masking other failures', () => {
 const unauthorized = Object.assign(new Error('HTTP 401:'), {status:401})
 assert.match(loginErrorMessage(unauthorized,'DELIVERY_BOY'), /administrator must approve/)
 assert.match(loginErrorMessage(unauthorized,'OWNER'), /Check your application status/)
 assert.equal(loginErrorMessage(unauthorized,'CUSTOMER'),'Sign-in failed. Check your email and password.')
 assert.equal(loginErrorMessage(new Error('Wrong panel'),'ADMIN'),'Wrong panel')
})
test('each panel accepts its own role and rejects all other account roles', () => {
 const roles = ['ADMIN','OWNER','DELIVERY_BOY','CUSTOMER']
 for (const expected of roles) for (const actual of roles) {
  const identity = {authorities:[{authority:`ROLE_${actual}`}]}
  if (expected === actual) assert.equal(requirePortalRole(identity,expected),actual)
  else assert.throws(() => requirePortalRole(identity,expected), /different panel/)
 }
 assert.throws(() => requirePortalRole({authorities:[]},'ADMIN'), /no supported role/)
})
