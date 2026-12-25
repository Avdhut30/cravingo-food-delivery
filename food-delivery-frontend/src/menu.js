const normalize = value => String(value ?? '').toLowerCase().replace(/\s+/g, '')
export function dishOrderState(food, restaurant, loading = false) {
 if (loading) return {disabled:true,label:'Loading…'}
 if (!restaurant) return {disabled:true,label:'Unavailable'}
 if (restaurant.open === false) return {disabled:true,label:'Restaurant closed'}
 if (food.available === false) return {disabled:true,label:'Sold out'}
 return {disabled:false,label:'Add'}
}

const categoryTerms = {
 'southindian': ['dosa','idli','vada','uttapam','south indian'],
 'chinese': ['chinese','noodle','manchurian','schezwan','fried rice','chilli'],
 'healthy': ['salad','bowl','sprout','quinoa','healthy'],
 'streetfood': ['pav','chaat','puri','poha','tikki','bhel','street food']
}
export const matchesMenuSearch = (item, query) => {
 const needle = normalize(query)
 const fields = [item.foodname, item.description, item.cuisine, item.restaurantName, item.restaurant?.name].map(normalize)
 if (!needle) return true
 const terms = categoryTerms[needle]
 return terms ? terms.some(term => fields.some(field => field.includes(normalize(term)))) : fields.some(field => field.includes(needle))
}

export const restaurantMenuItems = (foods, id) => id == null ? [] : foods.filter(food => String(food.restaurantId ?? food.restaurant?.id) === String(id))
export const matchesRestaurantDiet = (foods, id, diet) => {
  if (diet === 'ALL') return true
  const menu = restaurantMenuItems(foods, id)
  return diet === 'VEG'
    ? menu.length > 0 && menu.every(isVegetarianDish)
    : menu.some(food => normalizedDiet(food.foodtype) === 'NON_VEG')
}

export const normalizedDiet = value => String(value ?? '').trim().toUpperCase().replace(/[ -]+/g, '_')
export const isVegetarianDish = food => normalizedDiet(food.foodtype) === 'VEG' && !/\b(chicken|mutton|fish|prawn|shrimp|egg|beef|pork|bacon|ham|pepperoni|salami|tuna)\b/i.test(food.foodname || '')
export const matchesDishDiet = (food, diet) => diet === 'ALL' || (diet === 'VEG' ? isVegetarianDish(food) : normalizedDiet(food.foodtype) === 'NON_VEG')
