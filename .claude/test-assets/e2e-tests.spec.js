// 连锁药店销售系统 - E2E测试套件
// 使用 Playwright 运行: npx playwright test

const { test, expect } = require('@playwright/test');

const BASE_URL = 'http://localhost:8081';
const API_BASE = 'http://localhost:8080/api';

test.describe('连锁药店销售系统 E2E 测试', () => {

  test('完整购物流程', async ({ page }) => {
    // 1. 访问登录页
    await page.goto(`${BASE_URL}/login.html`);
    await expect(page).toHaveTitle(/登录/);

    // 2. 注册新用户
    await page.getByRole('button', { name: '注册' }).click();
    await page.getByRole('textbox', { name: '请输入用户名' }).fill('e2e_test_user');
    await page.getByRole('textbox', { name: '请输入密码' }).fill('Test123456');
    await page.getByRole('textbox', { name: '请输入昵称' }).fill('E2E测试用户');
    await page.getByRole('textbox', { name: '请输入手机号' }).fill('13800138888');
    await page.locator('#registerForm').getByRole('button', { name: '注册' }).click();

    // 3. 登录
    await page.waitForTimeout(1000);
    await page.getByRole('textbox', { name: '请输入用户名' }).fill('e2e_test_user');
    await page.getByRole('textbox', { name: '请输入密码' }).fill('Test123456');
    await page.locator('#loginForm').getByRole('button', { name: '登录' }).click();

    // 4. 验证登录成功，跳转到首页
    await expect(page).toHaveURL(`${BASE_URL}/index.html`);
    await expect(page.locator('#userNickname')).toContainText('E2E测试用户');

    // 5. 浏览药品列表
    await page.getByRole('link', { name: '药品列表' }).click();
    await expect(page).toHaveURL(/medicines.html/);

    // 6. 添加药品到购物车
    await page.getByRole('button', { name: '加入购物车' }).first().click();
    await page.waitForTimeout(1000);

    // 7. 查看购物车
    await page.getByRole('link', { name: '购物车' }).click();
    await expect(page).toHaveURL(/cart.html/);
    await expect(page.locator('.cart-item')).toBeVisible();

    // 8. 结算
    await page.getByRole('button', { name: '去结算' }).click();
    await page.locator('#receiverName').fill('测试收货人');
    await page.locator('#receiverPhone').fill('13800138888');
    await page.locator('#receiverAddress').fill('北京市朝阳区测试地址');
    await page.getByRole('button', { name: '提交订单' }).click();

    // 9. 验证订单创建成功
    await expect(page).toHaveURL(/orders.html/);
    await expect(page.locator('.order-item')).toBeVisible();

    // 10. 支付订单
    page.on('dialog', dialog => dialog.accept('1'));
    await page.getByRole('button', { name: '支付', exact: true }).click();
    await page.waitForTimeout(2000);

    // 11. 验证订单状态变为已支付
    await expect(page.locator('.order-status')).toContainText('已支付');
  });

  test('用户信息管理', async ({ page }) => {
    // 登录
    await page.goto(`${BASE_URL}/login.html`);
    await page.getByRole('textbox', { name: '请输入用户名' }).fill('e2e_test_user');
    await page.getByRole('textbox', { name: '请输入密码' }).fill('Test123456');
    await page.locator('#loginForm').getByRole('button', { name: '登录' }).click();

    // 进入个人中心
    await page.getByRole('link', { name: '个人中心' }).click();
    await expect(page).toHaveURL(/profile.html/);

    // 验证用户信息显示
    await expect(page.locator('#userInfo')).toBeVisible();
  });

  test('药品搜索功能', async ({ page }) => {
    // 登录
    await page.goto(`${BASE_URL}/login.html`);
    await page.getByRole('textbox', { name: '请输入用户名' }).fill('e2e_test_user');
    await page.getByRole('textbox', { name: '请输入密码' }).fill('Test123456');
    await page.locator('#loginForm').getByRole('button', { name: '登录' }).click();

    // 进入药品列表
    await page.getByRole('link', { name: '药品列表' }).click();

    // 搜索药品
    await page.getByRole('textbox', { name: '搜索药品名称...' }).fill('板蓝根');
    await page.getByRole('button', { name: '搜索' }).click();
    await page.waitForTimeout(1000);

    // 验证搜索结果
    await expect(page.locator('.medicine-item')).toBeVisible();
  });
});
