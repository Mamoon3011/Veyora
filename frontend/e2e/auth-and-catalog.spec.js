import { test, expect } from '@playwright/test';

test('customer can sign in and browse the product catalogue', async ({ page }) => {
  await page.route('**/api/auth/login', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({ token: 'e2e-test-token', tokenType: 'Bearer', email: 'customer@example.com', role: 'CUSTOMER' }),
    });
  });
  await page.route('**/api/products', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify([{ id: 1, name: 'Wireless Headphones', description: 'Bluetooth headphones', price: 2499.99, stock: 20, categoryName: 'Electronics' }]),
    });
  });

  await page.goto('/login');
  await page.getByLabel('Email address').fill('customer@example.com');
  await page.getByLabel('Password').fill('Customer@123');
  await page.getByRole('button', { name: /sign in/i }).click();

  await expect(page).toHaveURL((url) => url.pathname === '/products');
  await expect(page.getByRole('heading', { level: 1, name: /trending products/i })).toBeVisible();
  await expect(page.getByText('Wireless Headphones')).toBeVisible();
  await expect(page.getByRole('button', { name: /add to bag/i })).toBeVisible();
});

test('customer registration form is available', async ({ page }) => {
  await page.goto('/register');
  await expect(page.getByRole('heading', { level: 2, name: /a better everyday starts here/i })).toBeVisible();
  await expect(page.getByLabel(/full name|name/i)).toBeVisible();
  await expect(page.getByLabel(/email address/i)).toBeVisible();
});
