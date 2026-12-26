# Local workflow verification

Verified on 26 December 2026.

The user also confirmed that the app works on their physical phone after the
automated verification. This confirms their manual phone check, not a separate
measurement of GPS accuracy or a real payment transaction.

| Check | Result |
| --- | --- |
| Backend Maven test suite | 30 passed, no failures or skipped tests |
| Frontend Node unit checks | 35 passed |
| Frontend production build | Passed |
| Edge Playwright browser suite | 43 passed |
| Live PostgreSQL COD order through the frontend proxy | Order 13 reached DELIVERED; customer endpoint confirmed final status |

The live run created a customer, submitted owner and delivery-partner applications,
approved both as administrator, created a dish, opened the restaurant, saved a
customer address, added a cart item, placed a COD order, confirmed and prepared it,
assigned the delivery partner, and advanced pickup and delivery. The test restaurant
was closed afterward. Clearly named smoke accounts and demo records remain in the
local database; no existing records were deleted.

Browser checks cover customer checkout at 360, 390, and 430 pixels, administrator
forms and tables, both partner panels, address dialogs, simulated GPS permissions
and retries, cancellation errors, approvals, delivery assignment, notifications,
and SSE refreshes. Browser tests mock API responses; the separate live API run used
the running backend and PostgreSQL through `/backend` on port 4002.

Physical phone GPS accuracy and a real payment gateway were not verified. Payments
and delivery use the project's demo behavior. This is local verification, not a
production deployment certification.

## Repeat automated checks on Windows

From the project root:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ./start-backend.ps1 -TestOnly
```

From `food-delivery-frontend`:

```powershell
node --test src/*.test.js
npm.cmd run build
npm.cmd run test:browser
```

The browser suite requires installed Microsoft Edge and a free port 4174. Backend
tests use isolated H2 databases. The local app runs at http://localhost:4002 with
the backend on port 8082 and PostgreSQL on port 5002.
