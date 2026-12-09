# Veyora frontend

React + JavaScript application built with Vite. It connects to the Spring Boot REST API through `/api`.

## Requirements

- Node.js 22.12 or later
- npm
- Spring Boot backend running on port 8080

## Run locally

```bash
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to `http://localhost:8080`.

## Build and browser tests

```bash
npm run build
npx playwright install chromium
npm run test:e2e
```

## Included screens

- Customer registration and sign-in
- Product catalogue and search
- Customer shopping cart and totals
- Razorpay Checkout integration (requires server-side test keys)
- Customer order history
- Admin product/category/order workspace
- Admin payment reconciliation and refund review

The Razorpay key secret is never shipped to the browser. Only the publishable key ID is returned to Checkout. Payment confirmation is verified by the backend.
