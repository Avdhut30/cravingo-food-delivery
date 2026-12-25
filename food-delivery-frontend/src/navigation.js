export function parseRoute(hash) {
 const path = String(hash || '').replace(/^#/, '') || '/'
 const restaurant = path.match(/^\/restaurants\/(\d+)$/)
 const portal = path.match(/^\/(customer|admin|owner|delivery)\/(login|signup)$/)
 if (portal) return {tab:`${portal[1]}-${portal[2]}`,restaurantId:null}
 if (restaurant) return { tab: 'menu', restaurantId: restaurant[1] }
 const tabs = {'/':'home','/restaurants':'menu','/orders':'orders','/reviews':'reviews','/admin':'admin','/developer':'tester','/partner':'partner'}
 return {tab:tabs[path] || 'not-found',restaurantId:null}
}
export const tabPath = tab => /^(customer|admin|owner|delivery)-(login|signup)$/.test(tab) ? '/' + tab.replace('-', '/') : ({home:'/',menu:'/restaurants',orders:'/orders',reviews:'/reviews',admin:'/admin',tester:'/developer',partner:'/partner'}[tab] || '/')
