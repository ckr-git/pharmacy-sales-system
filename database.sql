-- 连锁药店销售系统数据库

CREATE DATABASE IF NOT EXISTS pharmacy_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pharmacy_system;

-- 用户表（支持顾客、员工、管理员三种角色）
CREATE TABLE `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `avatar` VARCHAR(255) COMMENT '头像URL',
  `email` VARCHAR(100) COMMENT '邮箱',
  `phone` VARCHAR(20) COMMENT '手机号',
  `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
  `role` TINYINT DEFAULT 1 COMMENT '角色：1-顾客 2-员工 3-管理员',
  `store_id` BIGINT COMMENT '所属门店ID（员工专用）',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `points` INT DEFAULT 0 COMMENT '会员积分',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_username (`username`),
  INDEX idx_phone (`phone`),
  INDEX idx_role (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 门店表
CREATE TABLE `store` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '门店ID',
  `name` VARCHAR(100) NOT NULL COMMENT '门店名称',
  `code` VARCHAR(50) UNIQUE COMMENT '门店编码',
  `address` VARCHAR(255) COMMENT '门店地址',
  `phone` VARCHAR(20) COMMENT '联系电话',
  `manager_id` BIGINT COMMENT '店长ID',
  `business_hours` VARCHAR(100) COMMENT '营业时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-停业 1-营业',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';

-- 药品分类表
CREATE TABLE `medicine_category` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品分类表';

-- 药品表
CREATE TABLE `medicine` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '药品ID',
  `name` VARCHAR(100) NOT NULL COMMENT '药品名称',
  `code` VARCHAR(50) UNIQUE COMMENT '药品编码',
  `category_id` BIGINT COMMENT '分类ID',
  `image` VARCHAR(255) COMMENT '药品图片',
  `specification` VARCHAR(100) COMMENT '规格',
  `unit` VARCHAR(20) COMMENT '单位',
  `manufacturer` VARCHAR(100) COMMENT '生产厂家',
  `approval_number` VARCHAR(100) COMMENT '批准文号',
  `price` DECIMAL(10,2) NOT NULL COMMENT '售价',
  `cost_price` DECIMAL(10,2) COMMENT '成本价',
  `prescription_type` TINYINT DEFAULT 0 COMMENT '处方类型：0-非处方 1-处方药',
  `description` TEXT COMMENT '药品描述',
  `usage` TEXT COMMENT '用法用量',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_name (`name`),
  INDEX idx_category (`category_id`),
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品表';

-- 库存表
CREATE TABLE `inventory` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `store_id` BIGINT NOT NULL COMMENT '门店ID',
  `quantity` INT DEFAULT 0 COMMENT '库存数量',
  `alert_quantity` INT DEFAULT 10 COMMENT '预警数量',
  `batch_number` VARCHAR(50) COMMENT '批次号',
  `production_date` DATE COMMENT '生产日期',
  `expiry_date` DATE COMMENT '有效期至',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_medicine_store_batch (`medicine_id`, `store_id`, `batch_number`),
  INDEX idx_store (`store_id`),
  INDEX idx_expiry (`expiry_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 供应商表
CREATE TABLE `supplier` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '供应商ID',
  `name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
  `code` VARCHAR(50) UNIQUE COMMENT '供应商编码',
  `contact_person` VARCHAR(50) COMMENT '联系人',
  `phone` VARCHAR(20) COMMENT '联系电话',
  `address` VARCHAR(255) COMMENT '地址',
  `email` VARCHAR(100) COMMENT '邮箱',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-停用 1-启用',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 采购单表
CREATE TABLE `purchase_order` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '采购单ID',
  `order_no` VARCHAR(50) UNIQUE NOT NULL COMMENT '采购单号',
  `store_id` BIGINT NOT NULL COMMENT '门店ID',
  `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
  `applicant_id` BIGINT NOT NULL COMMENT '申请人ID',
  `total_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '总金额',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-待审核 1-已审核 2-已入库 3-已取消',
  `remark` TEXT COMMENT '备注',
  `approved_by` BIGINT COMMENT '审核人ID',
  `approved_time` DATETIME COMMENT '审核时间',
  `received_by` BIGINT COMMENT '收货人ID',
  `received_time` DATETIME COMMENT '收货时间',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_order_no (`order_no`),
  INDEX idx_store (`store_id`),
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单表';

-- 采购单明细表
CREATE TABLE `purchase_order_detail` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
  `purchase_order_id` BIGINT NOT NULL COMMENT '采购单ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `quantity` INT NOT NULL COMMENT '采购数量',
  `price` DECIMAL(10,2) NOT NULL COMMENT '采购单价',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '小计',
  `batch_number` VARCHAR(50) COMMENT '批次号',
  `production_date` DATE COMMENT '生产日期',
  `expiry_date` DATE COMMENT '有效期至',
  INDEX idx_purchase_order (`purchase_order_id`),
  INDEX idx_medicine (`medicine_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单明细表';

-- 收货地址表
CREATE TABLE `address` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
  `province` VARCHAR(50) COMMENT '省份',
  `city` VARCHAR(50) COMMENT '城市',
  `district` VARCHAR(50) COMMENT '区县',
  `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认地址：0-否 1-是',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 购物车表
CREATE TABLE `cart` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `quantity` INT DEFAULT 1 COMMENT '数量',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_medicine (`user_id`, `medicine_id`),
  INDEX idx_user (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 订单表
CREATE TABLE `orders` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(50) UNIQUE NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `store_id` BIGINT COMMENT '门店ID',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
  `points_deduction` DECIMAL(10,2) DEFAULT 0 COMMENT '积分抵扣金额',
  `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
  `points_earned` INT DEFAULT 0 COMMENT '获得积分',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-待支付 1-已支付 2-配送中 3-已完成 4-已取消',
  `payment_method` TINYINT COMMENT '支付方式：1-支付宝 2-微信 3-银行卡',
  `payment_time` DATETIME COMMENT '支付时间',
  `receiver_name` VARCHAR(50) COMMENT '收货人',
  `receiver_phone` VARCHAR(20) COMMENT '收货电话',
  `receiver_address` VARCHAR(500) COMMENT '收货地址',
  `remark` VARCHAR(500) COMMENT '订单备注',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_order_no (`order_no`),
  INDEX idx_user (`user_id`),
  INDEX idx_status (`status`),
  INDEX idx_create_time (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细表
CREATE TABLE `order_detail` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `medicine_name` VARCHAR(100) NOT NULL COMMENT '药品名称',
  `medicine_image` VARCHAR(255) COMMENT '药品图片',
  `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `quantity` INT NOT NULL COMMENT '数量',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '小计',
  INDEX idx_order (`order_id`),
  INDEX idx_medicine (`medicine_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 会员积分记录表
CREATE TABLE `points_record` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `type` TINYINT NOT NULL COMMENT '类型：1-获得 2-消费',
  `points` INT NOT NULL COMMENT '积分数量',
  `balance` INT NOT NULL COMMENT '积分余额',
  `source` TINYINT COMMENT '来源：1-购物获得 2-积分抵扣',
  `order_id` BIGINT COMMENT '关联订单ID',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user (`user_id`),
  INDEX idx_create_time (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员积分记录表';

-- 商品评价表
CREATE TABLE `review` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `rating` TINYINT NOT NULL COMMENT '评分：1-5星',
  `content` TEXT COMMENT '评价内容',
  `images` VARCHAR(500) COMMENT '评价图片，多张用逗号分隔',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-隐藏 1-显示',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_medicine (`medicine_id`),
  INDEX idx_user (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';

-- 收藏表
CREATE TABLE `favorite` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_medicine (`user_id`, `medicine_id`),
  INDEX idx_user (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 轮播图表
CREATE TABLE `banner` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '轮播图ID',
  `title` VARCHAR(100) COMMENT '标题',
  `image_url` VARCHAR(255) NOT NULL COMMENT '图片URL',
  `link_url` VARCHAR(255) COMMENT '跳转链接',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 库存预警日志表
CREATE TABLE `inventory_alert_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `store_id` BIGINT NOT NULL COMMENT '门店ID',
  `current_quantity` INT NOT NULL COMMENT '当前库存',
  `alert_quantity` INT NOT NULL COMMENT '预警数量',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-未处理 1-已处理',
  `handler_id` BIGINT COMMENT '处理人ID',
  `handle_time` DATETIME COMMENT '处理时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_status (`status`),
  INDEX idx_create_time (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警日志表';
