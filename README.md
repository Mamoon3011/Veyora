# Veyora — Advanced Full-Stack E-Commerce Application

Veyora is a Java + React e-commerce portfolio application. The backend exposes secure REST APIs built with Spring Boot and MySQL; the frontend is a responsive React application. The project includes checkout and inventory handling, optional Razorpay test-mode payment processing, post-commit email notifications, database migrations, automated tests, Docker deployment files, and Prometheus/Grafana monitoring.

> **Project status:** Full-stack portfolio MVP with advanced integration points. Build and test it locally before publishing. Razorpay, SMTP, cloud hosting, external MySQL, and monitoring credentials must be configured by the developer. No real payment key, email password, database password, or JWT secret is included.

## Brand identity: Quiet Luxury

Veyora's visual identity uses an ivory-first palette, a champagne-gold accent, a sculpted ribbon-inspired **V** monogram, and the tagline **“Designed for your everyday.”** The React interface follows a calm editorial direction: restrained typography, generous spacing, warm neutral surfaces, crisp product cards, and minimal interactions.

- Logo asset: `frontend/public/brand/veyora-monogram.svg` (transparent, scalable SVG)
- Logo component: `frontend/src/components/BrandLogo.jsx`
- Brand concept render: `docs/brand/veyora-monogram-concept.png`
- Brand guidelines: `docs/BRAND_GUIDELINES.md`
- Favicon: the same SVG monogram is registered in `frontend/index.html`

## Feature overview

### Customer experience
- Register and sign in using email/password.
- JWT bearer authentication with BCrypt password hashing.
- Browse and search the product catalogue.
- Maintain a private shopping cart: add items, view totals, update quantity, and remove items.
- Checkout from a cart; validate inventory, save an order, reduce stock, and clear the cart transactionally.
- View personal order history and order detail.
- Optional Razorpay Checkout integration: create a gateway order, verify the payment signature on the backend, verify the captured payment/amount/currency with Razorpay, then create the Veyora order.

### Administrator experience
- Manage products and categories.
- View all customer orders and move them through controlled order statuses.
- Review payment attempts requiring reconciliation and issue full refunds through Razorpay.
- CUSTOMER and ADMIN roles are enforced by Spring Security. Public registration always creates CUSTOMER accounts; promote an administrator through a trusted database operation only.

### Advanced application features
- BigDecimal monetary values in product/order/payment workflows.
- Pessimistic product-row locks during checkout to reduce overselling.
- Purchase-time product name and unit price snapshots in order items.
- Transactional order events and optional SMTP email notifications after database commit.
- Flyway versioned SQL migrations with Hibernate schema validation.
- Spring Boot Actuator health/metrics endpoints and Prometheus metrics; Grafana dashboard provisioning.
- Dockerfiles, Docker Compose, Render Blueprint, GitHub Actions CI, MySQL Testcontainers API integration tests, and Playwright browser tests.

## Technology stack

**Backend:** Java 21, Spring Boot 4.2.0, Spring MVC, Spring Data JPA, Hibernate, Spring Security, OAuth2 Resource Server JWT, Jakarta Validation, MySQL 8.4, Flyway, Razorpay Java SDK, Spring Mail, Actuator, Micrometer, Maven.

**Frontend:** React 19, JavaScript, React Router, Axios, Vite, CSS, Playwright.

**Delivery/operations:** Docker, Docker Compose, GitHub Actions, Render Blueprint, Prometheus, Grafana, Testcontainers.

## Requirements

- JDK 21
- Maven 3.9+ (or IntelliJ IDEA's Maven integration)
- MySQL 8.x, or Docker Desktop with Docker Compose
- Node.js 22.12+ and npm
- Postman (optional; a collection is included)
- Docker Desktop is required to run the Testcontainers MySQL integration test and the complete local Compose monitoring stack.

## Quick start in IntelliJ IDEA

### 1. Extract and open the project

1. Extract `Veyora.zip`.
2. In IntelliJ, choose **File → Open** and select the extracted `Veyora` folder (the folder containing `pom.xml`).
3. Set **Project SDK** to JDK 21.
4. Open the Maven tool window and select **Reload All Maven Projects**.

### 2. Configure environment variables

Copy `.env.example` to `.env` in the project root. Configure `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`. `.env` is ignored by Git; do not commit it.

Generate a 32-byte random JWT secret in Windows PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try { $rng.GetBytes($bytes); [Convert]::ToBase64String($bytes) }
finally { $rng.Dispose() }
```

Paste the resulting Base64 string into `JWT_SECRET`. The helper `scripts/generate-jwt-secret.ps1` does the same thing.

The sample JDBC URL uses a separate database named `veyora_advanced_db` and asks MySQL to create it if permitted. Otherwise create it manually:

```sql
CREATE DATABASE veyora_advanced_db;
```

The migration-based schema is intended for a clean database. If you point the project at an older Veyora database, take a backup first and verify that its existing tables match the current entities before enabling Flyway; do not run destructive schema changes against valuable data.

### 3. Run the backend

Run `src/main/java/com/Veyora/VeyoraApplication.java` from IntelliJ, or from a terminal:

```bash
mvn clean verify
mvn spring-boot:run
```

The API listens at `http://localhost:8080` by default. A health check is available at `GET http://localhost:8080/actuator/health` and `GET http://localhost:8080/api/health`.

Flyway applies `src/main/resources/db/migration` and Hibernate runs with `ddl-auto=validate`. Set `SEED_DEMO_DATA=false` to disable sample product seeding. When enabled, the initializer adds an Electronics category and three sample products to an empty catalogue.

### 4. Run the React frontend

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to the backend at `http://localhost:8080`. To create a production bundle:

```bash
npm run build
```

### 5. Run tests

Backend unit and MySQL integration tests:

```bash
mvn clean verify
```

The API integration test uses Testcontainers and a disposable MySQL 8.4 container. If Docker is not available, Testcontainers marks that integration test as skipped; the unit tests still run. CI runs with Docker available.

Frontend production build and browser tests:

```bash
cd frontend
npm install
npm run build
npx playwright install chromium
npm run test:e2e
```

## Optional integrations

### Razorpay test mode

Razorpay is disabled by default so the project can start without gateway credentials. For local learning, `.env.example` enables the clearly labelled unpaid demo checkout (`ALLOW_DIRECT_CHECKOUT=true`). The default application configuration and production profile disable direct checkout unless the local developer explicitly opts in. Production deployment must set `ALLOW_DIRECT_CHECKOUT=false`. To enable Razorpay, create test keys in your Razorpay Dashboard and set the following in `.env`:

```dotenv
RAZORPAY_ENABLED=true
RAZORPAY_KEY_ID=rzp_test_your_key_id
RAZORPAY_KEY_SECRET=your_server_side_test_secret
```

Restart the backend. The React cart page then opens Razorpay Checkout. The backend creates the gateway order, checks the payment signature, fetches the payment from Razorpay, confirms captured status, amount and currency, and only then creates the Veyora order. The key secret stays on the server; the frontend receives only the public key ID.

Payment API endpoints:

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/payments/create-order` | CUSTOMER | Create Razorpay order from the current cart |
| POST | `/api/payments/verify` | CUSTOMER | Verify gateway payment and place order |
| GET | `/api/payments/admin/refund-required` | ADMIN | Review captured payments requiring reconciliation |
| POST | `/api/payments/admin/{paymentAttemptId}/refund` | ADMIN | Issue a full refund for a flagged attempt |

Use **Razorpay test keys** only while developing. Payment processing is not verified by the packaging environment and requires your own Razorpay test account. A live payment flow also needs webhook handling, reconciliation monitoring, and operational review before production use.

### Email notifications

Order confirmation and order-status email events are published after a successful database commit. Delivery is disabled by default. Configure an SMTP provider/app password:

```dotenv
EMAIL_NOTIFICATIONS_ENABLED=true
MAIL_HOST=smtp.example.com
MAIL_PORT=587
MAIL_USERNAME=your_smtp_username
MAIL_PASSWORD=your_smtp_app_password
MAIL_FROM=no-reply@your-domain.example
MAIL_SMTP_AUTH=true
MAIL_STARTTLS=true
```

A mail failure is logged and does not roll back an order that has already committed. Do not use a personal mailbox password; use an SMTP app password or provider credential.

## API overview

All protected requests use:

```http
Authorization: Bearer <JWT_TOKEN>
```

### Authentication

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public; always creates CUSTOMER |
| POST | `/api/auth/login` | Public; returns JWT |

### Products and categories

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/products`, `/api/products/{id}` | CUSTOMER, ADMIN |
| POST/PUT/DELETE | `/api/products` and `/api/products/{id}` | ADMIN |
| GET | `/api/categories`, `/api/categories/{id}` | CUSTOMER, ADMIN |
| POST/PUT/DELETE | `/api/categories` and `/api/categories/{id}` | ADMIN |

### Cart (CUSTOMER)

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/cart/items?productId=1&quantity=2` | Add an item |
| GET | `/api/cart/items` | View the current user's cart |
| GET | `/api/cart/total` | Calculate item count and total |
| PUT | `/api/cart/items/{cartItemId}?quantity=3` | Change quantity |
| DELETE | `/api/cart/items/{cartItemId}` | Remove item |

### Orders

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/orders/checkout` | CUSTOMER | Place order from cart (non-payment/demo path) |
| GET | `/api/orders/my-orders` | CUSTOMER | View own order history |
| GET | `/api/orders/{orderId}` | CUSTOMER | View own order |
| GET | `/api/orders/admin/all` | ADMIN | View all customer orders |
| PATCH | `/api/orders/admin/{orderId}/status` | ADMIN | Update order status |

Order status transitions are restricted:

- `PLACED` → `CONFIRMED` or `CANCELLED`
- `CONFIRMED` → `PROCESSING` or `CANCELLED`
- `PROCESSING` → `SHIPPED` or `CANCELLED`
- `SHIPPED` → `DELIVERED`
- `DELIVERED` and `CANCELLED` are final

Cancelling an unshipped order restores its stock. Shipped orders cannot be cancelled in this workflow.

### Health and observability

- `GET /api/health` — simple application health response.
- `GET /actuator/health` — Actuator health.
- `GET /actuator/metrics` — Micrometer metrics (ADMIN JWT required).
- `GET /actuator/prometheus` — Prometheus scrape endpoint (ADMIN JWT required).

The Prometheus configuration reads a token from `monitoring/secrets/veyora-admin-token`. Create that file locally with an ADMIN access token. The file is ignored by Git. JWTs expire; refresh the file when the monitoring token expires.

## Database migrations

Flyway migration files are in `src/main/resources/db/migration`:

- `V1__initial_veyora_schema.sql` — users, categories, products, carts, cart items, orders and order items.
- `V2__payment_attempts.sql` — payment-attempt reconciliation records.
- `V3__performance_indexes.sql` — indexes for order history, cart access, categories and payment review.

`spring.jpa.hibernate.ddl-auto=validate` ensures entity/schema consistency instead of silently changing production tables. Back up a database before applying migrations. For an existing non-empty schema without Flyway history, the default configuration deliberately fails rather than silently baselining an unknown schema. Back up the database and create a reviewed migration/baseline plan before importing existing data.

## Docker Compose: application + monitoring

1. Copy `.env.example` to `.env` and configure DB, JWT and Grafana values.
2. Create `monitoring/secrets/veyora-admin-token` with a fresh ADMIN token (the file is ignored by Git).
3. From the project root, run:

```bash
docker compose up --build -d
```

Open:

- React + Nginx: `http://localhost:5173`
- Spring Boot API: `http://localhost:8080`
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`

Grafana's default dashboard is provisioned from `monitoring/grafana/dashboards`. Change `GRAFANA_ADMIN_PASSWORD` before sharing the environment. For production, restrict access to Grafana/Prometheus and keep metrics behind a private network or authenticated access.

## Cloud deployment (Render template)

`render.yaml` defines a Docker backend web service and a static React frontend. The backend expects an externally hosted MySQL database; Render's Blueprint does not create a managed MySQL service here. Supply `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` from a MySQL provider. Set `FRONTEND_ORIGIN` to the deployed frontend URL and add Razorpay/SMTP credentials only in the host's secret environment settings. The Render manifest leaves Razorpay and email disabled until configured.

Cloud deployment is **prepared but not executed** by this ZIP. You still need to create the hosting account, supply a reachable MySQL service, configure secrets, and deploy.

## GitHub and portfolio safety checklist

- Run `mvn clean verify`, `npm run build`, and `npm run test:e2e` locally.
- Check `git status --ignored`; `.env`, `frontend/.env`, local monitoring tokens, `node_modules`, `target`, and build output must not be committed.
- Never commit passwords, JWT secrets/tokens, Razorpay secrets, SMTP passwords, database dumps, or screenshots containing private data.
- Keep demo/test accounts and credentials out of public screenshots.
- Describe payment as Razorpay test-mode integration unless you have tested it with your own account; describe cloud deployment as configured only after an actual deploy.

```bash
git init
git add .
git status
git commit -m "Build Veyora advanced full-stack e-commerce application"
git branch -M main
git remote add origin https://github.com/<your-username>/Veyora.git
git push -u origin main
```

## Project limitations

Veyora is an advanced learning/portfolio MVP, not a production-certified commerce platform. Before real customers or live payments: add Razorpay webhook handling and idempotent reconciliation, audit logging, rate limiting, secrets management, backups, shipping integration, security review, load tests, and operational alerts. External SMTP, Razorpay and cloud accounts require your own credentials.
