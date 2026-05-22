package com.example;

import com.example.model.Order;
import com.example.model.Product;
import com.example.repository.OrderRepository;
import com.example.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@SpringBootApplication
@RestController
public class ShopManagementBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopManagementBackendApplication.class, args);
	}

	@GetMapping("/")
	public String welcome() {
		return "<h1>欢迎使用商店管理系统后端API!</h1>" +
				"<p>可用的API端点:</p>" +
				"<ul>" +
				"<li><a href='/api/products'>/api/products</a> - 商品管理</li>" +
				"<li><a href='/api/orders'>/api/orders</a> - 订单管理</li>" +
				"</ul>";
	}

	@Bean
	public CommandLineRunner initData(OrderRepository orderRepository, ProductRepository productRepository) {
		return args -> {
			// 检查是否已有订单数据
			long existingOrderCount = orderRepository.count();
			
			// 如果数据库中没有订单数据，则添加新的测试数据
			if (existingOrderCount == 0) {
				Order order1 = new Order();
				order1.setOrderNo("ORD001");
				order1.setCustomerName("张三");
				order1.setProductName("iPhone 15");
				order1.setAmount(new BigDecimal("7999.00"));
				order1.setStatus("已支付");
				order1.setCreateTime("2025-12-22 10:30:00");

				Order order2 = new Order();
				order2.setOrderNo("ORD002");
				order2.setCustomerName("李四");
				order2.setProductName("MacBook Pro");
				order2.setAmount(new BigDecimal("15999.00"));
				order2.setStatus("待发货");
				order2.setCreateTime("2025-12-23 14:45:00");

				Order order3 = new Order();
				order3.setOrderNo("ORD003");
				order3.setCustomerName("王五");
				order3.setProductName("iPad Air");
				order3.setAmount(new BigDecimal("4599.00"));
				order3.setStatus("已完成");
				order3.setCreateTime("2025-12-24 09:15:00");
				
				Order order4 = new Order();
				order4.setOrderNo("ORD004");
				order4.setCustomerName("赵六");
				order4.setProductName("智能手表");
				order4.setAmount(new BigDecimal("1599.00"));
				order4.setStatus("已支付");
				order4.setCreateTime("2025-12-25 11:20:00");
				
				Order order5 = new Order();
				order5.setOrderNo("ORD005");
				order5.setCustomerName("钱七");
				order5.setProductName("无线耳机");
				order5.setAmount(new BigDecimal("899.00"));
				order5.setStatus("待发货");
				order5.setCreateTime("2025-12-26 13:45:00");
				
				Order order6 = new Order();
				order6.setOrderNo("ORD006");
				order6.setCustomerName("孙八");
				order6.setProductName("蓝牙音箱");
				order6.setAmount(new BigDecimal("299.00"));
				order6.setStatus("已取消");
				order6.setCreateTime("2025-12-27 16:30:00");
				
				Order order7 = new Order();
				order7.setOrderNo("ORD007");
				order7.setCustomerName("周九");
				order7.setProductName("游戏手柄");
				order7.setAmount(new BigDecimal("199.00"));
				order7.setStatus("已完成");
				order7.setCreateTime("2025-12-28 15:10:00");

				orderRepository.save(order1);
				orderRepository.save(order2);
				orderRepository.save(order3);
				orderRepository.save(order4);
				orderRepository.save(order5);
				orderRepository.save(order6);
				orderRepository.save(order7);

				System.out.println("初始化订单数据完成！");
			} else {
				// 如果数据库中已有订单数据，更新它们的时间
				List<Order> existingOrders = orderRepository.findAll();
				String[] newTimes = {
					"2025-12-22 10:30:00",
					"2025-12-23 14:45:00", 
					"2025-12-24 09:15:00",
					"2025-12-25 11:20:00",
					"2025-12-26 13:45:00",
					"2025-12-27 16:30:00",
					"2025-12-28 15:10:00"
				};
				
				for (int i = 0; i < existingOrders.size() && i < newTimes.length; i++) {
					Order order = existingOrders.get(i);
					order.setCreateTime(newTimes[i]);
					orderRepository.save(order);
				}
				
				System.out.println("更新现有订单时间完成！");
			}

			// 更新商品图片数据
			List<Product> products = productRepository.findAll();
			if (!products.isEmpty()) {
				// 更新现有商品的图片链接
				int imageIndex = 1;
				for (int i = 0; i < products.size() && i < 11; i++) {
					Product product = products.get(i);
					String imageName = String.format("%02d", imageIndex);
					product.setImage("http://127.0.0.1:3000/" + imageName + ".jpg");
					productRepository.save(product);
					imageIndex++;
				}
				System.out.println("更新商品图片数据完成！");
			} else {
				// 如果没有商品数据，则添加新的测试数据
				Product product1 = new Product();
				product1.setProductNo("PROD000001");
				product1.setName("智能手机");
				product1.setCategory("电子产品");
				product1.setPrice(new BigDecimal("5999.00"));
				product1.setStock(100);
				product1.setStatus(true);
				product1.setDescription("高性能智能手机，6.7英寸屏幕，128GB存储");
				product1.setImage("http://127.0.0.1:3000/01.jpg");

				Product product2 = new Product();
				product2.setProductNo("PROD000002");
				product2.setName("笔记本电脑");
				product2.setCategory("电子产品");
				product2.setPrice(new BigDecimal("8999.00"));
				product2.setStock(50);
				product2.setStatus(true);
				product2.setDescription("轻薄笔记本电脑，16GB内存，512GB SSD");
				product2.setImage("http://127.0.0.1:3000/02.jpg");

				Product product3 = new Product();
				product3.setProductNo("PROD000003");
				product3.setName("平板电脑");
				product3.setCategory("电子产品");
				product3.setPrice(new BigDecimal("3299.00"));
				product3.setStock(75);
				product3.setStatus(true);
				product3.setDescription("10.9英寸平板电脑，支持触控笔");
				product3.setImage("http://127.0.0.1:3000/03.jpg");

				Product product4 = new Product();
				product4.setProductNo("PROD000004");
				product4.setName("智能手表");
				product4.setCategory("电子产品");
				product4.setPrice(new BigDecimal("1599.00"));
				product4.setStock(30);
				product4.setStatus(true);
				product4.setDescription("全功能智能手表，支持心率监测、GPS");
				product4.setImage("http://127.0.0.1:3000/04.jpg");

				Product product5 = new Product();
				product5.setProductNo("PROD000005");
				product5.setName("男士T恤");
				product5.setCategory("服装鞋帽");
				product5.setPrice(new BigDecimal("199.00"));
				product5.setStock(200);
				product5.setStatus(true);
				product5.setDescription("纯棉男士T恤，多种颜色可选");
				product5.setImage("http://127.0.0.1:3000/05.jpg");
				
				Product product6 = new Product();
				product6.setProductNo("PROD000006");
				product6.setName("无线鼠标");
				product6.setCategory("电子产品");
				product6.setPrice(new BigDecimal("129.00"));
				product6.setStock(150);
				product6.setStatus(true);
				product6.setDescription("人体工学设计，2.4G无线连接");
				product6.setImage("http://127.0.0.1:3000/06.jpg");
				
				Product product7 = new Product();
				product7.setProductNo("PROD000007");
				product7.setName("机械键盘");
				product7.setCategory("电子产品");
				product7.setPrice(new BigDecimal("399.00"));
				product7.setStock(80);
				product7.setStatus(true);
				product7.setDescription("RGB背光，青轴设计，适合游戏和办公");
				product7.setImage("http://127.0.0.1:3000/07.jpg");
				
				Product product8 = new Product();
				product8.setProductNo("PROD000008");
				product8.setName("移动电源");
				product8.setCategory("电子产品");
				product8.setPrice(new BigDecimal("199.00"));
				product8.setStock(120);
				product8.setStatus(true);
				product8.setDescription("20000mAh大容量，支持快充");
				product8.setImage("http://127.0.0.1:3000/08.jpg");
				
				Product product9 = new Product();
				product9.setProductNo("PROD000009");
				product9.setName("蓝牙耳机");
				product9.setCategory("电子产品");
				product9.setPrice(new BigDecimal("299.00"));
				product9.setStock(90);
				product9.setStatus(true);
				product9.setDescription("真无线立体声，主动降噪");
				product9.setImage("http://127.0.0.1:3000/09.jpg");
				
				Product product10 = new Product();
				product10.setProductNo("PROD000010");
				product10.setName("蓝牙音响");
				product10.setCategory("电子产品");
				product10.setPrice(new BigDecimal("1299.00"));
				product10.setStock(40);
				product10.setStatus(true);
				product10.setDescription("24英寸高清显示器，IPS面板");
				product10.setImage("http://127.0.0.1:3000/10.jpg");
				
				Product product11 = new Product();
				product11.setProductNo("PROD000011");
				product11.setName("游戏手柄");
				product11.setCategory("电子产品");
				product11.setPrice(new BigDecimal("2999.00"));
				product11.setStock(25);
				product11.setStatus(true);
				product11.setDescription("次世代游戏手柄，支持4K游戏");
				product11.setImage("http://127.0.0.1:3000/11.jpg");

				productRepository.save(product1);
				productRepository.save(product2);
				productRepository.save(product3);
				productRepository.save(product4);
				productRepository.save(product5);
				productRepository.save(product6);
				productRepository.save(product7);
				productRepository.save(product8);
				productRepository.save(product9);
				productRepository.save(product10);
				productRepository.save(product11);

				System.out.println("初始化商品数据完成！");
			}
		};
	}
}