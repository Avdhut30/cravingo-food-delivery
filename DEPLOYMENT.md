# Render + Neon testing deployment

Use a Free Render Docker web service, root directory `food-delivery-backend`,
Dockerfile `./Dockerfile`, region Singapore, branch `main`. The separate frontend
can be a free Render Static Site: root `food-delivery-frontend`, build command
`npm ci && npm run build`, publish directory `dist`. Set the frontend build variable
`VITE_API_BASE_URL` to the backend's HTTPS origin, without `/api`.

## Backend variables

Enter these in Render, replacing placeholders privately:

```dotenv
SPRING_PROFILES_ACTIVE=prod,cloud-demo
SPRING_DATASOURCE_URL=jdbc:postgresql://YOUR_NEON_HOST/neondb?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory
SPRING_DATASOURCE_USERNAME=YOUR_NEON_ROLE
SPRING_DATASOURCE_PASSWORD=YOUR_NEON_PASSWORD
APP_BOOTSTRAP_EMAIL=YOUR_ADMIN_EMAIL
APP_BOOTSTRAP_PASSWORD=YOUR_UNIQUE_ADMIN_PASSWORD
JAVA_TOOL_OPTIONS=-Xms64m -Xmx256m
```

The administrator password must be at least 12 characters and at most 72 UTF-8
bytes. Use a new private password, not the local development password. The cloud
profile creates the four application roles and the first administrator, and seeds
the existing fictional menu. Existing administrator accounts and passwords are
preserved. Once the administrator is created, remove `APP_BOOTSTRAP_PASSWORD`
from Render; subsequent startups use the existing account. Never commit secrets.

The cloud demo profile uses console logging, avoids the optional Loki dependency,
sets a small database pool, hides health details, and uses Render's `PORT` variable
(or 8082 if absent). A manually supplied `SERVER_PORT` takes precedence and is also
supported. Use `/actuator/health` for the Render health check.

These instructions deploy a simulated testing app, not a live delivery or payment
service. The Neon database starts empty: local accounts, orders, and addresses are
not migrated. Register new customer accounts on the deployed app. Free hosting
resource limits and idle sleep apply; monitor memory during deployment.
