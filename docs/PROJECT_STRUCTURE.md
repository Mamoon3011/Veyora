# Project structure

```text
Veyora/
├── .github/workflows/ci.yml
├── docs/ (IntelliJ test plan, verification status, resume and publishing guide)
├── frontend/
│   ├── e2e/ (Playwright tests)
│   ├── src/api, auth, components, pages
│   ├── Dockerfile, nginx.conf, vite.config.js
│   └── package.json
├── monitoring/
│   ├── prometheus.yml
│   └── grafana/ (provisioned datasource and dashboard)
├── postman/Veyora.postman_collection.json
├── scripts/generate-jwt-secret.ps1
├── src/main/java/com/Veyora/
│   ├── auth, config, controller, dto, entity, event, exception
│   ├── notification, repository, service
│   └── VeyoraApplication.java
├── src/main/resources/
│   ├── application.yaml, application-prod.yaml
│   └── db/migration/V1..V3 SQL files
├── src/test/java/com/Veyora/ (unit, integration and notification tests)
├── Dockerfile, docker-compose.yml, render.yaml
├── .env.example, .gitignore, pom.xml, README.md
```
