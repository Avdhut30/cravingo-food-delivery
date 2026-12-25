import { test } from 'node:test'
import assert from 'node:assert/strict'
import { matchesMenuSearch, dishOrderState } from './menu.js'
test('Add reflects the dish restaurant status and explains disabled states', () => {
 const food = {available:true}
 assert.deepEqual(dishOrderState(food,{open:true}),{disabled:false,label:'Add'})
 assert.deepEqual(dishOrderState(food,{open:false}),{disabled:true,label:'Restaurant closed'})
 assert.deepEqual(dishOrderState({available:false},{open:true}),{disabled:true,label:'Sold out'})
 assert.equal(dishOrderState(food,null).disabled,true)
 assert.equal(dishOrderState(food,{open:true},true).disabled,true)
})

test('dish search accepts missing spaces, mixed case, and extra spaces', () => {
  const dish = { foodname: 'Paneer Butter Masala', description: 'Freshly prepared' }
  for (const query of ['PaneerButterMasala', 'paneer butter masala', ' PANEER  butter ', '']) {
    assert.equal(matchesMenuSearch(dish, query), true)
  }
  assert.equal(matchesMenuSearch(dish, 'burger'), false)
  assert.equal(matchesMenuSearch({}, 'paneer'), false)
})

test('pure veg classification checks the entire restaurant menu and excludes mixed kitchens', async () => {
  const { matchesRestaurantDiet, restaurantMenuItems } = await import('./menu.js')
  const foods = [{ restaurantId: 1, foodtype: 'VEG' }, { restaurant: { id: 2 }, foodtype: 'VEG' }, { restaurantId: 2, foodtype: 'NON_VEG' }]
  assert.equal(matchesRestaurantDiet(foods, 1, 'VEG'), true)
  assert.equal(matchesRestaurantDiet(foods, 2, 'VEG'), false)
  assert.equal(matchesRestaurantDiet(foods, 2, 'MIXED'), true)
  assert.equal(matchesRestaurantDiet(foods, 3, 'VEG'), false)
  assert.deepEqual(restaurantMenuItems(foods, null), [])
  assert.equal(restaurantMenuItems(foods, '2').length, 2)
})

test('vegetarian filtering rejects non-veg labels and mislabeled meat dishes', async () => {
 const { matchesDishDiet } = await import('./menu.js')
 assert.equal(matchesDishDiet({foodname:'Chicken Curry',foodtype:'VEG'}, 'VEG'), false)
 assert.equal(matchesDishDiet({foodname:'Chicken Curry',foodtype:'NON-VEG'}, 'VEG'), false)
 assert.equal(matchesDishDiet({foodname:'Kanda Poha',foodtype:' veg '}, 'VEG'), true)
 assert.equal(matchesDishDiet({foodname:'Chicken Curry',foodtype:'NON VEG'}, 'NON_VEG'), true)
})

test('search covers cuisine, restaurants and complete craving categories', () => {
 assert.equal(matchesMenuSearch({foodname:'Idli Sambar',cuisine:'South Indian'},'south indian'),true)
 assert.equal(matchesMenuSearch({foodname:'Veg Fried Rice',cuisine:'Chinese'},'chinese'),true)
 assert.equal(matchesMenuSearch({foodname:'Sprouts Salad'},'healthy'),true)
 assert.equal(matchesMenuSearch({foodname:'Bhel Puri'},'street food'),true)
 assert.equal(matchesMenuSearch({foodname:'Dal',restaurantName:'Punjab Kitchen'},'punjab'),true)
 assert.equal(matchesMenuSearch({foodname:'Chicken Burger'},'paneer'),false)
})
