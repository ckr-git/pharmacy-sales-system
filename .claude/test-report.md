# 连锁药店销售系统 - autotest sweep 报告

**测试时间**: 2026-04-20  
**模式**: sweep  
**结果**: READY

## 执行摘要

| 指标 | 数值 |
|------|------|
| pass | 25 |
| fixed | 6 |
| fail | 0 |
| skip | 0 |
| API 直接验证 | 5/5 |

本轮 `autotest sweep` 已完成，关键页面、关键后台入口、前台下单闭环以及修复回归均已验证通过。

## 本轮验证通过的关键页面/链路

- 登录注册页：管理员与顾客登录、退出登录
- 首页：欢迎信息、导航、管理员入口显示
- 药品列表：搜索、加入购物车
- 购物车：金额汇总、结算表单、提交订单
- 我的订单：新建待支付订单显示
- 个人中心：资料显示、保存修改
- 用户管理：列表显示、状态切换、管理员编辑用户资料
- 门店管理：列表显示、编辑保存
- 库存管理：库存预警、编辑保存、坏关联记录修正
- 数据统计：页面路由存在，dashboard 数据展示正常

## 本轮修复项

1. **订单时间显示问题**  
   - 修复文件: `src/main/java/com/pharmacy/system/controller/OrderController.java`  
   - 结果: 新订单时间正常显示，不再为 `-`

2. **门店管理占位文案问题**  
   - 修复文件: `frontend/pages/stores-manage.html`  
   - 结果: 缺失名称/地址/电话时提供可读兜底文案

3. **库存管理占位与坏关联问题**  
   - 修复文件: `frontend/pages/inventory.html`  
   - 数据修复: `inventory.id=9 -> medicineId=2`  
   - 结果: 药品名称、批次号、生产日期、有效期均正常显示

4. **统计页 404**  
   - 修复文件: `frontend/pages/statistics.html`  
   - 结果: 管理后台“数据统计”入口可正常打开并调用 `/statistics/dashboard`

5. **用户管理历史脏数据展示问题**  
   - 修复文件: `frontend/pages/users-manage.html`、`frontend/js/api.js`、`src/main/java/com/pharmacy/system/controller/UserController.java`  
   - 结果: 管理员可编辑用户资料；`id=3/5/4/8/9` 等历史脏数据显示已修复或清洗

6. **顾客前台闭环验证**  
   - 验证账号: `frontloop_user`  
   - 结果: 顾客注册/登录 → 加购 → 购物车 → 提交订单 → 我的订单待支付展示，全链路通过

## API 复核

以下接口已在 sweep 收尾阶段重新核验：

- `GET /api/user/list` → 200
- `GET /api/order/listAll` → 200
- `GET /api/medicine/list` → 200
- `GET /api/inventory/list` → 200
- `GET /api/statistics/dashboard` → 200

## 仍保留但不阻塞 sweep 完成的历史数据备注

以下旧数据仍然可能在业务上显得不够“真实”，但不再构成页面功能缺陷或 sweep 阻塞项：

- 部分历史订单金额/地址为旧测试数据
- 部分药品记录仍依赖前端兜底文案显示厂家/编码

这些属于历史种子数据质量问题，不影响本轮 `autotest sweep` 通过。

## 结论

`autotest sweep` 已完成。  
本轮发现的关键页面缺陷、关键交互缺陷和阻塞性坏数据已修复并完成回归验证，当前状态可进入后续报告/归档阶段。
