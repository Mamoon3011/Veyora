# Resume project entry — Veyora

**Veyora | Advanced Full-Stack E-Commerce Application**  
**Tech Stack:** Java 21, Spring Boot 4.2, Spring Security, JWT, Spring Data JPA, Hibernate, MySQL, Flyway, React, JavaScript, Vite, Axios, Razorpay SDK (test mode), Spring Mail, Docker, Prometheus, Grafana, Maven, Playwright.

- Built a full-stack e-commerce platform with a React frontend and Spring Boot REST APIs.
- Implemented customer registration/login, BCrypt password hashing, JWT authentication and CUSTOMER/ADMIN role-based access control.
- Developed product/category management, shopping cart operations, inventory validation, transactional checkout and order tracking.
- Added Razorpay test-mode payment order creation and server-side payment signature/capture verification, plus admin refund-review endpoints.
- Implemented post-commit order/status email notifications using Spring Mail and configurable SMTP settings.
- Managed database evolution through Flyway migrations and added health/metrics endpoints for Prometheus/Grafana monitoring.
- Added JUnit backend tests, Testcontainers-based MySQL integration coverage, Playwright browser tests, Docker Compose and GitHub Actions CI.

**Use this entry after verifying the Maven build and frontend tests locally.** Describe Razorpay and email as test/configurable integrations unless you have exercised them with your own test gateway and SMTP credentials. Describe cloud deployment only after an actual deployment.
