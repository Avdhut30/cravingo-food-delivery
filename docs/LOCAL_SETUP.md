# CravinGo - Food Delivery

A full-stack food delivery application built with React, Spring Boot, and PostgreSQL.
It includes customer ordering, restaurant management, delivery workflows, GPS address
selection, and an administrator dashboard.

This version is maintained by [Avdhut Shinde](https://github.com/Avdhut30) and builds
on the original [AIT Food Delivery B02 group project](https://github.com/AmitItProductBatch/ait-foodapp-group-B02).
Backend and frontend source are in their respective top-level folders.

## Start

Start Docker Desktop, then run this in Git Bash from the project root:

```bash
bash start-backend.sh
```

The script uses the Android Studio JDK when JAVA_HOME is missing, waits for the
project's PostgreSQL container, and starts Spring Boot using the local profile.
Leave that terminal open. In another terminal:

```bash
cd food-delivery-frontend
npm install
npm run dev
```

Open http://localhost:4002 and choose **Panels**, then **Administrator**.
Under **Connection settings**, set the URL to `http://localhost:8082` if needed.
Enter these local development credentials and click **Log in**:

- Username/email: `admin@foodapp.local`
- Password: `FoodApp@2026!`

Credentials remain in frontend memory and must be re-entered after refreshing.
The account and four standard roles are created only with the `local` profile.
Existing accounts are never overwritten. To customize the initial account, set
`APP_LOCAL_EMAIL` and `APP_LOCAL_PASSWORD` before its first creation.
Production has no seeded development account.

Each panel has its own login and signup pages, accessible from **Panels**:

| Panel | Login | Signup |
| --- | --- | --- |
| Customer | `/#/customer/login` | `/#/customer/signup` |
| Administrator | `/#/admin/login` | `/#/admin/signup` |
| Restaurant owner | `/#/owner/login` | `/#/owner/signup` |
| Delivery partner | `/#/delivery/login` | `/#/delivery/signup` |

Login validates that the account belongs to the selected panel. Customer signup
is public. Owners and delivery partners submit an application from their signup
page without needing administrator credentials. Save the private application
reference to check status on the same signup page. A pending application cannot
log in. The reference is saved in this browser when storage is available; no
application passwords are stored in browser storage.

Administrators review applications in **Admin Hub → Partner Applications**. They
can approve or reject pending applications, with a required reason for rejection.
Applicants can read the review note using their reference. Approval creates the
account and links it to a new restaurant with its dispatch address, or a new
active delivery profile. New restaurants start closed until their menu is ready;
owners can open them from Manage menu, or admins from Restaurants & Addresses. Rejected applicants
should contact an administrator; duplicate applications are blocked. Decisions
are final, and simultaneous reviews cannot create duplicate profiles.

Creation of additional administrators still requires an existing administrator's
authorization. Customers can add their delivery address after signing up. Restart
the backend after updating: local schema update creates the new
`onboarding_applications` table. This flow provides in-app status checking; it
does not send approval emails.

If a partner login is rejected, check the application status first. A **PENDING**
application has no login account until an administrator approves it in
**Admin Hub → Partner Applications**. Approval uses the password selected when
applying. Login email matching ignores capitalization and surrounding spaces;
passwords remain case-sensitive. Restart the backend after updating login code.

Restaurant owners can open **Restaurant panel → Manage menu** to add dishes
manually, including name, description, INR price, cuisine, vegetarian status,
and availability. **Edit** updates a dish's details or marks it sold out without
deleting it. Each owner can manage only the restaurant linked to their account;
changes use the same menu data shown to customers. Use **Open restaurant** in
Manage menu when ready to accept orders; at least one available dish is required.
Use **Close restaurant** to pause ordering. Customer Add buttons show
**Restaurant closed** or **Sold out** when ordering is unavailable.

The local profile seeds six sample Pune restaurants with 24 dishes: Gourmet
Kitchen, Deccan Dosa House, Forno Pizza Co., Wok & Bowl, Burger Yard, and Pune
Misal & More. Each has a dispatch address and its own menu, prices and dietary
labels. Restart the local backend to populate missing entries in an existing
database; existing dishes and restaurant edits are preserved. The catalog can be
browsed without signing in. Cart and checkout still require authentication.
These are sample businesses and menus for local development.

Use COD for the local checkout demonstration. Delivery fees are calculated on the
server and COD payments stay PENDING until an administrator records collection.
Order transitions are PLACED → CONFIRMED → PREPARING → OUT_FOR_DELIVERY → DELIVERED;
cancellation is allowed only from PLACED or CONFIRMED.

## Backend checks

- http://localhost:8082/ returns a public status message.
- http://localhost:8082/actuator/health reports database health without login.
- `/api/auth/me` returns the authenticated username and authorities using HTTP Basic authentication.
- Database: localhost:5002, database fooddelivery02, postgres/postgres by default.
- Registration uses email as the login name and stores BCrypt password hashes.
- Anonymous registration can create CUSTOMER accounts only; role changes require ADMIN.
- Local logging uses the console without requiring Loki.

## Verification

```bash
cd food-delivery-backend
bash mvnw test
```

Backend tests use an isolated H2 database with the local profile rather than the
production PostgreSQL database. They cover startup, status/health, valid and
invalid authentication, role IDs, CORS preflight, privileged signup rejection,
pending partner applications, approval and linked profiles, rejection notes,
duplicate decisions, and admin-only application review.

```bash
cd food-delivery-frontend
node src/api.test.js
npm run build
node src/buttonWiring.test.js
npm run test:browser
```

Frontend tests check server URL persistence, authentication, menu rules, and button
wiring. Browser tests launch headless Microsoft Edge with an isolated Vite server
on port 4174 and mocked API responses, covering cart/address dialogs, all demo
payment methods, quote retry, cancellation errors, admin tabs and approvals,
owner menu actions, delivery assignment, GPS permissions, and delivery progress.
They do not alter your live database. The backend integration suite uses H2 and
exercises real address, quantity, checkout, assignment, and delivery endpoints.
Run browser tests with Microsoft Edge installed; API and browser tests cover
different layers of the same workflows.

The cart's **Add New** address form appears above the cart drawer. Checkout without
an address opens the form instead of presenting a disabled button. Address saving
requires the full address and GPS/manual coordinates, then selects the saved
address and calculates delivery fees. Quote errors have a retry action. Cart minus
decreases quantity; the trash button removes the line. Customer order pages show
only customer actions, and cancellation is unavailable once preparation starts.
Failed admin deletes/cancellations display the actual error instead of a false
success message. Additional customer accounts and addresses can be created by an
admin without switching the admin's signed-in identity.

Owners and administrators can assign an active delivery partner after confirming
an order. The assigned delivery partner sees the order in their panel and can
advance pickup and delivery. A partner cannot receive a second active assignment.
Payment remains a demo; production gateways, email, Google Maps, and optional
external services require their own configuration.

## Precise customer delivery location

In Cart, choose Add New and Use my current location. The browser requests a fresh,
high-accuracy device location for up to 15 seconds and retains the most accurate reading.
It stops early at a reported accuracy of 30 metres or better. After 3.5 seconds
(or a temporary precise-provider error), it also tries the standard browser
location provider with fresh readings. A coarse fix is shown immediately and
can be corrected while refinement continues. This is a target,
not a guarantee; desktops and indoor devices may report much larger uncertainty.
Customers should confirm their building entrance and flat details before saving.
GPS collection stops when the address dialog closes; this does not enable ongoing
customer tracking.

Without a Google Maps key, Choose location on map opens a Leaflet/OpenStreetMap
picker with a draggable entrance pin and an accuracy circle. Map tiles load only
when the customer opens the map; no fallback request goes to an IP-geolocation
service. Map imagery needs internet access. Address fields remain manual. For
production scale, review OpenStreetMap tile usage policy or configure a suitable
map provider: https://operations.osmfoundation.org/policies/tiles/.

For Google Maps address search and optional reverse-geocoded suggestions, create `food-delivery-frontend/.env.local`:

```dotenv
VITE_GOOGLE_MAPS_API_KEY=your_browser_key
VITE_GOOGLE_MAPS_MAP_ID=your_map_id
```

Enable Maps JavaScript API and Geocoding API in the Google Cloud project with
billing configured. Restrict the browser key to your localhost/deployment HTTP
referrers and only the required APIs. Restart Vite after setting environment
variables. Without a key, device location, the OpenStreetMap entrance picker, and manual coordinates work. Suggestions are
applied only when the customer chooses Use suggested address; verify postcode,
street, house and building details. Production geolocation requires HTTPS.

Location checks: `cd food-delivery-frontend && node --test src/preciseLocation.test.js`.

## Customer order notifications

Signed-in customers have an order-notification bell in the header. The app checks
order status every 10 seconds while the page is visible and refreshes immediately
when returning to the tab. New orders and changes to confirmed, preparing,
out-for-delivery, delivered, and cancelled produce unread updates. My Orders is
updated automatically from the same authenticated response.

The first successful response establishes a quiet baseline, so signing in does not
replay old order history. The panel supports marking updates as read and opening
My Orders. Temporary connection failures retry automatically. Notifications remain
in memory for the current signed-in session and are cleared on sign-out or reload.
No email, SMS, browser push permission, or closed-browser delivery is included.
Only observed status changes are shown; changes between refreshes may be skipped.

### Troubleshooting desktop location

On Windows, Edge relies on the Windows location service. If a search fails, check
Windows Settings > Privacy & security > Location, including desktop app access,
and allow Location for this site using the icon beside the browser address.
The app cannot enable operating-system services or guarantee GPS-level precision
on a laptop. It never treats an old draft coordinate as a newly acquired fix.
Failed searches end after 15 seconds; users can retry or choose an entrance pin.
Location access requires localhost or HTTPS. Test code uses simulated readings;
a successful automated test does not verify the physical device's location.

## Delivery-area troubleshooting

Delivery eligibility uses the saved restaurant dispatch and customer address pins.
Out-of-radius responses include the computed distance and configured delivery limit.
The cart displays unavailable quotes without inventing a zero distance or free fee,
and disables order submission until a valid quote is available. A mismatched street
label does not correct a wrong coordinate automatically.

Administrators can select a restaurant under Admin Hub > Restaurants & Addresses,
check its existing dispatch coordinates, and use the entrance map to correct the
pin. Saving updates the existing address instead of creating another record. Use
the confirmed kitchen entrance coordinates; restaurant and customer pins are separate.
Restart the backend after updating the structured delivery-error handling.

## Fictional restaurant delivery mode

All restaurants in this project are demo entries. The local profile enables
`app.delivery.demo-enabled` by default, and Docker Compose passes
`DEMO_DELIVERY_ENABLED=true` by default. Demo delivery accepts a saved customer
address without applying a real-world radius to the fictional kitchen pin. It uses
the active pricing rule's base fee (default INR 30), or free delivery above the
configured threshold (default INR 500). No road/GPS distance is fabricated or used
to price a demo order. The cart labels both the delivery and its fee as simulated.
Account, cart, and address ownership checks still apply.

To test physical distance/radius behaviour, set `DEMO_DELIVERY_ENABLED=false` and
restart the backend. Other deployments default to distance-based delivery unless
demo mode is explicitly enabled. A demo checkout does not dispatch a real courier.

## Live order workflow

All four signed-in panels share one authenticated SSE connection per tab through
`GET /api/orders/events`. Order creation, acceptance/rejection, status transitions,
cancellation, and assignment publish refresh events after the database transaction
commits. Only the customer, restaurant owner, assigned/previous delivery partner,
and administrators receive the event. Events contain no order details; each panel
refetches its existing authorized endpoint. Basic credentials stay in request
headers, never URL parameters or browser storage.

Customers retain the notification bell; owners receive incoming orders and can
accept or reject them; assigned partners receive pickups; admins monitor updates.
Heartbeat, reconnect, visibility/focus refresh, and polling fallback recover missed
updates. Disconnecting/signing out aborts the stream. Deploy behind an SSE-capable
proxy with buffering disabled and a read timeout above 45 seconds. This in-memory
broker supports a single backend instance; multiple replicas need a shared event bus.

## Run on your phone

1. Connect the phone and PC to the same Wi-Fi. Start Docker Desktop and run
   `bash start-backend.sh` on the PC.
2. From the repository root in Git Bash run:
   `powershell.exe -ExecutionPolicy Bypass -File ./start-mobile.ps1`.
3. Open the network URL printed by the script on your phone (port 4002).
   Keep the PC and its terminal running. The PC IP can change after reconnecting.

The frontend routes APIs and authenticated live order streams through `/backend`.
The phone does not need direct access to port 8082. Existing custom API hosts are
still supported through Account > Connection settings. Restart Vite after changing
proxy configuration. For Docker builds use `VITE_API_BASE_URL=same-origin`.

If Windows Firewall blocks the phone, allow Node.js on your trusted Private
network. An administrator can add a rule limited to the local subnet:

```powershell
New-NetFirewallRule -DisplayName "CravinGo phone access" -Direction Inbound -Action Allow -Protocol TCP -LocalPort 4002 -Profile Private -RemoteAddress LocalSubnet
```

HTTP over a LAN IP cannot use browser GPS. Manual addresses and entrance-pin maps
remain available. For Android GPS testing over USB, enable USB debugging and
approve your PC on the phone, then run `adb reverse tcp:4002 tcp:4002` and open
`http://localhost:4002` in Chrome on the phone. Android Studio's adb is normally at
`%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`. For wireless GPS on Android
or iPhone, serve this same-origin setup behind a trusted HTTPS endpoint; simply
changing an HTTP URL to HTTPS does not install a certificate or enable TLS.

For Android USB setup with an installed Android Studio SDK, run from the project
root: `powershell.exe -ExecutionPolicy Bypass -File ./start-android-usb.ps1`.
The helper requires exactly one USB-debugging-authorized phone, verifies the app
proxy, and forwards only port 4002. It does not enable debugging or approve a PC
on the phone automatically. Open `http://localhost:4002` in Android Chrome after
it succeeds; keep USB connected and grant the website location permission.
