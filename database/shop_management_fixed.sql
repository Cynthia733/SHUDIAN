-- Drop and recreate database
DROP DATABASE IF EXISTS shop_management;
CREATE DATABASE shop_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE shop_management;

-- Create products table
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_no VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    status TINYINT(1) NOT NULL DEFAULT 1,
    description TEXT,
    image VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create orders table
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) UNIQUE NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    create_time VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert sample products
INSERT INTO products (product_no, name, category, price, stock, status, description, image) VALUES
('PROD000001', '智能手机', '电子产品', 5999.00, 100, 1, '高性能智能手机，6.7英寸屏幕，128GB存储', 'https://via.placeholder.com/50'),
('PROD000002', '笔记本电脑', '电子产品', 8999.00, 50, 1, '轻薄笔记本电脑，16GB内存，512GB SSD', 'https://via.placeholder.com/50'),
('PROD000003', '平板电脑', '电子产品', 3299.00, 75, 1, '10.9英寸平板电脑，支持触控笔', 'https://via.placeholder.com/50'),
('PROD000004', '智能手表', '电子产品', 1599.00, 30, 1, '全功能智能手表，支持心率监测、GPS', 'https://via.placeholder.com/50'),
('PROD000005', '男士T恤', '服装鞋帽', 199.00, 200, 1, '纯棉男士T恤，多种颜色可选', 'https://via.placeholder.com/50');

-- Insert sample orders
INSERT INTO orders (order_no, customer_name, product_name, amount, status, create_time) VALUES
('ORD202511230001', '小明', '智能手机', 5999.00, '已完成', '2025-12-2 09:30:00'),
('ORD202511230002', '小红', '笔记本电脑', 8999.00, '已发货', '2025-12-1 10:15:00'),
('ORD202511230003', '小兰', '平板电脑', 3299.00, '已付款', '2025-12-2 14:20:00'),
('ORD202511230004', '小芳', '智能手表', 1599.00, '待付款', '2025-12-1 16:45:00');
