# 连锁药店销售系统 - 前端

## 项目简介

这是一个采用**复古风格**设计的连锁药店销售系统前端，使用纯HTML/CSS/JavaScript开发，无需复杂的构建工具，开箱即用。

## 技术栈

- **HTML5** - 页面结构
- **CSS3** - 复古风格样式
- **JavaScript (ES6+)** - 业务逻辑
- **Fetch API** - 后端接口调用

## 目录结构

```
frontend/
├── index.html              # 用户主页
├── login.html              # 登录/注册页面
├── css/
│   └── retro-style.css     # 复古风格样式表
├── js/
│   └── api.js              # API调用工具
├── pages/
│   ├── admin.html          # 管理员后台
│   ├── profile.html        # 个人中心
│   ├── medicines.html      # 药品列表
│   └── orders.html         # 订单管理
└── assets/                 # 静态资源（图片等）
```

## 快速开始

### 方法1：直接打开（推荐）

1. 确保后端服务已启动（端口8080）
2. 直接用浏览器打开 `login.html`
3. 使用默认账号登录：
   - 管理员：admin / 123456
   - 或自行注册新账号

### 方法2：使用本地服务器

```bash
# 使用Python
cd frontend
python -m http.server 8081

# 或使用Node.js
npx http-server -p 8081

# 访问 http://localhost:8081/login.html
```

## 设计特色

### 复古风格元素

1. **配色方案**
   - 主色调：深棕色 (#8B4513)
   - 辅助色：巧克力色 (#D2691E)
   - 背景色：小麦色 (#F5DEB3)
   - 纸张色：玉米丝色 (#FFF8DC)

2. **视觉效果**
   - 纸张质感背景
   - 阴影和边框效果
   - 经典衬线字体 (Georgia)
   - 装饰性分隔线

3. **交互体验**
   - 复古按钮样式
   - 悬停动画效果
   - 平滑过渡动画

## 功能模块

### 1. 用户认证
- ✅ 用户登录
- ✅ 用户注册
- ✅ JWT Token认证
- ✅ 自动登录状态检查

### 2. 用户功能
- ✅ 个人信息管理
- ✅ 积分查看
- 📋 药品浏览（需后端支持）
- 📋 订单管理（需后端支持）

### 3. 管理员功能
- ✅ 管理控制台
- ✅ 用户管理（支持状态切换与管理员编辑用户资料）
- ✅ 药品管理
- ✅ 订单管理
- ✅ 数据统计
- ✅ 门店管理
- ✅ 库存管理

*注：标记为📋的功能需要后端添加对应的API接口*

## API接口

### 已实现接口

```javascript
// 用户登录
POST /api/user/login
{
  "username": "string",
  "password": "string"
}

// 用户注册
POST /api/user/register
{
  "username": "string",
  "password": "string",
  "nickname": "string",
  "phone": "string"
}

// 获取用户信息
GET /api/user/info
Headers: Authorization: Bearer {token}

// 更新用户信息
PUT /api/user/update
Headers: Authorization: Bearer {token}
Body: User对象
```

### 待实现接口（需后端支持）

- 药品相关：`/api/medicine/*`
- 订单相关：`/api/order/*`
- 门店相关：`/api/store/*`
- 库存相关：`/api/inventory/*`
- 统计相关：`/api/statistics/*`

### 已验证的管理页

- `pages/users-manage.html`：用户列表、状态切换、管理员编辑资料
- `pages/medicines-manage.html`：药品列表与占位兜底显示
- `pages/orders-manage.html`：订单搜索、详情、发货
- `pages/stores-manage.html`：门店列表与编辑保存
- `pages/inventory.html`：库存预警、编辑保存、坏关联兜底显示
- `pages/statistics.html`：统计页路由与 dashboard 数据展示

## 配置说明

### 修改API地址

编辑 `js/api.js` 文件第3行：

```javascript
const API_BASE_URL = 'http://localhost:8080/api';
```

将地址改为你的后端服务地址。

## 浏览器兼容性

- ✅ Chrome 90+
- ✅ Firefox 88+
- ✅ Safari 14+
- ✅ Edge 90+

## 开发说明

### 添加新页面

1. 在 `pages/` 目录创建HTML文件
2. 引入样式：`<link rel="stylesheet" href="../css/retro-style.css">`
3. 引入API工具：`<script src="../js/api.js"></script>`
4. 使用 `checkAuth()` 检查登录状态

### 调用API

```javascript
// 使用封装的API方法
const result = await API.user.login(username, password);
if (result.success) {
    // 成功处理
    console.log(result.data);
} else {
    // 错误处理
    showAlert(result.message, 'error');
}
```

### 显示提示消息

```javascript
showAlert('操作成功', 'success');  // 成功提示
showAlert('操作失败', 'error');    // 错误提示
showAlert('提示信息', 'info');     // 信息提示
```

## 常见问题

### Q1: 登录后提示网络错误
**A:** 检查后端服务是否启动，确认API地址配置正确。

### Q2: 跨域问题
**A:** 后端需要配置CORS，允许前端域名访问。

### Q3: Token过期怎么办
**A:** 系统会自动检测，Token失效后会跳转到登录页面。

### Q4: 如何自定义样式
**A:** 修改 `css/retro-style.css` 中的CSS变量：
```css
:root {
    --primary-color: #8B4513;    /* 主色调 */
    --secondary-color: #D2691E;  /* 辅助色 */
    /* ... */
}
```

## 下一步计划

- [ ] 添加药品列表页面
- [ ] 添加订单管理页面
- [ ] 添加购物车功能
- [ ] 添加图片上传功能
- [ ] 添加数据统计图表
- [ ] 响应式设计优化

## 注意事项

1. **安全性**：密码使用MD5加密传输（实际项目建议使用更安全的加密方式）
2. **Token存储**：使用localStorage存储（注意XSS防护）
3. **表单验证**：前端基础验证，后端需要再次验证
4. **浏览器支持**：需要支持ES6+特性

## 贡献指南

欢迎提交Issue和Pull Request！

## 许可证

MIT License
