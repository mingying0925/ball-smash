import { test, expect } from '@playwright/test';

test.describe('User Booking Flow', () => {
  test('should load login page', async ({ page }) => {
    await page.goto('http://localhost:3000/login');
    await expect(page.locator('text=登录')).toBeVisible();
  });

  test('should navigate to home page', async ({ page }) => {
    await page.goto('http://localhost:3000/');
    await expect(page.locator('text=首页')).toBeVisible();
  });
});