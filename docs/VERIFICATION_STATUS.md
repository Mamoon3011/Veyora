# Veyora verification status

## Static checks performed in the packaging environment

- `pom.xml` is well-formed XML.
- `application.yaml`, `application-prod.yaml`, Docker Compose YAML, Render Blueprint YAML, Prometheus YAML, Grafana provisioning YAML, and GitHub Actions YAML are parsed in the packaging checks.
- Frontend `package.json`, Postman collection JSON and Grafana dashboard JSON parse as valid JSON.
- Java package declarations match source-folder paths.
- Local JavaScript/JSX import paths resolve within the project.
- Frontend JSX syntax was checked with the globally available TypeScript parser; all 15 frontend JS/JSX files parsed successfully.
- Local frontend import paths were checked; all imports resolve within the project.
- POM XML, all JSON files, all YAML files, and all 61 Java package/path declarations passed static checks.
- Email listener text blocks are valid Java 21 syntax by inspection.
- No local `.env`, actual credentials, JWT tokens, or Razorpay/SMTP secrets are included.


## Latest repository CI verification — 27 December 2026

The GitHub Actions workflow completed successfully for commit [ff62d588](https://github.com/Mamoon3011/Veyora/commit/ff62d588b4f61c8195d0cd5751b27d84d38de70c):

- Backend: Maven `clean verify` completed with **BUILD SUCCESS**. The CI log reports 12 tests, 0 failures, 0 errors, and 0 skipped, including the MySQL Testcontainers API integration test.
- Frontend: production build passed.
- Playwright: both Chromium end-to-end tests passed.

[View GitHub Actions run #9](https://github.com/Mamoon3011/Veyora/actions/runs/52070165247).

The packaging-environment limitations below describe the original packaging checks only; the GitHub Actions run above subsequently executed the automated test suite successfully.

## Automated tests included

- JUnit/Mockito service tests for registration, cart rules, checkout, stock changes, and order status transitions.
- Testcontainers MySQL 8.4 API integration journey (skipped automatically when Docker is unavailable).
- Playwright browser tests for login/catalog and registration form.
- GitHub Actions workflow to run the Maven suite, frontend build, and Playwright tests on push/pull request.

This packaging environment does not have Maven or Docker and cannot download Maven/npm dependencies, so the complete Java compile, JUnit execution, Playwright run, and Docker image build have **not** been executed here. Run the commands in `docs/INTELLIJ_TEST_PLAN.md` on your machine and fix any environment-specific issues before publishing.

## Integration/deployment setup required by you

- Razorpay: supply your own test key ID and key secret; live payments are not enabled by default.
- Email: supply an SMTP host, username and app password; disabled by default.
- Cloud: Render manifest and Docker build are included, but deployment and external MySQL provisioning are not performed by this ZIP.
- Monitoring: Prometheus and Grafana Docker Compose configuration is included; create the ignored Prometheus ADMIN token file locally.
