import { useEffect, useState } from 'react'
import * as api from './api'
export const ORDER_REFRESH_EVENT='cravingo:orders-changed'
export default function useOrderLiveUpdates(account) {
 const [connection,setConnection]=useState('connecting')
 const host=api.getApiHost()
 useEffect(()=>{
  if(!account?.id)return
  setConnection('connecting')
  return api.subscribeToOrders(()=>window.dispatchEvent(new Event(ORDER_REFRESH_EVENT)),setConnection)
 },[account?.id,account?.email,account?.role,host])
 return connection
}
