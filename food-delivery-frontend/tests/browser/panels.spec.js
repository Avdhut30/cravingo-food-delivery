import { test, expect } from '@playwright/test'

async function fixture(page,role='CUSTOMER',options={}) {
 const user={id:1,name:'Test Person',email:'test@example.test',mobile:'9123456789',role,addresses:[]}
 const restaurant={id:107,name:'Test Kitchen',phone:'9876543210',email:user.email,open:true,description:'Local food'}
 const food={foodid:825,foodname:'Masala Bhendi',foodtype:'VEG',description:'Fresh okra curry',cuisine:'Indian',price:150,available:true,restaurantId:107}
 const state={user,restaurant,food,cart:{cartId:10,restaurantId:107,items:[],totalAmount:0},orders:[],requests:[],...options}
 state.users=role==='ADMIN'?[user,{id:2,name:'Other Customer',email:'other@example.test',role:'CUSTOMER',addresses:[]}]:[user]
 await page.route('**/*',async route => {
  const url=new URL(route.request().url()), path=url.pathname.replace(/^\/backend(?=\/|$)/,'') || '/', method=route.request().method()
  if(url.hostname !== 'localhost' && url.hostname !== '127.0.0.1') return route.abort()
  if(url.port==='4174' && !url.pathname.startsWith('/backend/')) return route.continue()
  const request=route.request();state.requests.push({path,method,body:request.postDataJSON()})
  const reply=(body,status=200)=>route.fulfill({status,contentType:'application/json',body:JSON.stringify(body)})
  if(path==='/actuator/health')return reply({status:'UP'})
  if(path==='/api/auth/me')return reply({username:user.email,authorities:[{authority:`ROLE_${role}`}]})
  if(path==='/api/roles')return reply(['CUSTOMER','ADMIN','OWNER','DELIVERY_BOY'].map((roleName,id)=>({id:id+1,roleId:id+1,roleName})))
  if(path==='/api/users'&&method==='POST'){state.users.push({...request.postDataJSON(),id:3,role:'CUSTOMER',addresses:[]});return reply('Created',201)}
  if(path==='/api/users')return reply(state.users)
  if(path==='/api/users/1')return reply(user)
  if(path==='/api/users/2')return reply(state.users[1])
  if(path==='/api/users/3')return reply(state.users.find(u=>u.id===3))
  if(path==='/api/user-address'&&method==='POST'){const target=state.users.find(u=>u.id===request.postDataJSON().userId);target.addresses.push({...request.postDataJSON(),id:20});return reply('Saved',201)}
  if(path==='/api/restaurants/107'&&method==='DELETE')return reply('Restaurant has active orders',409)
  if(path==='/api/restaurants')return reply([restaurant])
  if(path==='/api/restaurant-addresses')return reply([{id:30,restaurantId:107,shopNo:7,street:'Main Street',area:'Central',city:'Pune',state:'Maharashtra',pincode:'411001',latitude:18.52,longitude:73.85}])
  if(path==='/api/restaurant-addresses/30'&&method==='PUT')return reply({...request.postDataJSON(),id:30})
  if(path==='/food/all')return reply([food])
  if(path==='/api/cart'&&method==='POST')return reply('Created',201)
  if(path==='/api/cart/1')return reply(state.cart)
  if(path==='/api/cart/items'&&method==='POST'){
   const item=state.cart.items[0]
   if(item){item.quantity++;item.subtotal=item.quantity*150}else state.cart.items.push({cartItemId:11,foodItemId:825,foodName:food.foodname,quantity:1,unitPrice:150,subtotal:150})
   state.cart.totalAmount=state.cart.items.reduce((sum,item)=>sum+item.subtotal,0);return reply('Added',201)
  }
  if(path==='/api/cart/items/11'&&method==='DELETE'){state.cart.items=[];state.cart.totalAmount=0;return reply('Removed')}
  if(path==='/api/cart/items/11/quantity'){state.cart.items[0].quantity=Number(url.searchParams.get('quantity'));state.cart.items[0].subtotal=state.cart.items[0].quantity*150;state.cart.totalAmount=state.cart.items[0].subtotal;return reply({})}
  if(path==='/api/prices/delivery-fee' && state.demoDelivery)return reply({demo:true,distance:null,deliveryFee:state.cart.totalAmount>=500?0:30})
  if(path==='/api/prices/delivery-fee' && state.outsideRadius)return reply({message:'Address is outside the delivery radius',code:'OUTSIDE_DELIVERY_RADIUS',distance:42,maxRadius:15},400)
  if(path==='/api/prices/delivery-fee')return state.quoteFailure ? reply('Delivery service temporarily unavailable',503) : reply({deliveryFee:30,distance:2})
  if(path==='/api/orders'&&method==='POST'){
   const order={orderId:40,userId:1,restaurantId:107,items:[{itemName:food.foodname,quantity:1,totalPrice:150}],orderStatus:'PLACED',paymentStatus:'PENDING',paymentMethod:request.postDataJSON().paymentMethod,totalAmount:180}
   state.orders.push(order);state.cart={cartId:10,restaurantId:107,items:[],totalAmount:0};return reply(order,201)
  }
  if(path==='/api/orders')return state.orderFailure ? reply('Temporarily unavailable',503) : reply(state.orders)
  if(path==='/api/orders/40'&&method==='DELETE')return state.cancelFailure ? reply('Order can no longer be cancelled',400) : (state.orders[0].orderStatus='CANCELLED',reply('Cancelled'))
  if(path==='/api/orders/40/tracking')return reply({})
  if(path==='/api/payments'&&method==='POST')return reply({id:50,paymentMethod:'COD',paymentStatus:'PENDING'},201)
  if(path==='/api/payments/demo'){state.orders[0].paymentStatus='PAID';return reply({status:'PAID'})}
  if(path==='/api/payments')return reply([])
  if(path==='/api/feedback'&&method==='POST')return reply({id:60,...request.postDataJSON()},201)
  if(path==='/api/feedback'||path==='/delieverypricing')return reply([])
  if(path==='/api/admin/onboarding/applications'&&method==='GET')return reply([{id:'application-1',name:'New Partner',email:'new@example.test',mobile:'9000000000',role:'DELIVERY_BOY',status:'PENDING',city:'Pune',vehicleType:'SCOOTER',vehicleNumber:'MH12AB1234',createdAt:new Date().toISOString()}])
  if(path.endsWith('/decision'))return reply({status:request.postDataJSON().status})
  if(path==='/api/owner/menu'&&method==='GET')return reply({restaurantId:107,restaurantName:restaurant.name,open:restaurant.open,items:[food]})
  if(path==='/api/owner/menu'&&method==='POST')return reply({...request.postDataJSON(),foodid:826},201)
  if(path==='/api/owner/menu/825'&&method==='PUT'){Object.assign(food,request.postDataJSON());return reply(food)}
  if(path==='/api/owner/menu/status'){restaurant.open=request.postDataJSON().open;return reply({open:restaurant.open})}
  if(path.endsWith('/delivery-partners'))return reply([{id:7,name:'Test Driver',vehicleType:'SCOOTER'}])
  if(path.endsWith('/assignment'))return reply({partnerId:7,partnerName:'Test Driver'})
  if(path==='/api/owner/panel'||path==='/api/delivery/panel')return reply({linked:true,orders:state.partnerOrders || [{id:40,status:state.partnerStatus|| (role==='OWNER'?'PLACED':'PREPARING'),restaurant:restaurant.name,total:180}]})
  if(path.includes('/panel/orders/40')){state.partnerStatus=url.searchParams.get('status');return reply({})}
  if(path==='/api/delivery/location')return reply({})
  return reply([])
 })
 await page.goto(`/#/${{CUSTOMER:'customer',ADMIN:'admin',OWNER:'owner',DELIVERY_BOY:'delivery'}[role]}/login`)
 await page.getByLabel('Email address',{exact:true}).fill(user.email)
 await page.getByLabel('Password',{exact:true}).fill('TestPassword123!')
 await page.getByRole('button',{name:'Log in',exact:true}).last().click()
 await expect(page.getByRole('button',{name:'Account',exact:false})).toBeVisible()
 return state
}
async function openCart(page){
 await page.evaluate(() => { window.location.hash='/restaurants/107' })
 await page.getByRole('button',{name:'Add',exact:true}).click()
 await page.getByRole('button',{name:/^Cart/}).click()
}
async function fillAddress(page){
 const dialog=page.getByRole('dialog',{name:'Add delivery address'})
 await dialog.getByRole('button',{name:'Enter coordinates manually',exact:true}).click()
 for(const [name,value]of [['Flat / house number','402'],['Building / society','Heights'],['Street','Main Road'],['Area','Central'],['City','Pune'],['State','Maharashtra'],['Pincode','411001'],['Latitude','18.52'],['Longitude','73.85']])await dialog.getByLabel(name,{exact:true}).fill(value)
 await dialog.getByRole('button',{name:'Save delivery address',exact:true}).click()
 await expect(dialog).not.toBeVisible()
}

test('cart Add New opens an interactive address form above drawer and saves selection',async({page})=>{
 const state=await fixture(page);await openCart(page)
 await page.getByRole('button',{name:'+ Add New',exact:true}).click()
 await fillAddress(page)
 expect(state.user.addresses).toHaveLength(1)
 await expect(page.getByRole('button',{name:/Place Order/})).toBeEnabled()
})
test('checkout with no address offers a working address action and Escape restores cart',async({page})=>{
 await fixture(page);await openCart(page)
 await page.getByRole('button',{name:'Add delivery address to continue'}).click()
 await expect(page.getByRole('dialog',{name:'Add delivery address'})).toBeVisible()
 await page.keyboard.press('Escape')
 await expect(page.getByRole('dialog',{name:'Add delivery address'})).not.toBeVisible()
 await expect(page.getByRole('heading',{name:'Your Cart'})).toBeVisible()
})
for(const method of ['Cash on delivery','UPI','Debit card','Credit card','Netbanking'])test(`customer checkout works with ${method}`,async({page})=>{
 const state=await fixture(page);await openCart(page)
 await page.getByRole('button',{name:'+ Add New',exact:true}).click();await fillAddress(page)
 await page.getByRole('button',{name:method,exact:true}).click()
 await page.getByRole('button',{name:/Place Order/}).click()
 if(method!=='Cash on delivery'){
  const gateway=page.getByRole('dialog',{name:'Demo payment gateway'})
  await expect(gateway).toBeVisible()
  if(method.includes('card'))await gateway.getByRole('button',{name:'Fill successful test card'}).click()
  await gateway.getByRole('button',{name:'Confirm demo payment'}).click()
 }
 await expect(page.getByText('Order #40',{exact:true})).toBeVisible()
 expect(state.orders).toHaveLength(1)
 await expect(page.getByRole('button',{name:'Retry demo payment'})).toHaveCount(0)
 await expect(page.getByText(/Simulate Status/)).toHaveCount(0)
})
test('quote failure can be retried without closing cart',async({page})=>{
 const state=await fixture(page,'CUSTOMER',{quoteFailure:true});await openCart(page)
 await page.getByRole('button',{name:'+ Add New',exact:true}).click();await fillAddress(page)
 await expect(page.getByRole('button',{name:'Retry delivery quote'})).toBeVisible()
 state.quoteFailure=false
 await page.getByRole('button',{name:'Retry delivery quote'}).click()
 await expect(page.getByRole('button',{name:'Retry delivery quote'})).toHaveCount(0)
})
test('failed cancellation displays backend error and does not announce success',async({page})=>{
 const state=await fixture(page,'CUSTOMER',{cancelFailure:true});state.orders.push({orderId:40,restaurantId:107,paymentMethod:'COD',paymentStatus:'PENDING',orderStatus:'PLACED',items:[],totalAmount:180})
 await page.getByRole('button',{name:'My Orders'}).click();await page.getByRole('button',{name:'Refresh Orders'}).click()
 page.on('dialog',dialog=>dialog.accept())
 await page.getByRole('button',{name:'Cancel Order',exact:true}).click()
 await expect(page.getByText('Order can no longer be cancelled',{exact:true})).toBeVisible()
 await expect(page.getByText('Order #40 cancelled!',{exact:true})).toHaveCount(0)
})
test('customer navigation, theme, dish favorite, search and cart removal respond',async({page})=>{
 await fixture(page)
 await page.getByRole('button',{name:/Switch to .* mode/}).click()
 await page.evaluate(() => { window.location.hash='/restaurants/107' })
 await page.getByRole('button',{name:'Save Masala Bhendi'}).click()
 await expect(page.getByRole('button',{name:'Unsave Masala Bhendi'})).toBeVisible()
 await page.getByRole('button',{name:'Add',exact:true}).click()
 await page.getByRole('button',{name:/^Cart/}).click()
 await page.getByRole('button',{name:'Remove',exact:true}).click()
 await expect(page.getByText('Your cart is empty',{exact:true})).toBeVisible()
})
test('admin tabs respond and failed deletion reports an error',async({page})=>{
 await fixture(page,'ADMIN')
 for(const name of ['Menu & Food Items','Users & User Addresses','Security Roles','Delivery Pricing Rules','Payments & Stripe Ledger','Partner Applications','Restaurants & Addresses']){
  await page.getByRole('button',{name:new RegExp(name.replace(/[.*+?^${}()|[\]\\]/g,'\\$&'))}).click()
 }
 page.on('dialog',dialog=>dialog.accept())
 await page.getByRole('button',{name:'Delete',exact:true}).first().click()
 await expect(page.getByText('Restaurant has active orders',{exact:true})).toBeVisible()
 await expect(page.getByText('Restaurant #107 deleted!',{exact:true})).toHaveCount(0)
})
test('admin application review opens a working confirmation dialog',async({page})=>{
 const state=await fixture(page,'ADMIN')
 await page.getByRole('button',{name:'Partner Applications'}).click()
 await page.getByRole('button',{name:'Reject',exact:true}).click()
 await page.getByLabel(/Note visible to the applicant/).fill('Verify your vehicle details')
 await page.getByRole('button',{name:'Confirm decision'}).click()
 expect(state.requests.some(request=>request.path.endsWith('/decision')&&request.body.status==='REJECTED')).toBeTruthy()
})
test('owner menu edit, save, open-close and order controls respond',async({page})=>{
 const state=await fixture(page,'OWNER')
 await page.getByRole('button',{name:'Manage menu',exact:true}).click()
 await page.getByRole('button',{name:'Edit Masala Bhendi',exact:true}).click()
 await page.getByLabel('Price (INR)').fill('175.50')
 await page.getByRole('button',{name:'Save changes',exact:true}).click()
 await expect(page.getByText('Dish updated.',{exact:true})).toBeVisible()
 expect(Number(state.food.price)).toBe(175.50)
 await page.getByRole('button',{name:'Close restaurant',exact:true}).click()
 await expect(page.getByRole('button',{name:'Open restaurant',exact:true})).toBeVisible()
 await page.getByRole('button',{name:'Open restaurant',exact:true}).click()
 await page.getByRole('button',{name:'Orders',exact:true}).click()
 await page.getByRole('button',{name:'Mark confirmed',exact:true}).click()
 await expect(page.getByRole('button',{name:'Mark preparing',exact:true})).toBeVisible()
})
test('delivery panel advances assigned pickups and deliveries',async({page})=>{
 const state=await fixture(page,'DELIVERY_BOY')
 await page.getByRole('button',{name:'Mark out for delivery',exact:true}).click()
 await expect(page.getByRole('button',{name:'Mark delivered',exact:true})).toBeVisible()
 await page.getByRole('button',{name:'Mark delivered',exact:true}).click()
 expect(state.partnerStatus).toBe('DELIVERED')
})
test('quantity minus decrements a multi-item line without deleting it',async({page})=>{
 const state=await fixture(page);await openCart(page)
 await page.locator('.cart-drawer .btn-close').click()
 await page.locator('.qty-btn').last().click()
 await expect(page.locator('.qty-val')).toHaveText('2')
 await page.locator('.qty-btn').first().click()
 await expect(page.locator('.qty-val')).toHaveText('1')
 expect(state.cart.items).toHaveLength(1)
})
test('admin adds an address for another user without losing admin access',async({page})=>{
 const state=await fixture(page,'ADMIN')
 await page.getByRole('button',{name:/Users & User Addresses/}).click()
 await page.getByRole('button',{name:'+ Address',exact:true}).last().click()
 await fillAddress(page)
 expect(state.user.addresses).toHaveLength(0)
 expect(state.users[1].addresses).toHaveLength(1)
 await expect(page.getByRole('button',{name:'Admin Hub',exact:true})).toBeVisible()
})
test('owner assigns a delivery partner to a confirmed order',async({page})=>{
 const state=await fixture(page,'OWNER',{partnerStatus:'CONFIRMED'})
 await page.getByLabel('Delivery partner',{exact:true}).selectOption('7')
 await page.getByRole('button',{name:'Assign delivery',exact:true}).click()
 await expect(page.getByText('Assigned to Test Driver',{exact:true})).toBeVisible()
 expect(state.requests.some(r=>r.path.endsWith('/assignment')&&r.body.partnerId===7)).toBeTruthy()
})
test('current location fills the delivery address coordinates',async({page,context})=>{
 await context.grantPermissions(['geolocation']);await context.setGeolocation({latitude:18.53,longitude:73.86})
 await fixture(page);await openCart(page)
 await page.getByRole('button',{name:'+ Add New',exact:true}).click()
 await page.getByRole('button',{name:'Use my current location',exact:true}).click()
 await page.getByRole('button',{name:'Location selected - Edit coordinates'}).click()
 await expect(page.getByLabel('Latitude',{exact:true})).toHaveValue('18.53')
 await expect(page.getByLabel('Longitude',{exact:true})).toHaveValue('73.86')
})
test('order review uses that order restaurant automatically',async({page})=>{
 const state=await fixture(page);state.orders.push({orderId:40,restaurantId:107,paymentMethod:'COD',paymentStatus:'PENDING',orderStatus:'DELIVERED',items:[],totalAmount:180})
 await page.getByRole('button',{name:'My Orders'}).click();await page.getByRole('button',{name:'Refresh Orders'}).click()
 await expect(page.getByRole('button',{name:'Cancel Order',exact:true})).toBeDisabled()
 await page.getByRole('button',{name:'Review Dish',exact:true}).click()
 await expect(page.locator('.modal-box select').first()).toHaveValue('107')
})
test('account panel opens the correct panel and sign out works',async({page})=>{
 await fixture(page,'OWNER')
 await page.getByRole('button',{name:'Account',exact:true}).click()
 const dialog=page.getByRole('dialog',{name:'Your account'})
 await dialog.getByRole('button',{name:'Open my panel'}).click()
 await expect(page.getByRole('heading',{name:'Restaurant owner panel',exact:true})).toBeVisible()
 await page.getByRole('button',{name:'Account',exact:true}).click()
 await dialog.getByRole('button',{name:'Sign out',exact:true}).click()
 await expect(page.getByRole('button',{name:'Sign in',exact:true})).toBeVisible()
})
test('admin creates a customer without changing the administrator session',async({page})=>{
 const state=await fixture(page,'ADMIN')
 await page.getByRole('button',{name:/Users & User Addresses/}).click()
 await page.getByRole('button',{name:'Add User',exact:true}).click()
 await page.getByLabel('Choose customer password').fill('NewCustomer123!')
 await page.getByPlaceholder('e.g. Rahul Sharma').fill('New Customer')
 await page.getByPlaceholder('e.g. rahul.sharma@gmail.com').fill('new-customer@example.test')
 await page.getByPlaceholder('9876543210').fill('9000000001')
 await page.getByRole('button',{name:'Create customer account',exact:true}).click()
 await expect(page.getByText('Customer created. Your administrator session is unchanged.',{exact:true})).toBeVisible()
 await expect(page.getByRole('button',{name:'Admin Hub',exact:true})).toBeVisible()
 expect(state.users.some(u=>u.email==='new-customer@example.test')).toBeTruthy()
})


test('customer notifications follow order status without replaying history or duplicating alerts',async({page})=>{
 const state=await fixture(page,'CUSTOMER',{orders:[{orderId:40,userId:1,orderStatus:'PLACED',items:[],totalAmount:180,paymentMethod:'COD'}]})
 await page.getByRole('button',{name:'Order notifications',exact:true}).click()
 const panel=page.getByRole('region',{name:'Order notifications'})
 await expect(panel.getByText('Order updates refresh automatically while this page is open.')).toBeVisible()
 await expect(panel.getByText("You're all caught up")).toBeVisible()
 for(const [status,title] of [['CONFIRMED','Order confirmed'],['PREPARING','In the kitchen'],['OUT_FOR_DELIVERY','On the way'],['DELIVERED','Delivered']]) {
  state.orders[0].orderStatus=status
  await page.evaluate(()=>window.dispatchEvent(new Event('focus')))
  await expect(panel.locator('li').first().locator('strong')).toContainText(title)
 }
 await expect(panel.locator('li')).toHaveCount(4)
 await page.screenshot({path:'../.publish/notifications-preview.png'})
 await page.evaluate(()=>window.dispatchEvent(new Event('focus')))
 await expect(panel.locator('li')).toHaveCount(4)
 await expect(page.getByRole('button',{name:'Order notifications, 4 unread',exact:true})).toBeVisible()
 await panel.getByRole('button',{name:'Mark all as read'}).click()
 await expect(page.getByRole('button',{name:'Order notifications',exact:true})).toBeVisible()
 await panel.getByRole('button',{name:'View my orders'}).click()
 await expect(page.getByRole('heading',{name:'Order History & Live Tracking'})).toBeVisible()
 await expect(page.locator('.order-status-pill').first()).toHaveText('DELIVERED')
})

test('notifications recover after a failed request and disappear on sign out',async({page})=>{
 const state=await fixture(page,'CUSTOMER',{orderFailure:true})
 await page.getByRole('button',{name:'Order notifications',exact:true}).click()
 const panel=page.getByRole('region',{name:'Order notifications'})
 await expect(panel.getByText('Updates paused. We will retry automatically.')).toBeVisible()
 state.orderFailure=false
 await page.evaluate(()=>window.dispatchEvent(new Event('focus')))
 await expect(panel.getByText('Order updates refresh automatically while this page is open.')).toBeVisible()
 state.orders.push({orderId:42,userId:1,orderStatus:'PLACED',items:[],totalAmount:150})
 await page.evaluate(()=>window.dispatchEvent(new Event('focus')))
 await expect(panel.locator('li').first().locator('strong')).toContainText('Order received')
 await page.keyboard.press('Escape')
 await expect(page.getByRole('button',{name:'Order notifications, 1 unread',exact:true})).toBeFocused()
 await page.getByRole('button',{name:'Account',exact:true}).click()
 await page.getByRole('button',{name:'Sign out',exact:true}).click()
 await expect(page.getByRole('button',{name:/Order notifications/})).toHaveCount(0)
})

test('customer notification bell is not exposed to administrators',async({page})=>{
 await fixture(page,'ADMIN')
 await expect(page.getByRole('button',{name:/Order notifications/})).toHaveCount(0)
})


test('mobile notifications refresh on the timer and fit the viewport',async({page})=>{
 await page.setViewportSize({width:390,height:844})
 const state=await fixture(page,'CUSTOMER',{orders:[{orderId:40,userId:1,orderStatus:'PLACED',items:[],totalAmount:180,paymentMethod:'COD'}]})
 await page.getByRole('button',{name:'Order notifications',exact:true}).click()
 const panel=page.getByRole('region',{name:'Order notifications'})
 await expect(panel.getByText('Order updates refresh automatically while this page is open.')).toBeVisible()
 state.orders[0].orderStatus='CONFIRMED'
 await expect(panel.locator('li').first().locator('strong')).toContainText('Order confirmed',{timeout:15000})
 const cartBounds=await page.getByRole('button',{name:'Cart',exact:true}).boundingBox()
 expect(cartBounds.x+cartBounds.width).toBeLessThanOrEqual(390)
 const bounds=await panel.boundingBox()
 expect(bounds.x).toBeGreaterThanOrEqual(0)
 expect(bounds.x+bounds.width).toBeLessThanOrEqual(390)
 await page.screenshot({path:'../.publish/notifications-mobile-preview.png'})
})


test('GPS retries a failing precise provider using the standard location provider',async({page})=>{
 await page.addInitScript(()=>Object.defineProperty(navigator,'geolocation',{configurable:true,value:{
  watchPosition(success,failure){queueMicrotask(()=>failure({code:2,message:'Precise provider unavailable'}));return 11},
  clearWatch(){},
  getCurrentPosition(success){queueMicrotask(()=>success({coords:{latitude:18.5301,longitude:73.8602,accuracy:20},timestamp:Date.now()}))}
 }}))
 await fixture(page);await openCart(page)
 await page.getByRole('button',{name:'+ Add New',exact:true}).click()
 const dialog=page.getByRole('dialog',{name:'Add delivery address'})
 await dialog.getByRole('button',{name:'Use my current location',exact:true}).click()
 await expect(dialog.getByText('Device location received',{exact:true})).toBeVisible()
 await expect(dialog.getByText('18.530100, 73.860200',{exact:true})).toBeVisible()
 await expect(dialog.getByRole('button',{name:'Stop GPS search'})).toHaveCount(0)
 await expect(dialog.getByRole('button',{name:'Save delivery address'})).toBeEnabled()
 await dialog.getByRole('button',{name:'Location selected - Edit coordinates'}).click()
 await expect(dialog.getByLabel('Latitude',{exact:true})).toHaveValue('18.5301')
})

test('GPS permission denial is actionable and retry can recover',async({page})=>{
 await page.addInitScript(()=>{
  let calls=0
  Object.defineProperty(navigator,'geolocation',{configurable:true,value:{
   watchPosition(success,failure){calls++;queueMicrotask(()=>calls===1 ? failure({code:1}) : success({coords:{latitude:18.53,longitude:73.86,accuracy:15},timestamp:Date.now()}));return calls},
   clearWatch(){}
  }})
 })
 await fixture(page);await openCart(page)
 await page.getByRole('button',{name:'+ Add New',exact:true}).click()
 const dialog=page.getByRole('dialog',{name:'Add delivery address'})
 await dialog.getByRole('button',{name:'Use my current location',exact:true}).click()
 await expect(dialog.getByRole('alert')).toContainText('Location access is blocked')
 await expect(dialog.getByRole('button',{name:'Use my current location',exact:true})).toBeEnabled()
 await dialog.getByRole('button',{name:'Use my current location',exact:true}).click()
 await expect(dialog.getByText('Device location received',{exact:true})).toBeVisible()
 await expect(dialog.getByRole('alert')).toHaveCount(0)
})

test('coarse GPS is usable immediately and a map pin overrides it without a Google key',async({page})=>{
 await page.addInitScript(()=>Object.defineProperty(navigator,'geolocation',{configurable:true,value:{
  watchPosition(success){window.testGpsSuccess=success;return 19},clearWatch(){},getCurrentPosition(){}
 }}))
 await fixture(page);await openCart(page)
 await page.route('https://tile.openstreetmap.org/**',route=>route.fulfill({contentType:'image/png',body:Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jq1kAAAAASUVORK5CYII=','base64')}))
 await page.getByRole('button',{name:'+ Add New',exact:true}).click()
 const dialog=page.getByRole('dialog',{name:'Add delivery address'})
 await dialog.getByRole('button',{name:'Use my current location',exact:true}).click()
 await expect(dialog.getByRole('button',{name:'Enter coordinates manually',exact:true})).toBeVisible()
 await page.evaluate(()=>window.testGpsSuccess({coords:{latitude:18.53,longitude:73.86,accuracy:5000},timestamp:Date.now()}))
 await expect(dialog.getByText('Device location received',{exact:true})).toBeVisible()
 await expect(dialog.getByRole('button',{name:'Stop GPS search'})).toBeVisible()
 await expect(dialog.getByRole('button',{name:'Save delivery address'})).toBeEnabled()
 await dialog.getByRole('button',{name:'Check location on map',exact:true}).click()
 const map=dialog.getByRole('region',{name:'Delivery entrance map'})
 await expect(map.locator('.leaflet-marker-icon')).toBeVisible()
 await expect(map.locator('.leaflet-overlay-pane path')).toBeVisible()
 await map.click({position:{x:180,y:110}})
 await expect(dialog.getByText('Entrance selected manually',{exact:true})).toBeVisible()
 await expect(dialog.getByRole('button',{name:'Stop GPS search'})).toHaveCount(0)
 await expect(map.locator('.leaflet-overlay-pane path')).toHaveCount(0)
 await page.evaluate(()=>window.testGpsSuccess({coords:{latitude:0,longitude:0,accuracy:1},timestamp:Date.now()}))
 await dialog.getByRole('button',{name:'Location selected - Edit coordinates'}).click()
 await expect(dialog.getByLabel('Latitude',{exact:true})).not.toHaveValue('0')
})

test('GPS with no provider response stops at the deadline and leaves map selection available',async({page})=>{
 test.setTimeout(45000)
 await page.addInitScript(()=>Object.defineProperty(navigator,'geolocation',{configurable:true,value:{watchPosition(){return 5},clearWatch(){},getCurrentPosition(){}}}))
 await fixture(page);await openCart(page)
 await page.getByRole('button',{name:'+ Add New',exact:true}).click()
 const dialog=page.getByRole('dialog',{name:'Add delivery address'})
 await dialog.getByRole('button',{name:'Use my current location',exact:true}).click()
 await expect(dialog.getByRole('alert')).toContainText('Your device could not provide a location',{timeout:20000})
 await expect(dialog.getByRole('button',{name:'Stop GPS search'})).toHaveCount(0)
 await expect(dialog.getByRole('button',{name:'Choose location on map',exact:true})).toBeEnabled()
 await expect(dialog.getByRole('button',{name:'Use my current location',exact:true})).toBeEnabled()
})


test('out of radius checkout shows real distance once and recovers after location correction',async({page})=>{
 const state=await fixture(page,'CUSTOMER',{outsideRadius:true});await openCart(page)
 await page.getByRole('button',{name:'+ Add New',exact:true}).click();await fillAddress(page)
 const notice=page.getByRole('alert').filter({hasText:'Delivery is not available for this address'})
 await expect(notice).toContainText('42 km apart')
 await expect(notice).toContainText('within 15 km')
 await expect(page.getByText('Estimated distance: 42 km (delivery limit: 15 km)',{exact:true})).toBeVisible()
 await expect(page.getByText(/Estimated Distance: ~0/)).toHaveCount(0)
 await expect(page.getByRole('button',{name:'Delivery unavailable - update location'})).toBeDisabled()
 await expect(page.locator('.toast').filter({hasText:'outside the delivery radius'})).toHaveCount(0)
 await expect(page.getByText('Awaiting delivery quote',{exact:true})).toBeVisible()
 await expect(page.getByText('FREE',{exact:true})).toHaveCount(0)
 state.outsideRadius=false
 await notice.getByRole('button',{name:'Retry delivery quote'}).click()
 await expect(notice).toHaveCount(0)
 await expect(page.getByRole('button',{name:/Place Order/})).toBeEnabled()
})

test('administrator corrects an existing dispatch pin with PUT instead of creating a duplicate',async({page})=>{
 const state=await fixture(page,'ADMIN')
 await page.getByLabel('Target Restaurant',{exact:true}).selectOption('107')
 await expect(page.getByLabel('Restaurant latitude')).toHaveValue('18.52')
 await page.getByLabel('Restaurant latitude').fill('18.4901')
 await page.getByLabel('Restaurant longitude').fill('73.8002')
 await page.getByRole('button',{name:'Save restaurant dispatch address'}).click()
 await expect(page.getByText('Restaurant dispatch address saved!',{exact:true})).toBeVisible()
 expect(state.requests.some(r=>r.path==='/api/restaurant-addresses/30'&&r.method==='PUT'&&r.body.latitude===18.4901&&r.body.longitude===73.8002)).toBeTruthy()
 expect(state.requests.some(r=>r.path==='/api/restaurant-addresses'&&r.method==='POST')).toBeFalsy()
})


test('fictional restaurant demo delivery skips the radius block and completes checkout',async({page})=>{
 const state=await fixture(page,'CUSTOMER',{demoDelivery:true,outsideRadius:true});await openCart(page)
 await page.getByRole('button',{name:'+ Add New',exact:true}).click();await fillAddress(page)
 await expect(page.getByText('These restaurants are fictional. Delivery is simulated, so you can test checkout with your saved address.',{exact:true})).toBeVisible()
 await expect(page.getByText('Demo delivery - available to your selected address',{exact:true})).toBeVisible()
 await expect(page.getByText('Demo delivery fee',{exact:true})).toBeVisible()
 await expect(page.getByText(/Estimated distance:/)).toHaveCount(0)
 await expect(page.getByRole('button',{name:'Delivery unavailable - update location'})).toHaveCount(0)
 await page.getByRole('button',{name:'Cash on delivery',exact:true}).click()
 await page.getByRole('button',{name:/Place Order/}).click()
 await expect(page.getByRole('heading',{name:'Order History & Live Tracking'})).toBeVisible()
 expect(state.orders).toHaveLength(1)
})


async function mockLiveEvents(page) {
 await page.addInitScript(()=>{
  const original=window.fetch.bind(window)
  window.fetch=(input,options)=>{
   if(String(typeof input==='string'?input:input.url).includes('/api/orders/events')) {
    return Promise.resolve(new Response(new ReadableStream({start(controller){
     const send=event=>controller.enqueue(new TextEncoder().encode(`event: ${event}\ndata: {}\n\n`))
     window.emitTestOrderEvent=()=>send('orders-changed');send('ready')
     options.signal.addEventListener('abort',()=>{try{controller.close()}catch{}})
    }}),{headers:{'Content-Type':'text/event-stream'}}))
   }
   return original(input,options)
  }
 })
}

test('SSE immediately refreshes customer order notifications',async({page})=>{
 await mockLiveEvents(page)
 const state=await fixture(page,'CUSTOMER',{orders:[{orderId:40,userId:1,orderStatus:'PLACED',items:[],totalAmount:180,paymentMethod:'COD'}]})
 await page.getByRole('button',{name:'Order notifications',exact:true}).click()
 const panel=page.getByRole('region',{name:'Order notifications'})
 await expect(panel.getByText('Live updates connected.',{exact:true})).toBeVisible()
 state.orders[0].orderStatus='CONFIRMED'
 await page.evaluate(()=>window.emitTestOrderEvent())
 await expect(panel.locator('li').first().locator('strong')).toContainText('Order confirmed')
})

for(const role of ['OWNER','DELIVERY_BOY'])test(`SSE delivers new assignments to ${role} without manual refresh`,async({page})=>{
 await mockLiveEvents(page)
 const state=await fixture(page,role,{partnerOrders:[]})
 await expect(page.getByText('Live updates connected.',{exact:true})).toBeVisible()
 await expect(page.getByText('No orders assigned yet.',{exact:true})).toBeVisible()
 state.partnerOrders.push({id:40,status:role==='OWNER'?'PLACED':'PREPARING',restaurant:'Test Kitchen',total:180})
 await page.evaluate(()=>window.emitTestOrderEvent())
 await expect(page.getByText('Order #40',{exact:true})).toBeVisible()
 await expect(page.getByRole('button',{name:role==='OWNER'?'Mark confirmed':'Mark out for delivery',exact:true})).toBeVisible()
})

test('SSE refreshes administrator order monitoring',async({page})=>{
 await mockLiveEvents(page)
 const state=await fixture(page,'ADMIN',{orders:[{orderId:40,userId:1,orderStatus:'PLACED',items:[],totalAmount:180,paymentMethod:'COD'}]})
 await page.getByRole('button',{name:'My Orders'}).click()
 await expect(page.getByText(/Live updates connected/)).toBeVisible()
 state.orders[0].orderStatus='CONFIRMED'
 await page.evaluate(()=>window.emitTestOrderEvent())
 await expect(page.locator('.order-status-pill').first()).toHaveText('CONFIRMED')
})

test('restaurant owners can reject an incoming order',async({page})=>{
 const state=await fixture(page,'OWNER')
 page.on('dialog',dialog=>dialog.accept())
 await page.getByRole('button',{name:'Reject order',exact:true}).click()
 await expect(page.getByText('CANCELLED',{exact:true})).toBeVisible()
 expect(state.partnerStatus).toBe('CANCELLED')
})


async function expectPhoneWidth(page) {
 const sizes=await page.evaluate(()=>({viewport:innerWidth,document:document.documentElement.scrollWidth,body:document.body.scrollWidth}))
 expect(sizes.document).toBeLessThanOrEqual(sizes.viewport+1)
 expect(sizes.body).toBeLessThanOrEqual(sizes.viewport+1)
 for(const selector of ['.nav-right','.main-content','.cart-drawer','.modal-box','.notification-panel']) {
  for(const node of await page.locator(selector).all()) {
   if(!await node.isVisible())continue
   const bounds=await node.boundingBox()
   expect(bounds.x,selector).toBeGreaterThanOrEqual(-1)
   expect(bounds.x+bounds.width,selector).toBeLessThanOrEqual(sizes.viewport+1)
  }
 }
}

test.describe('phone layouts',()=>{
 test.use({isMobile:true,hasTouch:true})
 for(const width of [360,390,430])test(`customer completes mobile checkout at ${width}px`,async({page})=>{
  await page.setViewportSize({width,height:844})
  const state=await fixture(page,'CUSTOMER',{demoDelivery:true})
  await page.getByRole('button',{name:'CravinGo home',exact:true}).click()
  await expect(page.getByRole('heading',{name:/Every mood/})).toBeVisible()
  await expectPhoneWidth(page)
  await openCart(page)
  await expectPhoneWidth(page)
  await page.getByRole('button',{name:'+ Add New',exact:true}).click()
  const dialog=page.getByRole('dialog',{name:'Add delivery address'})
  await expectPhoneWidth(page)
  const fontSize=await dialog.getByLabel('Flat / house number',{exact:true}).evaluate(node=>parseFloat(getComputedStyle(node).fontSize))
  expect(fontSize).toBeGreaterThanOrEqual(16)
  await fillAddress(page)
  await page.getByRole('button',{name:'Cash on delivery',exact:true}).click()
  await page.getByRole('button',{name:/Place Order/}).click()
  await expect(page.getByRole('heading',{name:'Order History & Live Tracking'})).toBeVisible()
  await expectPhoneWidth(page)
  await page.getByRole('button',{name:/Order notifications/}).click()
  await expect(page.getByRole('region',{name:'Order notifications'})).toBeVisible()
  await expectPhoneWidth(page)
  if(width===390)await page.screenshot({path:'../.publish/phone-layout-preview.png'})
  expect(state.orders).toHaveLength(1)
  expect(state.requests.length).toBeGreaterThan(0)
 })
 test('administrator phone forms and tables stay within the screen',async({page})=>{
  await page.setViewportSize({width:360,height:800})
  await fixture(page,'ADMIN')
  for(const name of ['Restaurants & Addresses','Security Roles','Delivery Pricing Rules','Users & User Addresses']) {
   await page.getByRole('button',{name:new RegExp(name)}).click()
   await expectPhoneWidth(page)
  }
 })
 for(const role of ['OWNER','DELIVERY_BOY'])test(`${role} panel works on a phone`,async({page})=>{
  await page.setViewportSize({width:360,height:800})
  await fixture(page,role)
  await expectPhoneWidth(page)
  if(role==='OWNER') {
   await page.getByRole('button',{name:'Manage menu',exact:true}).click()
   await expect(page.getByRole('button',{name:'Edit Masala Bhendi',exact:true})).toBeVisible()
   await expectPhoneWidth(page)
  } else await expect(page.getByRole('button',{name:'Mark out for delivery',exact:true})).toBeVisible()
 })
})
