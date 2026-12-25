import {test} from 'node:test'
import assert from 'node:assert/strict'
import {paneerPhotoTitle} from './paneerPhotos.js'
test('paneer photos resolve cooked sabzi names and preserve other dishes',()=>{
 for(const [name,title] of [['Paneer Butter Masala','Paneer makhani'],['Palak Paneer','Palak paneer'],['Shahi Paneer','Shahi paneer'],['Matar Paneer','Mattar paneer'],['Kadhai Paneer','Kadai paneer'],['Paneer Tikka Masala','Paneer tikka masala'],['Paneer Tikka','Paneer tikka'],['Paneer Tikka Burger','Veggie burger'],['Paneer Biryani','Biryani'],['Paneer Special','Paneer makhani']]) assert.equal(paneerPhotoTitle(name),title)
 assert.equal(paneerPhotoTitle('Dal Tadka'),undefined)
})
