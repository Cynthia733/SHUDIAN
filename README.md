# 商城管理系统 - 前后端整合方案

## 项目结构

```
chapter05/
├── backend/              # Spring Boot 后端项目
├── my-router/            # Vue 前端项目
└── database/             # 数据库脚本
```

## 运行环境要求

1. Node.js (版本 16+)
2. Java JDK (版本 17+)
3. MySQL (版本 8.0+)
4. Maven (版本 3.8+)

## 安装和配置步骤

### 1. 数据库设置

1. 安装并启动 MySQL 服务器
2. 创建数据库和表结构：
   ```sql
   CREATE DATABASE IF NOT EXISTS shop_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. 执行 [database/shop_management.sql](database/shop_management.sql) 文件中的 SQL 脚本

### 2. 后端服务设置

1. 进入 backend 目录：
   ```bash
   cd backend
   ```

2. 修改数据库连接配置（如果需要）：
   在 `src/main/resources/application.yml` 文件中：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/shop_management?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
       username: root
       password: root
   ```

3. 构建并运行后端服务：
   ```bash
   mvn spring-boot:run
   ```
   
   或者打包后运行：
   ```bash
   mvn clean package
   java -jar target/shop-management-backend-0.0.1-SNAPSHOT.jar
   ```

### 3. 前端项目设置

1. 进入前端项目目录：
   ```bash
   cd my-router
   ```

2. 安装依赖：
   ```bash
   npm install
   ```

3. 运行前端项目：
   ```bash
   npm run dev
   ```

## 访问项目

1. 前端地址：http://localhost:5173
2. 后端API地址：http://localhost:8080

## API 接口说明

### 商品管理接口

- GET /api/products - 获取所有商品
- GET /api/products/{id} - 根据ID获取商品
- GET /api/products/search?keyword=xxx - 搜索商品
- POST /api/products - 创建新商品
- PUT /api/products/{id} - 更新商品
- DELETE /api/products/{id} - 删除商品

### 订单管理接口

- GET /api/orders - 获取所有订单
- GET /api/orders/{id} - 根据ID获取订单
- GET /api/orders/search?keyword=xxx - 搜索订单
- POST /api/orders - 创建新订单
- PUT /api/orders/{id} - 更新订单
- DELETE /api/orders/{id} - 删除订单

## 注意事项

1. 确保 MySQL 服务正在运行
2. 确保端口 8080 和 5173 没有被其他程序占用
3. 如果修改了后端端口号，请相应地修改前端代码中的 API 地址
4. 前端项目已经配置了跨域访问，允许来自 http://localhost:5173 的请求

## 故障排除

1. 如果遇到数据库连接问题，请检查：
   - MySQL 服务是否启动
   - 数据库用户名和密码是否正确
   - 数据库是否已创建

2. 如果遇到跨域问题，请检查：
   - 后端 Controller 中的 @CrossOrigin 注解
   - 前端 API 地址是否正确

3. 如果前端无法获取数据，请检查：
   - 后端服务是否正常运行
   - 浏览器控制台是否有错误信息
   - 网络连接是否正常