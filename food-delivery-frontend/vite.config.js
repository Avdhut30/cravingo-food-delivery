import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig(({mode})=>{
 const env=loadEnv(mode,process.cwd(),'')
 const proxy={
  '/backend':{
   target:env.BACKEND_PROXY_TARGET || 'http://127.0.0.1:8082',
   changeOrigin:true,
   rewrite:path=>path.replace(/^\/backend(?=\/|$)/,'') || '/',
   timeout:0,
   proxyTimeout:0
  }
 }
 return {
  plugins:[react()],
  server:{host:'0.0.0.0',port:4002,strictPort:true,proxy},
  preview:{host:'0.0.0.0',port:4002,strictPort:true,proxy}
 }
})
