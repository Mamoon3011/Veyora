# Veyora — Full-Stack E-Commerce Platform

<p align="center">
  <strong>A modern shopping experience built with Java, Spring Boot, React, and MySQL.</strong>
</p>

<p align="center">
  <a href="https://github.com/Mamoon3011/Veyora/actions/workflows/ci.yml"><img src="https://github.com/Mamoon3011/Veyora/actions/workflows/ci.yml/badge.svg?branch=main" alt="Veyora CI"></a>
  <img src="https://img.shields.io/badge/Java-21-orange" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen" alt="Spring Boot 4.2.0">
  <img src="https://img.shields.io/badge/React-19-blue" alt="React 19">
  <img src="https://img.shields.io/badge/Database-MySQL-blue" alt="MySQL">
</p>

Veyora is a full-stack e-commerce application built to demonstrate practical software engineering across frontend development, backend API design, relational data management, authentication, payment processing, automated testing, and application monitoring.

The platform combines a customer shopping experience with a role-restricted administration interface. The React frontend communicates with a Spring Boot REST API, MySQL stores application data, and Flyway manages database schema changes.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Application Architecture](#application-architecture)
- [Repository Structure](#repository-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Developer Setup & Verification Guide](docs/INTELLIJ_TEST_PLAN.md)
- [Application URLs](#application-urls)
- [Authentication and Authorization](#authentication-and-authorization)
- [Payment Workflow](#payment-workflow)
- [Email Notifications](#email-notifications)
- [Database Management](#database-management)
- [Testing](#testing)
- [Postman API Collection](#postman-api-collection)
- [Monitoring and Health Checks](#monitoring-and-health-checks)
- [Deployment](#deployment)
- [Troubleshooting](#troubleshooting)
- [Additional Documentation](#additional-documentation)
- [Author](#author)

## Project Overview

Veyora implements the core workflows of an online store:

- Customers can register, sign in, browse products, manage a shopping cart, place orders, and review their order history.
- Administrators can manage products, categories, inventory, and order statuses.
- Razorpay test-mode payments are available when gateway credentials are configured.
- The backend verifies payment signatures and gateway transaction details before creating a local order.
- Payment attempts are persisted to support reconciliation and administrator recovery/refund workflows.
- Optional email notifications are processed after order transactions commit.
- Docker, automated tests, CI, and monitoring configurations support local development and verification.

## Features

### Customer experience

- Customer registration and login.
- JWT-based authentication for protected application features.
- Product catalogue with category browsing, search, and filtering.
- Product detail pages with image galleries and stock availability.
- Shopping cart operations: add, update quantity, and remove items.
- Checkout with server-side cart and stock validation.
- Order history and order status tracking.
- Product ratings and customer reviews.

### Administration

- Role-restricted administrator access.
- Product and category creation, updates, and deletion.
- Inventory and stock management.
- Order listing and controlled order-status transitions.
- Payment reconciliation, recovery, and refund administration.
- Protected application health and operational metrics.

### Payment processing

- Razorpay order creation using the customer's current cart total.
- Server-side Razorpay signature verification.
- Follow-up retrieval of payment details directly from Razorpay.
- Validation of gateway order ID, captured status, currency, and amount.
- Persistent payment-attempt tracking.
- Reconciliation support for captured payments that are not linked to a local order.
- Administrator workflows for eligible payment recovery and refunds.

> **Payment configuration:** Razorpay is disabled by default. Use your own Razorpay test credentials and explicitly enable the integration for testing. This is a portfolio application, not a production payment service. Do not use live credentials without a separate security, operational, and compliance review.

### Engineering and operations

- Layered backend structure: controllers, services, repositories, entities, and DTOs.
- Spring Security with stateless JWT authentication and role-based authorization.
- BCrypt password hashing.
- Spring Data JPA and Hibernate persistence.
- Version-controlled Flyway database migrations.
- JUnit-based backend tests and MySQL integration tests with Testcontainers.
- Playwright browser end-to-end tests.
- GitHub Actions CI workflow for backend verification and frontend testing.
- Dockerfiles and Docker Compose for the API, frontend, database, and monitoring stack.
- Spring Boot Actuator, Micrometer, Prometheus, and Grafana configuration.

## Technology Stack

| Area | Technologies |
|---|---|
| Languages | Java 21, JavaScript |
| Backend | Spring Boot 4.2.0, Spring MVC, Spring Data JPA |
| API | REST APIs, JSON |
| Security | Spring Security, OAuth2 Resource Server, JWT, BCrypt |
| Frontend | React 19, React Router, Vite |
| Database | MySQL |
| ORM | Hibernate |
| Database migrations | Flyway |
| Payment gateway | Razorpay Java SDK |
| Email | Spring Boot Mail, SMTP |
| Backend testing | Spring Boot Test, JUnit, Mockito, Testcontainers |
| Frontend testing | Playwright |
| Build tools | Maven, npm |
| Containers | Docker, Docker Compose |
| Monitoring | Spring Boot Actuator, Micrometer, Prometheus, Grafana |
| API testing | Postman |

## Application Architecture

The application follows a frontend-to-backend architecture. The React client sends HTTP requests to Spring Boot REST endpoints. Controllers handle incoming requests, service classes implement business rules, repositories access MySQL through JPA/Hibernate, and DTOs define API request and response contracts.

~~~text
                       CUSTOMER / ADMIN
                              |
                              v
                     React 19 + Vite UI
                              |
                       HTTP / REST API
                              |
                              v
                  Spring Boot REST Controllers
                              |
                              v
                         Service Layer
                 /           |           \
                v            v            v
           Security      Business       Payment
             JWT           Rules        Service
                \            |            /
                 \           v           /
                      Repository Layer
                              |
                              v
                       MySQL Database
                              |
                        Flyway Migrations

       External and Supporting Integrations
       -------------------------------------
       Razorpay       Online payment processing
       SMTP           Optional order notifications
       Actuator       Health and application metrics
       Prometheus     Metrics collection
       Grafana        Monitoring dashboards
~~~

### Backend package responsibilities

| Package | Responsibility |
|---|---|
| auth | Authentication-related components |
| config | Security and application configuration |
| controller | REST endpoint definitions |
| dto | API request and response models |
| entity | JPA persistence entities |
| event | Application events used by asynchronous workflows |
| exception | Application-specific exceptions and error handling |
| notification | Email notification handling |
| repository | Database access through Spring Data |
| service | Business logic for users, products, carts, orders, and payments |

## Repository Structure

~~~text
Veyora/
├── .github/workflows/ci.yml
├── docs/
│   ├── ADVANCED_FEATURES.md
│   ├── BRAND_GUIDELINES.md
│   ├── INTELLIJ_TEST_PLAN.md
│   ├── PROJECT_STRUCTURE.md
│   ├── RESUME_DESCRIPTION.md
│   └── VERIFICATION_STATUS.md
├── frontend/
│   ├── e2e/
│   ├── public/
│   └── src/
│       ├── api/
│       ├── auth/
│       ├── components/
│       └── pages/
├── monitoring/
│   ├── grafana/
│   └── prometheus.yml
├── postman/Veyora.postman_collection.json
├── scripts/generate-jwt-secret.ps1
├── src/
│   ├── main/java/com/Veyora/
│   ├── main/resources/db/migration/
│   └── test/
├── .env.example
├── Dockerfile
├── docker-compose.yml
├── frontend/Dockerfile
└── pom.xml
~~~

## Prerequisites

Install the following before running the application:

- **Java:** JDK 21.
- **Maven:** A compatible Maven installation or the Maven runner bundled with your IDE.
- **Node.js:** Version 22.12.0 or newer.
- **npm:** Installed with Node.js.
- **MySQL:** MySQL 8.x for a local database, or use the MySQL 8.4 image supplied in Docker Compose.
- **Docker Desktop:** Required for the full Docker Compose stack and Testcontainers integration tests.
- **Git:** To clone and manage the repository.

IntelliJ IDEA is recommended for backend development, but it is not mandatory.

## Getting Started

### 1. Clone the repository

~~~bash
git clone https://github.com/Mamoon3011/Veyora.git
cd Veyora
~~~

### 2. Configure environment variables

Create a local environment file from the example.

**Windows PowerShell**

~~~powershell
Copy-Item .env.example .env
~~~

**macOS / Linux**

~~~bash
cp .env.example .env
~~~

Open the new .env file and configure the values for your environment.

| Variable | Purpose |
|---|---|
| MYSQL_ROOT_PASSWORD | MySQL administrator password used only for maintenance |
| DB_USERNAME | Least-privilege application database username (defaults to `veyora_app`) |
| DB_PASSWORD | Password for the application database user |
| MYSQL_HOST_PORT | Host port exposed for MySQL; defaults to 3306 |
| JWT_SECRET | Base64-encoded secret used to sign and verify JWTs |
| JWT_EXPIRATION_MINUTES | JWT lifetime in minutes |
| RAZORPAY_ENABLED | Set to true only when testing with Razorpay credentials |
| RAZORPAY_KEY_ID | Razorpay test key ID |
| RAZORPAY_KEY_SECRET | Razorpay test key secret |
| EMAIL_NOTIFICATIONS_ENABLED | Enables optional SMTP notifications |
| MAIL_HOST / MAIL_PORT | SMTP server connection |
| MAIL_USERNAME / MAIL_PASSWORD | SMTP account credentials |
| MAIL_FROM | Sender address used by the application |
| FRONTEND_ORIGIN | Frontend origin allowed by the backend |
| GRAFANA_ADMIN_USER / GRAFANA_ADMIN_PASSWORD | Local Grafana administrator credentials |

For Docker Compose, MySQL initializes the `DB_USERNAME` / `DB_PASSWORD` application account on a new data volume, and the API connects using that account. `MYSQL_ROOT_PASSWORD` is reserved for database administration. For an existing `veyora_mysql_data` volume created before this application account was added, create or update the account once using the SQL in the Developer Setup Guide; MySQL does not re-run first-time user initialization on an existing volume. For local IntelliJ runs, create the same application account in your local MySQL instance and use `DB_USERNAME` / `DB_PASSWORD`.

Generate a Base64 JWT secret in PowerShell:

~~~powershell
.\scripts\generate-jwt-secret.ps1
~~~

Copy the generated value into JWT_SECRET in .env. The application expects a Base64-encoded secret that decodes to at least 32 bytes. Use a unique secret for each environment.

**Security:** The .env file is for local use and must not be committed. Never publish database passwords, JWT secrets, Razorpay credentials, SMTP passwords, or administrator tokens.

### 3. Run the complete stack with Docker Compose

Docker Compose starts MySQL, the Spring Boot API, the React frontend, Prometheus, and Grafana.

~~~bash
docker compose up --build -d
~~~

Check service status:

~~~bash
docker compose ps
~~~

View application logs:

~~~bash
docker compose logs -f api
docker compose logs -f web
~~~

Stop the services:

~~~bash
docker compose down
~~~

Named Docker volumes preserve database and monitoring data. Avoid **docker compose down -v** unless you intentionally want to delete the stored volumes and their data.

### 4. Run locally without Docker Compose

This approach is useful when developing the backend in IntelliJ IDEA and running the frontend with the Vite development server.

**Step A — Start MySQL**

Start your local MySQL server and create the application database:

~~~sql
CREATE DATABASE veyora_advanced_db;
~~~

Set DB_URL, DB_USERNAME, and DB_PASSWORD in your local .env file to match your MySQL connection. Flyway applies the database migrations during application startup.

**Step B — Start the backend**

Open the repository root (the folder containing pom.xml) in IntelliJ IDEA, select JDK 21, reload the Maven project, and run the main application class:

~~~text
src/main/java/com/Veyora/VeyoraApplication.java
~~~

Alternatively, from the repository root:

~~~bash
mvn spring-boot:run
~~~

The backend listens on port 8080 by default.

**Step C — Start the frontend**

Open a second terminal:

~~~bash
cd frontend
npm ci
npm run dev
~~~

Open the Vite URL shown in the terminal, normally http://localhost:5173. The Vite development proxy forwards API requests to the backend.

To create a production frontend bundle:

~~~bash
npm run build
~~~

For detailed Windows PowerShell setup instructions, first-run account setup, API walkthroughs, optional integrations, and troubleshooting, follow the [Developer Setup & Verification Guide](docs/INTELLIJ_TEST_PLAN.md).

## Application URLs

When using the supplied Docker Compose defaults:

| Component | URL | Purpose |
|---|---|---|
| React frontend | http://localhost:5173 | Customer and administrator interface |
| Spring Boot API | http://localhost:8080 | REST API |
| Actuator health | http://localhost:8080/actuator/health | Application health |
| Prometheus | http://localhost:9090 | Metrics collection |
| Grafana | http://localhost:3000 | Monitoring dashboards |
| MySQL | localhost:3306 | Relational database |

Some Actuator endpoints require an ADMIN token. Only the health endpoints configured as public are available without authentication.

## Authentication and Authorization

The backend uses Spring Security with stateless JWT authentication.

- Registration creates a CUSTOMER account.
- Login returns a signed JWT.
- Passwords are stored using BCrypt password hashing.
- Protected API requests require a valid bearer token.
- CUSTOMER and ADMIN roles control access to application operations.
- Product management, order administration, payment administration, and protected monitoring endpoints are restricted by role.

For local administrator setup, follow the controlled procedure in [docs/INTELLIJ_TEST_PLAN.md](docs/INTELLIJ_TEST_PLAN.md). Public registration does not allow a user to choose the ADMIN role.

## Payment Workflow

Razorpay integration is optional and disabled by default.

### Customer payment sequence

1. The customer adds products to the shopping cart.
2. The frontend requests a payment order from POST /api/payments/create-order.
3. The backend recalculates the cart total and creates an order with Razorpay.
4. The backend stores a payment attempt and returns the gateway order information required by the frontend.
5. The customer completes the payment in Razorpay Checkout.
6. The frontend sends the gateway order ID, payment ID, and signature to POST /api/payments/verify.
7. The backend verifies the signature and fetches payment details from Razorpay.
8. The backend validates the gateway order ID, captured payment status, currency, and expected amount before creating the local order.
9. The payment attempt is updated with its final status and local order reference.

### Payment recovery and administration

Payment attempts are persisted so interrupted or inconsistent payment/order workflows can be reviewed. Administrator endpoints support inspection of pending reconciliation and refund-required attempts, linking eligible captured payments to an existing local order, recovery of eligible captured payments, and refunds through the configured gateway integration.

| Method | Endpoint | Access |
|---|---|---|
| POST | /api/payments/create-order | CUSTOMER |
| POST | /api/payments/verify | CUSTOMER |
| GET | /api/payments/admin/reconciliation-pending | ADMIN |
| POST | /api/payments/admin/{paymentAttemptId}/reconcile | ADMIN |
| GET | /api/payments/admin/refund-required | ADMIN |
| POST | /api/payments/admin/{paymentAttemptId}/refund | ADMIN |
| POST | /api/payments/admin/{paymentAttemptId}/recover | ADMIN |

Use Razorpay test keys for development. Live payment processing requires a separately reviewed production configuration, secure secret management, operational monitoring, and appropriate payment-provider setup.

## Email Notifications

Email notifications are optional and disabled by default.

The application publishes order-related events and processes email notifications after the associated database transaction commits. This avoids sending an order notification for a transaction that later rolls back.

To test email notifications:

1. Configure a test SMTP host, port, username, password, and sender address in .env.
2. Set EMAIL_NOTIFICATIONS_ENABLED=true.
3. Restart the backend.
4. Place an order or update an order status and check the configured recipient inbox.

Use app-specific SMTP credentials where supported. Mail delivery errors are logged and do not roll back an already committed order transaction.

## Database Management

Veyora uses MySQL with Spring Data JPA and Hibernate.

Flyway manages schema changes through versioned SQL scripts in:

~~~text
src/main/resources/db/migration/
~~~

The migration history includes the initial application schema, payment-attempt persistence, performance indexes, product-image support, and product review/gallery-image support.

Hibernate is configured with schema validation rather than automatic schema updates. This keeps database changes explicit and version-controlled.

For a fresh environment, allow Flyway to run on application startup. Do not point the application at an existing database with unrelated or unreviewed schema history.

## Testing

### Backend tests

From the repository root:

~~~bash
mvn clean verify
~~~

The backend test suite includes JUnit-based tests and a MySQL integration test using Testcontainers. Docker Desktop must be available for tests that start a MySQL container. The Testcontainers integration test is configured to skip when Docker is unavailable; run with Docker to exercise the database-backed flow.

### Frontend build

From the frontend directory:

~~~bash
npm ci
npm run build
~~~

### Browser end-to-end tests

Install the Playwright Chromium browser once:

~~~bash
npx playwright install chromium
~~~

Run browser tests:

~~~bash
npm run test:e2e
~~~

For a detailed manual verification sequence covering customer flows, admin flows, payment testing, email, and monitoring, see [docs/INTELLIJ_TEST_PLAN.md](docs/INTELLIJ_TEST_PLAN.md).

### Continuous integration

The GitHub Actions workflow at .github/workflows/ci.yml runs on pushes and pull requests targeting main. It verifies the backend with Maven, builds the frontend, installs Chromium, and runs Playwright end-to-end tests.

The CI badge at the top of this README reflects the latest GitHub Actions status and should be used as the source of truth for the current workflow result.

## Postman API Collection

A Postman collection is included at:

~~~text
postman/Veyora.postman_collection.json
~~~

To use it:

1. Open Postman.
2. Import the collection JSON file.
3. Set the collection base URL to http://localhost:8080.
4. Register or log in with a customer account.
5. Run the customer requests and use the collection's saved token variables.
6. Use an administrator token for endpoints restricted to the ADMIN role.

The collection is intended for local API exploration and verification. Use test data and never store production secrets in a shared collection.

## Monitoring and Health Checks

The project includes Spring Boot Actuator and Micrometer Prometheus metrics. Docker Compose also starts Prometheus and Grafana with repository-provided provisioning configuration and dashboards.

- Health endpoint: /actuator/health
- Readiness/liveness probes: /actuator/health/readiness and /actuator/health/liveness
- Prometheus metrics: /actuator/prometheus

For Prometheus scraping, create the local administrator token file expected at monitoring/secrets/veyora-admin-token. The monitoring/secrets directory is intended for local secrets and must not be committed. Refresh the token when it expires.

## Deployment

A Render Blueprint is provided in render.yaml for a Docker-based backend and static frontend.

The Blueprint is deployment configuration, not proof of a completed deployment. Before deploying:

- Provision an external managed MySQL database.
- Configure DB_URL, DB_USERNAME, and DB_PASSWORD in the hosting dashboard.
- Set a strong JWT_SECRET and review the token lifetime.
- Configure FRONTEND_ORIGIN to match the deployed frontend domain.
- Keep SEED_DEMO_DATA disabled and ALLOW_DIRECT_CHECKOUT disabled for production.
- Keep Razorpay disabled until live payment configuration and operational safeguards have been reviewed.
- Configure SMTP only when email notifications are required.
- Confirm health checks, database migrations, logs, and monitoring after deployment.

Never commit environment-specific secrets or production credentials to this repository.

## Troubleshooting

| Issue | Checks |
|---|---|
| Backend cannot connect to MySQL | Confirm MySQL is running, DB_URL is correct, and DB_USERNAME / DB_PASSWORD match the database account. |
| Docker API container cannot authenticate to MySQL | Confirm the `DB_USERNAME` / `DB_PASSWORD` application account exists. On an older persistent MySQL volume, apply the one-time account setup SQL in the Developer Setup Guide. |
| Application reports an invalid JWT secret | Generate a new Base64 secret with the PowerShell script and confirm it decodes to at least 32 bytes. |
| Frontend cannot reach the API | Confirm the backend is running on port 8080 and the Vite proxy or VITE_API_BASE_URL is configured for the selected run mode. |
| Razorpay endpoint is unavailable | Set RAZORPAY_ENABLED=true, supply valid Razorpay test credentials, and restart the backend. |
| Browser tests cannot start | Install Playwright Chromium and ensure the frontend and backend test prerequisites are available. |
| Testcontainers cannot start MySQL | Start Docker Desktop and confirm Docker is ready before running Maven tests. |
| Monitoring scrape fails | Check the local admin token file and refresh the JWT if it has expired. |

## Additional Documentation

- [Advanced Features](docs/ADVANCED_FEATURES.md) — payment, deployment, email, testing, migrations, and monitoring notes.
- [Project Structure](docs/PROJECT_STRUCTURE.md) — source layout and package responsibilities.
- [Developer Setup & Verification Guide](docs/INTELLIJ_TEST_PLAN.md) — step-by-step Docker and local IntelliJ/Vite setup, account roles, API verification, testing, and deployment preparation.
- [Verification Status](docs/VERIFICATION_STATUS.md) — checks performed and limitations of the packaging verification.
- [Brand Guidelines](docs/BRAND_GUIDELINES.md) — visual identity and design direction.
- [Postman Collection](postman/Veyora.postman_collection.json) — API requests for local testing.

## Author

**Md Mamoon Rashid**  
Java Full Stack Developer

- GitHub: [Mamoon3011](https://github.com/Mamoon3011)
- LinkedIn: [Md Mamoon Rashid](https://www.linkedin.com/in/md-mamoon-rashid-24a5a9415)
- Portfolio: [mamoon-portfolio](https://mamoon-portfolio-psi.vercel.app/)
- Portfolio: [Personal Portfolio](https://mamoon-portfolio-psi.vercel.app/)

---

<p align="center">
  <strong>Veyora — Designed for your everyday.</strong>
</p>
