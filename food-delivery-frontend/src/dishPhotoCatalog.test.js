import {test} from 'node:test'
import assert from 'node:assert/strict'
import {specificDishPhotoTitle} from './dishPhotoCatalog.js'
test('specific prepared dishes precede generic ingredient matches',()=>{
 for(const [name,title] of [['Crispy Chicken Burger','Chicken sandwich'],['Classic Veg Burger','Veggie burger'],['Paneer Tikka Burger','Veggie burger'],['Chicken Tikka Pizza','Chicken tikka pizza'],['Chicken Fried Rice','Chicken fried rice'],['Veg Fried Rice','Vegetable fried rice'],['Jeera Rice','Jeera rice'],['Masala Dosa','Masala dosa'],['Chicken Chettinad','Chicken Chettinad'],['Pesto Pasta','Pasta al pesto']]) assert.equal(specificDishPhotoTitle(name),title)
 assert.notEqual(specificDishPhotoTitle('Chicken Burger'),specificDishPhotoTitle('Veg Burger'))
})
