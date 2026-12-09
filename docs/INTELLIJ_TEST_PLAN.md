# Veyora — IntelliJ IDEA verification plan

Use this sequence after extracting the ZIP. Use a fresh empty database for the first run. Do not import your old database unless you have backed it up and created a reviewed Flyway baseline/migration plan.

## 1. Open and configure

1. Extract `Veyora.zip`.
2. In IntelliJ, choose **File → Open** and select the `Veyora` folder (the one containing `pom.xml`).
3. Set Project SDK to JDK 21.
4. Reload all Maven projects.
5. Copy `.env.example` to `.env` in the project root.
6. Set a local MySQL password and generate a fresh Base64 JWT secret using `scripts/generate-jwt-secret.ps1`.
7. Use the new database `veyora_advanced_db` or create it manually. Do not point the new Flyway setup at your older learning database until it has been backed up and inspected.

## 2. Run backend tests

Open IntelliJ Terminal at the project root:

```powershell
mvn clean verify
```

The build runs unit tests and a MySQL Testcontainers API journey. Docker Desktop must be running for the Testcontainers test; if Docker is not available, that integration test is skipped while unit tests still run.

Expected final output is `BUILD SUCCESS`. If dependencies are being downloaded for the first time, let Maven finish.

## 3. Start backend and frontend

Run `VeyoraApplication.java` in IntelliJ. Check for `Started VeyoraApplication` and `Tomcat started on port 8080` (unless `PORT` or `SERVER_PORT` changes it).

In a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The Vite proxy sends `/api` requests to Spring Boot.

Build and browser-test the UI:

```powershell
npm run build
npx playwright install chromium
npm run test:e2e
```

## 4. Register a customer and an administrator

Use the UI or Postman:

- Register a customer; registration always assigns `CUSTOMER`.
- Register a second account normally for your administrator.
- Promote the second account through MySQL Workbench:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your-admin-email@example.com';
```

Log in again after promotion so the new JWT includes the ADMIN role. Never expose an ADMIN role field in public registration.

## 5. Postman walkthrough

Import `postman/Veyora.postman_collection.json`. Set `baseUrl` to `http://localhost:8080`. Run the customer login and admin login requests; their tests save `customerToken` and `adminToken` in the collection variables. Use current tokens; the default token lifetime is one hour.

### Customer flow

1. `GET /api/products` and `GET /api/categories`.
2. `POST /api/cart/items?productId=<available-id>&quantity=2`.
3. `GET /api/cart/items` and `GET /api/cart/total`.
4. `PUT /api/cart/items/<cartItemId>?quantity=1`.
5. `DELETE /api/cart/items/<cartItemId>`.
6. Add an item again and call `POST /api/orders/checkout` (the direct demo checkout path).
7. Verify the cart is empty, product stock decreased, and `GET /api/orders/my-orders` plus `GET /api/orders/<id>` show the saved order.
8. Try a customer POST to `/api/products` and a customer GET to `/api/orders/admin/all`; both should return 403.

### Admin flow

1. `GET /api/orders/admin/all`.
2. `PATCH /api/orders/admin/<orderId>/status` with `{"status":"CONFIRMED"}`.
3. Continue valid transitions: `PROCESSING`, `SHIPPED`, then `DELIVERED`.
4. Verify cancellation from `PLACED`, `CONFIRMED`, or `PROCESSING` restores stock; a shipped order cannot be cancelled.

### Razorpay test-mode flow (optional)

1. Add Razorpay test credentials in `.env` and set `RAZORPAY_ENABLED=true`.
2. Restart backend and add items to the customer cart.
3. In the UI, select **Pay securely**; or use `POST /api/payments/create-order`, then complete the Razorpay Checkout test payment.
4. The frontend posts the returned gateway order/payment/signature values to `POST /api/payments/verify`.
5. Confirm a local order is created only after backend signature and gateway payment verification.
6. If a captured payment cannot be reconciled with the cart/order, review `/api/payments/admin/refund-required` using ADMIN token and issue a refund only after checking the attempt details.

Without Razorpay test keys, the payment-create endpoint returns 503. Local unpaid demo checkout is explicitly controlled by `ALLOW_DIRECT_CHECKOUT=true`; production must keep this false.

### Email notification flow (optional)

Configure a test SMTP provider/app password in `.env`, set `EMAIL_NOTIFICATIONS_ENABLED=true`, restart, place an order and update its status. Email delivery is triggered after transaction commit. If SMTP is unavailable, the order remains committed and the mail error is logged.

## 6. Monitoring

For local monitoring, configure `.env` with a strong Grafana password. Create the ignored file `monitoring/secrets/veyora-admin-token` with a fresh ADMIN JWT. Then:

```powershell
docker compose up --build -d
```

Open Grafana at `http://localhost:3000` and Prometheus at `http://localhost:9090`. The scrape token expires with the JWT; refresh the local token file when needed. Do not commit it.

## 7. GitHub and cloud checks

- Verify `.env`, `frontend/.env`, `monitoring/secrets/veyora-admin-token`, `target`, `node_modules`, and `dist` are ignored.
- Run `git status --ignored` and scan staged files for passwords/tokens.
- `render.yaml` is a deployment template, not a deployment. Configure a managed external MySQL service and all secrets in your Render dashboard before deploying.
- Run all build/test steps locally before describing Veyora as tested on your resume.
