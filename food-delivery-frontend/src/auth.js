export function accountRole(identity) {
 const roles = (identity?.authorities || []).map(value => typeof value === 'string' ? value : value.authority)
 const role = ['ADMIN','OWNER','DELIVERY_BOY','CUSTOMER'].find(value => roles.includes(`ROLE_${value}`))
 if (!role) throw new Error('Your account has no supported role. Contact an administrator.')
 return role
}
export const roleDestination = role => role === 'ADMIN' ? 'admin' : role === 'CUSTOMER' ? 'menu' : 'partner'
export function requirePortalRole(identity, expectedRole) {
 const detectedRole = accountRole(identity)
 if (detectedRole !== expectedRole) {
  const labels = {ADMIN:'administrator', OWNER:'restaurant owner', DELIVERY_BOY:'delivery partner', CUSTOMER:'customer'}
  throw new Error(`This account belongs to a different panel. Use the ${labels[detectedRole]} login page.`)
 }
 return detectedRole
}
export function loginErrorMessage(error, role) {
 if (error.status === 401) {
  const message = 'Sign-in failed. Check your email and password.'
  return ['OWNER','DELIVERY_BOY'].includes(role)
   ? `${message} If you submitted an application, an administrator must approve it before you can log in. Use “Check your application status” above to check progress.`
   : message
 }
 return error.message || 'Unable to sign in. Please try again.'
}
