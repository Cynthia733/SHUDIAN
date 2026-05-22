-- 创建数据库
CREATE DATABASE IF NOT EXISTS shop_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE shop_management;

-- 创建商品表
CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_no VARCHAR(50) UNIQUE NOT NULL COMMENT '商品编号',
    name VARCHAR(255) NOT NULL COMMENT '商品名称',
    category VARCHAR(100) NOT NULL COMMENT '商品分类',
    price DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '商品状态：1-上架，0-下架',
    description TEXT COMMENT '商品描述',
    image VARCHAR(500) COMMENT '商品图片URL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) UNIQUE NOT NULL COMMENT '订单编号',
    customer_name VARCHAR(100) NOT NULL COMMENT '客户姓名',
    product_name VARCHAR(255) NOT NULL COMMENT '商品名称',
    amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    status VARCHAR(50) NOT NULL COMMENT '订单状态',
    create_time VARCHAR(50) NOT NULL COMMENT '创建时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入一些示例商品数据
INSERT INTO products (product_no, name, category, price, stock, status, description, image) VALUES
('PROD000001', '智能手机', '电子产品', 5999.00, 100, 1, '高性能智能手机，6.7英寸屏幕，128GB存储', 'https://via.placeholder.com/50'),
('PROD000002', '笔记本电脑', '电子产品', 8999.00, 50, 1, '轻薄笔记本电脑，16GB内存，512GB SSD', 'https://via.placeholder.com/50'),
('PROD000003', '平板电脑', '电子产品', 3299.00, 75, 1, '10.9英寸平板电脑，支持触控笔', 'https://via.placeholder.com/50'),
('PROD000004', '智能手表', '电子产品', 1599.00, 30, 1, '全功能智能手表，支持心率监测、GPS', 'https://via.placeholder.com/50'),
('PROD000005', '男士T恤', '服装鞋帽', 199.00, 200, 1, '纯棉男士T恤，多种颜色可选', 'https://via.placeholder.com/50');

-- 插入一些示例订单数据
INSERT INTO orders (order_no, customer_name, product_name, amount, status, create_time) VALUES
('ORD202511230001', '小明', '智能手机', 5999.00, '已完成', '2025-12-2 09:30:00'),
('ORD202511230002', '小红', '笔记本电脑', 8999.00, '已发货', '2025-12-1 10:15:00'),
('ORD202511230003', '小兰', '平板电脑', 3299.00, '已付款', '2025-12-2 14:20:00'),
('ORD202511230004', '小芳', '智能手表', 1599.00, '待付款', '2025-12-1 16:45:00');