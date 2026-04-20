# 连锁药店销售系统

> 一个功能完整的连锁药店销售管理系统，采用复古风格UI设计

## 项目简介

基于 Spring Boot + 原生前端（HTML/CSS/JS）开发的连锁药店销售管理系统，支持顾客、员工、管理员三种角色，提供完整的药品销售、库存管理、订单处理、会员积分等功能。

## 技术栈

### 后端
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.3.1
- MySQL 8.0
- JWT 认证

### 前端
- 原生 HTML/CSS/JavaScript
- 复古风格 UI 设计
- Fetch API 异步请求

## 功能模块

### 顾客端功能
- **账户管理**: 登录注册、个人中心、修改密码
- **药品浏览**: 药品浏览、药品分类查看、药品详情
- **购物车管理**: 加入购物车、查看购物车、修改数量
- **订单管理**: 下单、支付、确认收货
- **收货地址管理**: 添加、编辑、删除、设置默认地址
- **会员积分系统**: 积分抵扣购物金额、积分记录查询
- **药品收藏**: 收藏药品、查看收藏列表
- **商品评价**: 订单完成后评价商品

### 员工端功能
- **登录系统**: 员工账号登录
- **订单管理**: 查看订单、处理订单、订单状态更新
- **药品管理**: 药品信息维护
- **库存管理**: 查看库存、库存预警
- **药品采购**: 创建采购单、采购申请

### 管理员端功能
- **基础数据管理**: 
  - 药品分类管理
  - 药品信息管理
  - 供应商管理
- **门店管理**: 门店信息维护、多门店统一管理
- **人员管理**: 
  - 管理员管理
  - 员工管理
  - 会员管理
- **订单管理**: 全部订单查看、订单统计
- **库存管理**: 全局库存查看、库存分配
- **采购管理**: 采购单审核、采购入库
- **评论管理**: 商品评论审核
- **轮播图管理**: 首页轮播图配置
- **会员积分管理**: 积分规则配置、积分记录查询
- **数据统计**: 
  - 销售数据统计（ECharts可视化）
  - 库存状况分析
  - 采购数据分析

## 系统亮点

1. **会员积分系统**: 支持积分抵扣购物金额，积分获取和消费有完整记录
2. **多角色分层管理**: 针对顾客、员工和管理员的专属界面和权限控制
3. **ECharts可视化图表**: 直观展示销售数据和库存状况
4. **多门店管理功能**: 支持连锁药店的统一管理
5. **库存预警功能**: 及时提醒管理员补充库存
6. **采购流程管理**: 从申请到入库一体化处理
7. **JWT令牌认证机制+密码MD5加密存储**: 提升系统安全性和用户访问控制

## 项目结构

```
连锁药店销售系统/
├── src/
│   ├── main/
│   │   ├── java/com/pharmacy/system/
│   │   │   ├── PharmacySystemApplication.java  # 主启动类
│   │   │   ├── common/                          # 通用类
│   │   │   │   ├── Result.java                 # 统一返回结果
│   │   │   │   └── JwtUtil.java                # JWT工具类
│   │   │   ├── config/                          # 配置类
│   │   │   ├── controller/                      # 控制器
│   │   │   ├── entity/                          # 实体类
│   │   │   │   ├── User.java                   # 用户实体
│   │   │   │   ├── Medicine.java               # 药品实体
│   │   │   │   ├── Orders.java                 # 订单实体
│   │   │   │   └── ...                         # 其他实体
│   │   │   ├── mapper/                          # Mapper接口
│   │   │   └── service/                         # 服务层
│   │   └── resources/
│   │       ├── application.yml                  # 配置文件
│   │       └── mapper/                          # MyBatis XML
│   └── test/                                     # 测试
├── frontend/                                     # Vue2前端项目
├── database.sql                                  # 数据库SQL脚本
├── pom.xml                                       # Maven配置
└── README.md                                     # 项目文档
```

## 数据库表结构

主要数据表（共16张）:
- `user` - 用户表（支持三种角色）
- `store` - 门店表
- `medicine_category` - 药品分类表
- `medicine` - 药品表
- `inventory` - 库存表
- `supplier` - 供应商表
- `purchase_order` - 采购单表
- `purchase_order_detail` - 采购单明细表
- `address` - 收货地址表
- `cart` - 购物车表
- `orders` - 订单表
- `order_detail` - 订单明细表
- `points_record` - 会员积分记录表
- `review` - 商品评价表
- `favorite` - 收藏表
- `banner` - 轮播图表
- `inventory_alert_log` - 库存预警日志表

## 快速开始

### 环境要求
- JDK 8+
- Maven 3.6+
- MySQL 8.0+
- Python 3.x（用于前端静态服务器）

### 一键启动

```bash
# Windows 双击运行
start.bat      # 启动系统
stop.bat       # 停止系统
```

### 手动启动

1. **导入数据库**
```bash
mysql -u root -p < database.sql
```

2. **修改配置** `src/main/resources/application.yml`
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/pharmacy_system
    username: root
    password: root123456
```

3. **启动后端**
```bash
mvn spring-boot:run
```

4. **启动前端**
```bash
cd frontend
python -m http.server 8081
```

5. **访问系统**
- 前端: http://localhost:8081/login.html
- 后端API: http://localhost:8080/api

## API接口文档

### 用户接口
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/info` - 获取用户信息
- `PUT /api/user/update` - 更新当前用户信息
- `GET /api/user/list` - 管理员查询用户列表
- `PUT /api/user/{id}` - 管理员更新指定用户资料
- `PUT /api/user/{id}/status` - 管理员更新用户状态

### 药品接口
- `GET /api/medicine/list` - 分页查询药品列表
- `GET /api/medicine/{id}` - 获取药品详情
- `POST /api/medicine` - 添加药品（管理员）
- `PUT /api/medicine/{id}` - 更新药品（管理员）
- `DELETE /api/medicine/{id}` - 删除药品（管理员）

### 订单接口
- `POST /api/order/create` - 创建订单
- `POST /api/order/pay` - 支付订单
- `GET /api/order/list` - 查询订单列表
- `PUT /api/order/{id}/confirm` - 确认收货

### 购物车接口
- `POST /api/cart/add` - 添加到购物车
- `GET /api/cart/list` - 查看购物车
- `PUT /api/cart/{id}` - 更新购物车商品数量
- `DELETE /api/cart/{id}` - 删除购物车商品

## 会员积分规则

1. **积分获取**: 每消费1元获得1积分
2. **积分抵扣**: 100积分可抵扣1元购物金额
3. **积分使用限制**: 单笔订单最多使用订单金额的50%积分抵扣

## 库存预警规则

当药品库存数量 <= 预警数量时，系统自动创建预警日志，管理员可在后台查看并处理。

## 采购流程

1. **员工申请**: 员工根据库存情况创建采购单
2. **管理员审核**: 管理员审核采购单
3. **采购入库**: 收到货物后，员工确认入库，库存自动更新

## 注意事项

1. 首次运行前请确保MySQL服务已启动
2. 数据库密码请根据实际情况修改
3. JWT密钥建议在生产环境中使用更复杂的字符串
4. 默认管理员账号需要手动在数据库中创建（role=3）

## 默认测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 员工 | staff | 123456 |
| 顾客 | 自行注册 | - |

## 项目截图

系统采用复古风格设计，深棕色主题配合米黄色背景。

## 许可证

MIT License
