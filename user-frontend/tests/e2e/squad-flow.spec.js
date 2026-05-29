import { test, expect } from '@playwright/test';

const SQUAD_TITLE = `Playwright 自动化测试局 ${Date.now()}`;

const USER_A = { username: 'e2e_host', password: 'Test1234' };
const USER_B = { username: 'e2e_guest', password: 'Test1234' };

async function login(page, user) {
  await page.goto('/login');
  await page.waitForLoadState('networkidle');

  const ringHandle = page.locator('button.ring-handle');
  if (await ringHandle.isVisible({ timeout: 3000 }).catch(() => false)) {
    await ringHandle.click();
    await page.waitForTimeout(1500);
  }

  await page.locator('input[placeholder="请输入用户名/手机号"]').fill(user.username);
  await page.locator('input[placeholder="请输入密码"]').fill(user.password);

  const loginBtn = page.locator('button.auth-btn');
  await loginBtn.click();

  await page.waitForURL((url) => {
    const path = url.pathname;
    return path !== '/login' && path !== '/register';
  }, { timeout: 15000 });

  await page.waitForLoadState('networkidle');
}

async function logout(page) {
  const navLogout = page.locator('.nav-logout, .user-logout, [data-testid="logout"]').first();
  if (await navLogout.isVisible({ timeout: 2000 }).catch(() => false)) {
    await navLogout.click();
  } else {
    await page.evaluate(() => {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
    });
    await page.goto('/login');
  }
  await page.waitForLoadState('networkidle');
}

test.describe('黄金链路 E2E: 战局全生命周期', () => {

  test('第一幕：房主集结 - User A 发起战局', async ({ page }) => {
    await login(page, USER_A);

    await page.goto('/lobby');
    await page.waitForLoadState('networkidle');
    await page.waitForSelector('.squad-card, .empty-state', { timeout: 10000 });

    const createBtn = page.locator('button.btn-launch');
    await expect(createBtn).toBeVisible();
    await createBtn.click();

    const dialog = page.locator('.el-dialog, .el-dialog-stub, .cyber-hud-dialog').first();
    await expect(dialog).toBeVisible({ timeout: 5000 });

    const titleInput = page.locator('.el-dialog input[placeholder="给你的战局起个名字"], .hud-form input').first();
    await titleInput.fill(SQUAD_TITLE);

    const levelSelect = page.locator('.el-dialog .el-select').first();
    await levelSelect.click();
    const levelOption = page.locator('.el-select-dropdown__item:has-text("Lv.2")').first();
    await levelOption.click();

    const dateInput = page.locator('.el-dialog input[placeholder="选择比赛日期"]').first();
    await dateInput.click();
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    const dayStr = String(tomorrow.getDate());
    const dateCell = page.locator(`.el-date-table td.available .el-date-table-cell span:has-text("${dayStr}")`).first();
    if (await dateCell.isVisible({ timeout: 3000 }).catch(() => false)) {
      await dateCell.click();
    } else {
      await page.keyboard.press('Escape');
      await dateInput.fill(tomorrow.toISOString().split('T')[0]);
    }

    const courtSelect = page.locator('.el-dialog .el-select').nth(1);
    await courtSelect.click();
    const courtOption = page.locator('.el-select-dropdown__item:has-text("3号场地")').first();
    await courtOption.click();

    const submitBtn = page.locator('button.hud-btn-primary');
    await submitBtn.click();

    await page.waitForTimeout(2000);
    await page.waitForLoadState('networkidle');

    const squadCard = page.locator(`.squad-card:has-text("${SQUAD_TITLE}")`).first();
    await expect(squadCard).toBeVisible({ timeout: 10000 });

    const slotText = squadCard.locator('.slots-count');
    await expect(slotText).toHaveText('1/4', { timeout: 5000 });

    await logout(page);
  });

  test('第二幕：星火响应 - User B 查找并加入战局', async ({ page }) => {
    await login(page, USER_B);

    await page.goto('/lobby');
    await page.waitForLoadState('networkidle');
    await page.waitForSelector('.squad-card', { timeout: 10000 });

    const squadCard = page.locator(`.squad-card:has-text("${SQUAD_TITLE}")`).first();
    await expect(squadCard).toBeVisible({ timeout: 10000 });

    const joinBtn = squadCard.locator('button.btn-join:not([disabled])').first();
    await expect(joinBtn).toBeVisible({ timeout: 5000 });
    await joinBtn.click();

    await page.waitForTimeout(2000);
    await page.waitForLoadState('networkidle');

    const slotText = squadCard.locator('.slots-count');
    await expect(slotText).toHaveText('2/4', { timeout: 5000 });
  });

  test('第三幕：情报核实验证 - 抽屉断言', async ({ page }) => {
    await login(page, USER_B);

    await page.goto('/lobby');
    await page.waitForLoadState('networkidle');
    await page.waitForSelector('.squad-card', { timeout: 10000 });

    const squadCard = page.locator(`.squad-card:has-text("${SQUAD_TITLE}")`).first();
    await squadCard.click();

    const drawer = page.locator('.el-drawer, .el-drawer-stub, .cyber-hud-drawer').first();
    await expect(drawer).toBeVisible({ timeout: 10000 });

    const memberCards = page.locator('.member-card');
    await expect(memberCards).toHaveCount(2, { timeout: 5000 });

    const hostBadge = page.locator('.host-badge');
    await expect(hostBadge).toBeVisible({ timeout: 5000 });
    await expect(hostBadge).toContainText('队长');

    const slotInDrawer = page.locator('.status-value').filter({ hasText: /招募中|集结完毕/ });
    await expect(slotInDrawer.first()).toBeVisible({ timeout: 5000 });
  });
});
