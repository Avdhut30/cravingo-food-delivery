import {test} from 'node:test'
import assert from 'node:assert/strict'
import {readFileSync,readdirSync} from 'node:fs'
import {parse} from '@babel/parser'

test('every rendered button has a click handler or belongs to a handled submit form',()=>{
 const missing=[];let count=0
 for(const file of readdirSync(new URL('.',import.meta.url)).filter(name=>name.endsWith('.jsx'))){
  const source=readFileSync(new URL(file,import.meta.url),'utf8')
  const ast=parse(source,{sourceType:'module',plugins:['jsx']})
  function walk(node,parents=[]){
   if(!node||typeof node!=='object')return
   if(node.type==='JSXElement'&&node.openingElement.name.name==='button'){
    count++
    const attributes=node.openingElement.attributes
    const click=attributes.some(a=>a.name?.name==='onClick')
    const type=attributes.find(a=>a.name?.name==='type')?.value?.value
    const form=parents.findLast(p=>p.type==='JSXElement'&&p.openingElement.name.name==='form')
    const submit=form&&type!=='button'&&form.openingElement.attributes.some(a=>a.name?.name==='onSubmit')
    if(!click&&!submit)missing.push(`${file}:${node.loc.start.line}`)
   }
   for(const [key,value]of Object.entries(node)){if(key==='loc')continue;if(Array.isArray(value))value.forEach(child=>walk(child,[...parents,node]));else if(value&&typeof value==='object')walk(value,[...parents,node])}
  }
  walk(ast)
 }
 assert.ok(count>100,'The audit should cover all application panels')
 assert.deepEqual(missing,[],'Buttons without an action: '+missing.join(', '))
})
