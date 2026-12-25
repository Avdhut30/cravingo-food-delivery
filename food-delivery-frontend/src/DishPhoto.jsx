import { specificDishPhotoTitle } from './dishPhotoCatalog'
import { paneerPhotoTitle } from './paneerPhotos'
import React, { useEffect, useState } from 'react'
import { Utensils } from 'lucide-react'

const photos = new Map()
const titles = [
  [/pithla/i, 'Pithla'], [/bhakri/i, 'Bhakri'], [/thali|family platter/i, 'Thali'], [/jeera aloo/i, 'Jeera aloo'], [/kebab/i, 'Kebab'], [/protein bowl|brown rice bowl|grilled chicken bowl/i, 'Buddha bowl'], [/chicken wrap|veg wrap/i, 'Wrap (food)'], [/egg roll|chicken roll/i, 'Kati roll'], [/corn salad/i, 'Corn salad'], [/lemon rice/i, 'Chitranna'], [/curd rice/i, 'Curd rice'], [/mutton/i, 'Mutton curry'], [/egg dosa/i, 'Dosa (food)'],
  [/sabudana/i, 'Sabudana khichri'], [/khichdi/i, 'Khichdi'], [/misal/i, 'Misal pav'], [/vada pav/i, 'Vada pav'], [/pav bhaji/i, 'Pav bhaji'], [/poha/i, 'Poha (dish)'],
  [/idli/i, 'Idli'], [/medu vada/i, 'Medu vada'], [/uttapam/i, 'Uttapam'], [/dosa/i, 'Dosa (food)'],
  [/paneer.*tikka/i, 'Paneer tikka'], [/paneer.*masala/i, 'Paneer makhani'], [/chilli paneer/i, 'Chilli paneer'], [/palak paneer/i, 'Palak paneer'], [/paneer/i, 'Paneer'],
  [/dal makhani/i, 'Dal makhani'], [/dal|lentil/i, 'Dal'], [/chole|chana/i, 'Chana masala'], [/naan/i, 'Naan'], [/raita/i, 'Raita'],
  [/chicken.*biryani/i, 'Chicken biryani'], [/biryani/i, 'Biryani'], [/pulao/i, 'Pilaf'], [/fried rice/i, 'Fried rice'], [/rice/i, 'Cooked rice'],
  [/manchurian/i, 'Manchurian (dish)'], [/chilli chicken/i, 'Chilli chicken'], [/noodle/i, 'Chow mein'], [/spring roll/i, 'Spring roll'],
  [/margherita/i, 'Pizza Margherita'], [/pizza/i, 'Pizza'], [/lasagna/i, 'Lasagne'], [/risotto/i, 'Risotto'], [/pasta|penne|alfredo/i, 'Pasta'], [/garlic bread/i, 'Garlic bread'],
  [/chicken burger/i, 'Chicken sandwich'], [/burger/i, 'Veggie burger'], [/fries/i, 'French fries'], [/onion ring/i, 'Onion ring'], [/mac and cheese/i, 'Macaroni and cheese'],
  [/quesadilla/i, 'Quesadilla'], [/nachos/i, 'Nachos'], [/burrito/i, 'Burrito'], [/taco/i, 'Taco'], [/pani puri/i, 'Panipuri'], [/sev puri/i, 'Sev puri'], [/bhel/i, 'Bhel puri'], [/dahi puri/i, 'Dahi puri'], [/tikki/i, 'Aloo tikki'],
  [/chicken tikka/i, 'Chicken tikka'], [/chicken wing/i, 'Buffalo wing'], [/chicken.*curry|chicken chettinad|chicken kolhapuri/i, 'Chicken curry'], [/salad|sprout|quinoa/i, 'Salad']
]
export const dishPhotoTitle = name => specificDishPhotoTitle(name) ?? paneerPhotoTitle(name) ?? (titles.find(([pattern]) => pattern.test(String(name || '')))?.[1] || null)
async function lookup(title) {
  if (!photos.has(title)) photos.set(title, (async () => {
    try {
      const response = await fetch(`https://en.wikipedia.org/w/api.php?action=query&format=json&origin=*&redirects=1&prop=pageimages&piprop=thumbnail&pithumbsize=640&titles=${encodeURIComponent(title)}`, { signal: AbortSignal.timeout(10000) })
      if (response.ok) {
        const data = await response.json()
        const image = Object.values(data.query?.pages || {}).find(page => page.thumbnail?.source)?.thumbnail.source
        if (image) return image
      }
      const response2 = await fetch(`https://en.wikipedia.org/api/rest_v1/page/summary/${encodeURIComponent(title)}`, { signal: AbortSignal.timeout(10000) })
      const data = response2.ok ? await response2.json() : null
      return data?.thumbnail?.source || null
    } catch { return null }
  })())
  const result = await photos.get(title)
  if (!result) photos.delete(title) // Allow retry after a temporary network failure.
  return result
}
export default function DishPhoto({ name, className = '' }) {
  const title = dishPhotoTitle(name)
  const [source, setSource] = useState(null)
  useEffect(() => {
    let active = true
    setSource(null)
    if (title) lookup(title).then(url => { if (active) setSource(url) })
    return () => { active = false }
  }, [title])
  return source ? <img className={className} src={source} alt={`${name} - representative serving`} loading="lazy" decoding="async" onError={() => setSource(null)} /> : <span className={`dish-photo-placeholder ${className}`} role="img" aria-label={`Photo unavailable for ${name}`}><Utensils size={32} /><small>{name}</small></span>
}
