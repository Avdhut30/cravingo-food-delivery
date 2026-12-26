<div align="center">

<img src="food-delivery-frontend/public/cravingo-mark.svg" alt="CravinGo logo" width="80" />

# CravinGo

### Discover. Order. Track. Enjoy.

A full-stack food delivery experience for customers, restaurant owners,
delivery partners, and administrators.

[![Live Demo](https://img.shields.io/badge/OPEN_LIVE_DEMO-Cravingo-C84318?style=for-the-badge&logo=googlechrome&logoColor=white)](https://cravingo-food-delivery.onrender.com/)
[![GitHub](https://img.shields.io/badge/SOURCE_CODE-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Avdhut30/cravingo-food-delivery)

[Explore the App](https://cravingo-food-delivery.onrender.com/) · [Local Setup](docs/LOCAL_SETUP.md) · [Deployment](DEPLOYMENT.md) · [Report an Issue](https://github.com/Avdhut30/cravingo-food-delivery/issues)

![React](https://img.shields.io/badge/React_18-20232A?style=flat-square&logo=react&logoColor=61DAFB)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.3-20232A?style=flat-square&logo=springboot&logoColor=6DB33F)
![Java](https://img.shields.io/badge/Java_17-20232A?style=flat-square&logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-20232A?style=flat-square&logo=postgresql&logoColor=4169E1)
![Docker](https://img.shields.io/badge/Docker-20232A?style=flat-square&logo=docker&logoColor=2496ED)

</div>

---

## Meet CravinGo

CravinGo brings the ordering journey together: discover a dish, choose a delivery
address, check out, and follow the order from the kitchen to delivery. Dedicated
panels give each participant the tools they need, while authenticated live updates
keep the experience connected.

Built with **React, Spring Boot, and PostgreSQL**, the project demonstrates
role-based access, partner onboarding, server-calculated delivery fees, responsive
interfaces, and automated workflow verification.

> **Live demo:** [cravingo-food-delivery.onrender.com](https://cravingo-food-delivery.onrender.com/)
>
> The frontend and backend are hosted on Render, with PostgreSQL on Neon. After
> inactivity, the free backend may take a minute or more to wake up. Please allow
> time for the menu and login requests to complete.
>
> This is a portfolio and testing application. Restaurants, delivery, and online
> payments are simulated; orders do not dispatch real couriers. Use test details
> rather than sensitive personal or payment information.

## Four panels. One connected workflow.

| Experience | What you can do |
| --- | --- |
| **Customer** | Browse and search dishes, filter vegetarian options, manage the cart, save addresses, place demo orders, and follow status updates. |
| **Restaurant owner** | Apply for access, manage menu prices and availability, open or close the restaurant, accept or reject orders, and assign delivery partners. |
| **Delivery partner** | Apply for access, view assigned pickups, and advance orders through pickup and delivery. |
| **Administrator** | Review partner applications, manage restaurants and accounts, configure delivery pricing, and oversee orders and payment records. |

## Feature highlights

- **Food discovery** — search dishes, cuisines, and restaurants with dietary and availability labels.
- **Cart and checkout** — adjust quantities, select addresses, retry delivery quotes, and place COD or simulated online-payment orders.
- **Location selection** — device geolocation, a draggable entrance pin, manual address details, and optional Google Maps integration.
- **Live order updates** — authenticated Server-Sent Events, customer notifications, reconnect handling, and polling fallback.
- **Partner onboarding** — private application references, administrator review, and linked restaurant or delivery profiles.
- **Access control** — Spring Security, BCrypt password storage, panel-specific roles, and ownership checks.
- **Mobile experience** — responsive customer checkout, administrator forms, and partner panels.

## Try the application

1. Open the **[live application](https://cravingo-food-delivery.onrender.com/)** and browse the menu.
2. Create a **customer account** to explore the cart and checkout.
3. Choose **Cash on Delivery** for the simplest demonstration, using test address details.
4. Open **My Orders** to view the order and its status.

Owner and delivery-partner applications require administrator approval. Public
administrator credentials are not provided. The cloud database is separate from
local development, so local accounts do not automatically exist online.

## The order journey

```mermaid
flowchart LR
    A[Customer places order] --> B[Owner confirms]
    B --> C[Kitchen prepares]
    C --> D[Partner picks up]
    D --> E[Order delivered]
```

Order states progress through `PLACED`, `CONFIRMED`, `PREPARING`,
`OUT_FOR_DELIVERY`, and `DELIVERED`. Cancellation is limited to eligible early
states. Owners or administrators assign delivery partners before pickup.

## Technology and architecture

| Layer | Technologies |
| --- | --- |
| Frontend | React 18, Vite 5, JavaScript, CSS, Lucide icons, Leaflet |
| Backend | Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA, Hibernate |
| Database | PostgreSQL; isolated H2 databases for backend tests |
| Live updates | Authenticated SSE with polling recovery |
| Verification | JUnit, Spring MockMvc, Node.js tests, Playwright with Microsoft Edge |
| Deployment | Docker, Render, Neon PostgreSQL |

```mermaid
flowchart LR
    U[Desktop or mobile browser] --> F[React frontend on Render]
    F -->|HTTPS REST and SSE| B[Spring Boot backend on Render]
    B -->|TLS| P[(Neon PostgreSQL)]
```

## Run locally

Install **JDK 17 or later**, **Node.js with npm**, and **Docker Desktop**. Start
Docker Desktop before launching the backend.

```bash
git clone https://github.com/Avdhut30/cravingo-food-delivery.git
cd cravingo-food-delivery
```

Start the database and backend from **Git Bash**:

```bash
bash start-backend.sh
```

In another terminal:

```bash
cd food-delivery-frontend
npm ci
npm run dev
```

Open **http://localhost:4002**. The backend runs on **8082** and PostgreSQL is
published on **5002**. The frontend development server proxies API requests
through `/backend`.

For the local administrator account, Windows startup commands, phone access,
and location troubleshooting, see the **[local setup guide](docs/LOCAL_SETUP.md)**.
Local development credentials do not apply to the hosted application.

## Verification

| Check | Latest recorded local result |
| --- | --- |
| Backend tests | **32 passed**, including cloud bootstrap checks |
| Frontend unit checks | **35 passed** |
| Browser workflow tests | **43 passed**, including mobile layouts |
| Frontend production build | **Passed** |
| PostgreSQL order workflow | **Delivered**, confirmed from the customer endpoint |
| Physical phone check | **Confirmed working by the maintainer** |

These are recorded verification results, not live CI status or a guarantee of
cloud availability. See [verification details](VERIFICATION.md).

<details>
<summary><strong>Run the checks yourself</strong></summary>

Backend, from the repository root on Windows:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ./start-backend.ps1 -TestOnly
```

Frontend, from `food-delivery-frontend`:

```powershell
node --test src/*.test.js
npm.cmd run build
npm.cmd run test:browser
```

Browser tests require Microsoft Edge and use mocked API responses. Backend tests
exercise endpoints against isolated H2 databases. Tests do not verify physical
GPS accuracy or real payment processing.

</details>

## Project structure

```text
cravingo-food-delivery/
├── food-delivery-frontend/   React interface, assets, and browser tests
├── food-delivery-backend/    Spring Boot API and backend tests
├── docs/                    Detailed local setup guide
├── docker-compose.yml      Local containers and supporting services
├── start-backend.*          Backend startup helpers
├── start-mobile.ps1         Local phone access helper
├── start-android-usb.ps1    Android USB forwarding helper
├── DEPLOYMENT.md            Render and Neon deployment guide
└── VERIFICATION.md          Recorded verification and test scope
```

## Deployment notes

The cloud demo uses `prod,cloud-demo` profiles. Initial administrator credentials
are supplied privately through environment variables; existing administrator
accounts are preserved on restart. Keep database passwords and private API keys
in hosting secrets, never frontend variables or committed files.

See **[DEPLOYMENT.md](DEPLOYMENT.md)** for build settings, the Neon JDBC connection,
and administrator initialization. The in-memory event broker supports a single
backend instance; multiple replicas need a shared event system.

## Maintainer and acknowledgements

Maintained and extended by **[Avdhut Shinde](https://github.com/Avdhut30)**.

CravinGo builds on the original
**[AIT Food Delivery B02 group project](https://github.com/AmitItProductBatch/ait-foodapp-group-B02)**.
Credit belongs to the original contributors as well as the subsequent work in
this repository. Illustrative food imagery includes generated assets; see the
[asset notes](food-delivery-frontend/public/images/README.md).

Found a bug or have an improvement in mind? **[Open an issue](https://github.com/Avdhut30/cravingo-food-delivery/issues)**
with reproduction steps and screenshots where useful. Remove passwords and
personal information before posting.

---

<div align="center">

**Your next craving starts here.**

**[Explore CravinGo →](https://cravingo-food-delivery.onrender.com/)**

</div>
