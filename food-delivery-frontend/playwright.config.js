import { defineConfig } from '@playwright/test'
export default defineConfig({
 testDir:'./tests/browser', timeout:30000, fullyParallel:false, workers:1,
 use:{baseURL:'http://127.0.0.1:4174',browserName:'chromium',channel:'msedge',headless:true,trace:'retain-on-failure'},
 webServer:{command:'npm run dev -- --host 127.0.0.1 --port 4174 --strictPort',url:'http://127.0.0.1:4174',reuseExistingServer:false,timeout:30000},
})
