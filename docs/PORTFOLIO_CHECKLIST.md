# Veyora portfolio checklist

Use this checklist before sharing the repository with recruiters or featuring it on a portfolio:

- [ ] Open in IntelliJ IDEA with JDK 21 and reload Maven.
- [ ] Use a fresh local MySQL database and configure `.env`.
- [ ] Run `mvn clean verify` successfully (Docker is required for the Testcontainers API integration test).
- [ ] Run `npm install`, `npm run build`, and `npm run test:e2e` in `frontend`.
- [ ] Start backend and frontend; verify customer and administrator journeys manually.
- [ ] Verify Razorpay in test mode only if you have test keys.
- [ ] Verify email notifications with a test SMTP mailbox if enabled.
- [ ] Verify Docker Compose and Grafana/Prometheus locally if you intend to list monitoring.
- [ ] Confirm Render environment variables and external MySQL setup before describing deployment as completed.
- [ ] Ensure `.env`, frontend `.env`, Prometheus token file, tokens, passwords, database dumps, `target`, `node_modules`, and `dist` are not committed.
- [ ] Scan README, Postman collection, screenshots and Git history for secrets and personal data.

## Accurate portfolio wording

Veyora is an advanced full-stack learning/portfolio MVP with configurable Razorpay test-mode integration, SMTP notifications, Flyway migrations, Actuator/Micrometer metrics, Docker deployment files and automated test suites. Do not claim live payment processing, production deployment, or successful CI runs until those have actually been configured and verified.
