# Veyora — Developer Setup & Verification Guide

This guide explains how to prepare a development environment, run the application, verify the main workflows, and safely prepare changes for GitHub. It covers both the complete Docker Compose stack and a local IntelliJ IDEA + Vite workflow.

For the project overview, feature list, architecture, and technology stack, start with the repository [README](../README.md).

---

## 1. Choose a run mode

| Run mode | Use it when | What runs |
|---|---|---|
| Docker Compose | You want to start the complete application stack | MySQL, Spring Boot API, React/Nginx frontend, Prometheus, Grafana |
| Local development | You want to debug Java in IntelliJ and work with Vite | Local MySQL, Spring Boot API, Vite development server |

Do not start both modes at the same time with the default ports. They both use ports such as 8080 and 5173, and Docker Compose also exposes MySQL on 3306.

## 2. Install prerequisites

Install these tools before setup:

| Tool | Required version / purpose |
|---|---|
| JDK | Java 21 |
| Maven | Project build and backend tests |
| Node.js | 22.12.0 or newer |
| npm | Frontend dependency management |
| MySQL | MySQL 8.x for local development; Compose uses MySQL 8.4 |
| Docker Desktop | Required for Docker Compose and Testcontainers-based database tests |
| Git | Clone and version-control the source |
| IntelliJ IDEA | Recommended IDE for Java development |
| Postman | Optional; import the included API collection |

Check the installed versions:

~~~powershell
java -version
mvn -version
node -v
npm -v
git --version
docker --version
docker compose version
~~~

Docker commands are only needed for the Docker run mode and Testcontainers integration tests.

## 3. Clone and open the project

Clone the repository:

~~~powershell
git clone https://github.com/Mamoon3011/Veyora.git
cd Veyora
~~~

In IntelliJ IDEA:

1. Select **File → Open**.
2. Select the Veyora project folder containing pom.xml.
3. Set the Project SDK to JDK 21.
4. Allow IntelliJ to import the Maven project.
5. Open the Maven tool window and reload the project if dependencies or the POM have changed.

Keep the project root open in the IDE. The backend pom.xml is in this folder; the React application is inside the frontend folder.

## 4. Configure environment variables

The repository includes a root-level environment template named .env.example.

Create your local environment file:

~~~powershell
Copy-Item .env.example .env
~~~

Open .env and set values for your machine. At minimum, configure:

- MYSQL_ROOT_PASSWORD
- DB_USERNAME
- DB_PASSWORD
- JWT_SECRET
- Optional Razorpay test credentials
- Optional SMTP credentials
- A strong Grafana password if you plan to run monitoring

### Important: application and administrator database accounts

The MySQL root account is reserved for database administration. Docker Compose initializes a separate least-privilege application account using `DB_USERNAME` (defaults to `veyora_app`) and `DB_PASSWORD`, and the API connects using that account. Use the same application credentials for a direct IntelliJ run. Keep `MYSQL_ROOT_PASSWORD` separate and use it only for maintenance.

The MySQL image creates `MYSQL_USER` / `MYSQL_PASSWORD` only when it initializes an empty data directory. If you already have the `veyora_mysql_data` volume from an earlier Veyora version, adding the new variables to `.env` does not create the account retroactively. Before starting the API against that existing volume, create or update the account once:

~~~powershell
docker compose stop api web
docker compose exec mysql mysql -uroot -p
~~~

At the MySQL prompt, replace the example password with the exact value of `DB_PASSWORD` from your local `.env` file. If you changed `DB_USERNAME` from its default `veyora_app`, replace the username in all SQL statements as well:

~~~sql
CREATE USER IF NOT EXISTS 'veyora_app'@'%' IDENTIFIED BY 'replace_with_your_DB_PASSWORD';
ALTER USER 'veyora_app'@'%' IDENTIFIED BY 'replace_with_your_DB_PASSWORD';
GRANT ALL PRIVILEGES ON veyora_advanced_db.* TO 'veyora_app'@'%';
FLUSH PRIVILEGES;
~~~

Then exit MySQL and start the application services:

~~~powershell
docker compose up -d api web
~~~

The .env.example file contains placeholders. Replace them before starting the containers.

### Generate a JWT secret

The application expects JWT_SECRET to be Base64-encoded and to decode to at least 32 bytes. Generate a fresh value in PowerShell:

~~~powershell
.\scripts\generate-jwt-secret.ps1
~~~

Copy the printed value into JWT_SECRET in .env. Do not reuse a public example secret or commit the generated value.

### Optional frontend environment file

The frontend template is frontend/.env.example. For the normal local Vite workflow, VITE_API_BASE_URL should remain /api because vite.config.js proxies /api requests to http://localhost:8080.

Create the file only if you need to override the frontend setting:

~~~powershell
Copy-Item frontend/.env.example frontend/.env
~~~

Do not put private credentials in frontend environment variables. Frontend variables can become part of the browser bundle.

## 5. Option A — Run the full application with Docker Compose

Use this option when you want the API, UI, database, and monitoring services running together.

### Step 5.1 — Start the services

From the repository root, after configuring .env:

~~~powershell
docker compose up --build -d
~~~

Docker Compose starts:

- MySQL 8.4
- Spring Boot API on port 8080
- React frontend served by Nginx on port 5173
- Prometheus on port 9090
- Grafana on port 3000

### Step 5.2 — Check container status

~~~powershell
docker compose ps
~~~

Check API logs:

~~~powershell
docker compose logs -f api
~~~

Check frontend logs:

~~~powershell
docker compose logs -f web
~~~

The API container waits for the MySQL health check before starting. The frontend waits for the API health check.

### Step 5.3 — Open the application

- Frontend: http://localhost:5173
- API health: http://localhost:8080/actuator/health
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000

The application database is created by the MySQL container using the configured database name. Flyway applies the schema migrations when the backend starts.

### Step 5.4 — Stop the services

~~~powershell
docker compose down
~~~

The named volumes preserve MySQL, Prometheus, and Grafana data. Do not use docker compose down -v unless you intentionally want to delete those volumes and their data.

## 6. Option B — Run locally with IntelliJ IDEA and Vite

Use this option when you want to debug the Spring Boot backend in IntelliJ and run the frontend with Vite.

### Step 6.1 — Start local MySQL

Start your MySQL 8.x service.

The default datasource URL in application.yaml points to a local database named veyora_advanced_db and enables database creation if it does not exist. You can also create it manually:

~~~sql
CREATE DATABASE veyora_advanced_db;
~~~

Create a dedicated local application account (do not use root for the running application). Connect to MySQL as an administrator and run the following SQL, substituting the same password configured as DB_PASSWORD in `.env`:

~~~sql
CREATE DATABASE IF NOT EXISTS veyora_advanced_db;
CREATE USER IF NOT EXISTS 'veyora_app'@'localhost' IDENTIFIED BY 'replace_with_your_DB_PASSWORD';
GRANT ALL PRIVILEGES ON veyora_advanced_db.* TO 'veyora_app'@'localhost';
FLUSH PRIVILEGES;
~~~

Set `DB_USERNAME=veyora_app` and `DB_PASSWORD` in `.env` to match this account. The Spring Boot configuration imports the root `.env` file when it is present.

Use a fresh database for the first run. If you have an older database from an earlier version of the project, back it up and review its Flyway history before reusing it. Do not point a new migration setup at an unrelated or unreviewed schema.

### Step 6.2 — Run backend tests

From the repository root:

~~~powershell
mvn clean verify
~~~

This runs the Maven verification lifecycle, including the available backend tests. The MySQL integration test uses Testcontainers and needs Docker Desktop. The test is configured to skip when Docker is unavailable; use Docker when you want to run the database-backed integration scenario.

A successful Maven run ends with BUILD SUCCESS. Review the test summary rather than relying on the final build label alone.

### Step 6.3 — Start the backend

In IntelliJ, open:

~~~text
src/main/java/com/Veyora/VeyoraApplication.java
~~~

Run VeyoraApplication using JDK 21. Confirm the application starts and listens on port 8080. You can also start it from the repository root:

~~~powershell
mvn spring-boot:run
~~~

The public health endpoint is:

~~~text
http://localhost:8080/actuator/health
~~~

A healthy application should report a UP status. Other Actuator endpoints are protected by the security configuration.

### Step 6.4 — Start the frontend

Open a second terminal:

~~~powershell
cd frontend
npm ci
npm run dev
~~~

Open http://localhost:5173. Vite proxies requests beginning with /api to the backend at http://localhost:8080.

To create a production frontend build:

~~~powershell
npm run build
~~~

The generated static files are written to frontend/dist.

## 7. First-run data and account roles

### Demo catalogue data

The backend data initializer is enabled by default in the normal application configuration. On startup it creates the demo categories and catalogue products when they are missing. Existing product stock and prices are not overwritten by the initializer.

For production configuration, the application-prod.yaml profile disables demo data seeding.

### Register a customer

Register through the UI or the Postman collection. Public registration assigns the CUSTOMER role; users cannot select ADMIN through the public registration request.

### Create a local administrator account

For local development only:

1. Register a second account through the normal registration flow.
2. Open MySQL Workbench or another trusted MySQL client connected to your local Veyora database.
3. Promote that account by updating its role:

~~~sql
UPDATE users
SET role = 'ADMIN'
WHERE email = 'your-admin-email@example.com';
~~~

4. Log out and sign in again so the newly issued JWT contains the ADMIN role.
5. Use this account only for local project verification.

Never expose an ADMIN role field in public registration. Do not run this manual role update against a production database.

## 8. Verify the customer and administrator workflows

The Postman collection is stored at:

~~~text
postman/Veyora.postman_collection.json
~~~

### Import and configure Postman

1. Open Postman and import the collection JSON file.
2. Confirm the collection variable baseUrl is http://localhost:8080.
3. Register a customer and an administrator account as described above.
4. Run the customer login request. Its test script saves the returned token in the customerToken collection variable.
5. Run the administrator login request. Its test script saves the returned token in the adminToken collection variable.
6. Tokens expire. Log in again when a saved token is no longer valid.

Do not export or commit a Postman collection containing real tokens, passwords, or production credentials.

### Customer workflow

Use a customer token for customer endpoints.

1. Read the product catalogue with GET /api/products and GET /api/categories.
2. Add a product to the cart with POST /api/cart/items using an available product ID and quantity.
3. Read cart contents and total with GET /api/cart/items and GET /api/cart/total.
4. Change a cart quantity with PUT /api/cart/items/{cartItemId}.
5. Remove a cart item with DELETE /api/cart/items/{cartItemId}.
6. Add an item again and place a demo order with POST /api/orders/checkout when direct demo checkout is enabled.
7. Verify the order in GET /api/orders/my-orders and GET /api/orders/{orderId}.
8. Confirm the cart has been cleared and stock has been adjusted.

### Administrator workflow

Use an administrator token for administrative endpoints.

1. List orders using GET /api/orders/admin/all.
2. Change an order status using PATCH /api/orders/admin/{orderId}/status.
3. Use valid status transitions, for example CONFIRMED, PROCESSING, SHIPPED, and DELIVERED.
4. Verify that cancellation is restricted according to the order's current status and that eligible cancellations restore stock.

### Authorization checks

Test that a customer cannot access administrator-only routes. For example, customer requests to product creation or the administrator order list should be rejected with HTTP 403.

## 9. Optional Razorpay test-mode verification

Razorpay is disabled by default. Do not enable it until you have your own Razorpay test-mode key ID and key secret.

1. Add the test credentials to the root .env file.
2. Set RAZORPAY_ENABLED=true.
3. Restart the backend.
4. Sign in as a customer and add available products to the cart.
5. Choose the online payment option in the UI, or call POST /api/payments/create-order.
6. Complete the transaction using the provider's test mode.
7. Confirm the frontend submits the gateway order ID, payment ID, and signature to POST /api/payments/verify.
8. Confirm the backend checks the signature and retrieves payment details from Razorpay before creating the local order.

The backend also provides administrator workflows for pending reconciliation and refund-required attempts. Use these only with test transactions and review the attempt details before performing a recovery or refund operation.

The documented payment flow is based on the current payment controller and service. Do not assume webhook processing is implemented unless a webhook controller, endpoint, and event processing flow are added to the repository.

## 10. Optional email notification verification

Email notifications are disabled by default.

1. Configure a test SMTP host, port, username, password, and sender address in .env.
2. Set EMAIL_NOTIFICATIONS_ENABLED=true.
3. Restart the backend.
4. Place an order or update an order status.
5. Check the configured recipient inbox and backend logs.

The email listener processes the relevant order events after the database transaction commits. SMTP delivery failure is logged and does not roll back an already committed order.

Use app-specific SMTP credentials where supported. Never commit email passwords.

## 11. Monitoring setup

Docker Compose includes Prometheus and Grafana. The Prometheus configuration scrapes protected application metrics using a local administrator bearer token.

1. Set a strong GRAFANA_ADMIN_PASSWORD in .env.
2. Register or promote a local administrator account and sign in to obtain a current ADMIN JWT.
3. Create the local secrets directory if it does not exist:

~~~powershell
New-Item -ItemType Directory -Force monitoring/secrets
~~~

4. Save the current admin token in the file expected by Prometheus:

~~~powershell
Set-Content -NoNewline -Path monitoring/secrets/veyora-admin-token -Value 'PASTE_LOCAL_ADMIN_JWT_HERE'
~~~

5. Start or restart the Compose stack:

~~~powershell
docker compose up --build -d
~~~

6. Open Prometheus at http://localhost:9090 and Grafana at http://localhost:3000.

The JWT expires according to JWT_EXPIRATION_MINUTES. Refresh the local token file when the Prometheus scrape becomes unauthorized. The monitoring/secrets directory is for local secrets only; never commit the token file.

If you only need to develop the application, monitoring is optional.

## 12. Frontend browser tests

The Playwright configuration starts the Vite development server at 127.0.0.1:5173 for the test run.

From the frontend directory:

~~~powershell
npm ci
npx playwright install chromium
npm run test:e2e
~~~

The current browser tests cover a customer sign-in/catalogue UI journey and the availability of the registration form. The sign-in and product-list API responses are intercepted with test data in the browser test, so these smoke tests do not verify live backend authentication or database behaviour.

Use the backend Maven tests and Postman walkthrough for backend and API verification.

## 13. Continuous integration

The GitHub Actions workflow is located at:

~~~text
.github/workflows/ci.yml
~~~

It runs on pushes and pull requests targeting main. The workflow:

- Sets up Java 21 and runs Maven clean verify.
- Sets up Node.js 22.16.0 and installs frontend dependencies.
- Builds the frontend.
- Installs Chromium and runs the Playwright browser tests.

Review the Actions run in GitHub for the current result. A local build or documentation update should not be described as a successful CI run unless the workflow has actually passed.

## 14. Deployment preparation

The repository includes a Render Blueprint in render.yaml. It is a deployment template; it does not mean that the application has already been deployed.

Before using it:

- Provision a managed external MySQL database.
- Configure DB_URL, DB_USERNAME, and DB_PASSWORD in the hosting dashboard.
- Configure a strong JWT_SECRET and review JWT_EXPIRATION_MINUTES.
- Set FRONTEND_ORIGIN to the deployed frontend origin.
- Keep demo data seeding disabled.
- Keep direct demo checkout disabled.
- Leave Razorpay and email disabled until their production credentials and settings are deliberately configured.
- Verify health checks, migrations, logs, and frontend-to-backend connectivity after deployment.

Do not use a local database, test payment credentials, or development secrets for production.

## 15. Troubleshooting

| Symptom | What to check |
|---|---|
| Backend cannot connect to MySQL | Confirm MySQL is running and DB_URL, DB_USERNAME, and DB_PASSWORD are correct. |
| Docker API cannot authenticate to MySQL | Confirm `DB_USERNAME` / `DB_PASSWORD` match the application account. For an older named volume, run the one-time account setup SQL in section 4. |
| Application rejects the JWT secret | Generate a new Base64 secret and confirm it decodes to at least 32 bytes. |
| Port 8080 or 5173 is already in use | Stop the other local or Docker run mode, or deliberately change the port configuration. |
| Frontend requests fail | Confirm the backend is running and the /api Vite proxy or Docker Nginx proxy is configured for the chosen mode. |
| Login fails after promoting an administrator | Sign in again to receive a JWT containing the updated ADMIN role. |
| Payment creation returns unavailable | Confirm RAZORPAY_ENABLED=true and valid Razorpay test credentials are configured; restart the backend. |
| Testcontainers cannot start | Start Docker Desktop and wait until the Docker engine is ready. |
| Playwright cannot launch Chromium | Run npx playwright install chromium from the frontend directory. |
| Prometheus scrape is unauthorized | Refresh the local ADMIN JWT in monitoring/secrets/veyora-admin-token. |

## 16. Git safety checklist

Before committing changes:

1. Run git status and review every changed file.
2. Confirm root .env, frontend/.env, monitoring/secrets, Maven target output, node_modules, and frontend/dist are not staged.
3. Search staged changes for passwords, access tokens, private keys, and API secrets.
4. Never commit real customer data or production database exports.
5. Keep README and this guide aligned with the implementation.

Useful commands:

~~~powershell
git status
git status --ignored
git diff --stat
git diff
~~~

## Related project documentation

- [Main README](../README.md) — project overview, stack, features, and architecture.
- [Advanced Features](ADVANCED_FEATURES.md) — payment, email, testing, migration, and monitoring details.
- [Project Structure](PROJECT_STRUCTURE.md) — source layout and package responsibilities.
- [Verification Status](VERIFICATION_STATUS.md) — checks performed and items not executed in the packaging environment.
- [Brand Guidelines](BRAND_GUIDELINES.md) — visual identity and design direction.
- [Postman Collection](../postman/Veyora.postman_collection.json) — API requests for local testing.
