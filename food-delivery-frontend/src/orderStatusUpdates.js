export const ORDER_MESSAGES = {
 PLACED: ['Order received', 'Your order has been placed. Waiting for the restaurant to confirm.'],
 CONFIRMED: ['Order confirmed', 'The restaurant has accepted your order.'],
 PREPARING: ['In the kitchen', 'Your meal is being freshly prepared.'],
 OUT_FOR_DELIVERY: ['On the way', 'Your delivery partner has picked up your order.'],
 DELIVERED: ['Delivered', 'Your order has arrived. Enjoy your meal!'],
 CANCELLED: ['Order cancelled', 'Your order has been cancelled. Check My Orders for details.']
}

// The first successful response is a baseline, not a burst of historical alerts.
export function detectOrderUpdates(previous, orders, userId) {
 if (!Array.isArray(orders)) throw new Error('Invalid order response')
 const next = new Map(previous || [])
 const updates = []
 for (const order of orders) {
  if (order.userId != null && String(order.userId) !== String(userId)) continue
  const id = order.orderId ?? order.id
  const status = order.orderStatus
  if (id == null || !ORDER_MESSAGES[status]) continue
  const key = String(id)
  if (previous && next.get(key) !== status) updates.push({orderId:id,status,title:ORDER_MESSAGES[status][0],message:ORDER_MESSAGES[status][1]})
  next.set(key,status)
 }
 return { snapshot: next, updates }
}
