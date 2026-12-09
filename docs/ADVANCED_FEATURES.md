# Veyora advanced features

This document describes the five advanced additions included in this portfolio MVP.

## 1. Payment gateway integration

- Razorpay test-mode order creation from the authenticated customer's cart.
- Server-side payment signature verification and a follow-up fetch to confirm captured status, currency and amount.
- Payment attempt persistence and a reconciliation queue for captured payments that cannot safely become local orders.
- Admin full-refund workflow for attempts marked `REFUND_REQUIRED`.
- Gateway disabled by default. Add test credentials to `.env`; do not commit them. Live deployment requires webhook handling, idempotent event processing and operational reconciliation before real payments.

## 2. Cloud deployment setup

- Backend Dockerfile runs a Java 21 application as a non-root user.
- Frontend Dockerfile builds React and serves the static bundle using Nginx.
- Docker Compose starts MySQL, API, web client, Prometheus and Grafana.
- `render.yaml` contains a Docker backend and static frontend blueprint. It expects a separately hosted MySQL database and dashboard-managed secrets. The template is not an executed deployment.

## 3. Email notifications

- Order-created and order-status-changed events are published inside application transactions.
- `@TransactionalEventListener(AFTER_COMMIT)` sends email only after the database transaction commits.
- SMTP is optional and disabled by default. Configure an app-specific SMTP credential in `.env`. Mail failures are logged and do not roll back committed orders.

## 4. Automated tests

- JUnit/Mockito service tests cover registration, cart behavior, checkout, stock updates and order status transitions.
- A Testcontainers integration test runs a real MySQL-backed customer/admin API journey when Docker is available.
- Playwright browser tests cover sign-in/catalog flow and registration form availability.
- GitHub Actions runs backend verification, frontend build and browser tests on pushes and pull requests.

## 5. Database migrations and monitoring

- Flyway V1 creates the initial relational schema; V2 adds payment attempts; V3 adds performance indexes.
- Hibernate uses `ddl-auto=validate` so schema drift is not silently changed by Hibernate.
- Spring Boot Actuator exposes health probes and metrics. Micrometer exports Prometheus metrics.
- Prometheus/Grafana provisioning and a dashboard are included. A local ignored file supplies the administrator bearer token for scraping; refresh it when the token expires.

## Required external setup

The repository contains placeholders only. The developer must supply local DB/JWT settings, optional Razorpay test keys, optional SMTP app credentials, and cloud hosting/database values. Build, automated tests, gateway transaction, email delivery and cloud deployment must be verified in the developer's environment before those results are claimed on a resume.
