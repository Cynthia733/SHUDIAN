package com.example.controller;

import com.example.service.DataStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:5173")
public class AIController {

    @Value("${dashscope.api.key:}")
    private String dashscopeApiKey;

    private final RestTemplate restTemplate;
    
    @Autowired
    private DataStatisticsService dataStatisticsService;

    public AIController(@Autowired RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, String> request) {
        String userMessage = request.get("message");
        
        // 检查是否配置了API密钥
        if (dashscopeApiKey == null || dashscopeApiKey.isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "API密钥未配置");
            errorResponse.put("response", "抱歉，AI服务暂不可用。请稍后再试。");
            return ResponseEntity.ok(errorResponse);
        }

        // 构建请求到通义千问API
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "qwen-turbo"); // 或其他支持的模型
        
        List<Map<String, Object>> messages = new ArrayList<>();
        // 添加系统消息（可选）
        Map<String, Object> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一个有用的助手，可以帮助用户了解商店管理系统功能。你可以通过调用后端API获取实时数据。");
        messages.add(systemMessage);
        
        // 添加用户消息
        Map<String, Object> userMessageObj = new HashMap<>();
        userMessageObj.put("role", "user");
        userMessageObj.put("content", userMessage);
        messages.add(userMessageObj);
        
        requestBody.put("messages", messages);
        
        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + dashscopeApiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            // 发送到通义千问API - 使用OpenAI兼容模式
            String dashscopeUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
            
            ResponseEntity<Map> response = restTemplate.exchange(
                dashscopeUrl,
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            Map<String, Object> aiResponse = response.getBody();
            String content = extractContent(aiResponse);
            
            // 如果AI回复中包含用户总数查询请求，调用后端API获取实际数据
            if (content.contains("用户总数") || content.contains("用户数量") || content.contains("用户数")) {
                // 调用数据统计服务获取用户总数
                long userCount = dataStatisticsService.getUserCount();
                
                // 更新AI回复，包含实际的用户总数
                content = content.replace("用户总数", "用户总数为 " + userCount);
                content = content.replace("用户数量", "用户数量为 " + userCount);
                content = content.replace("用户数", "用户数为 " + userCount);
            }
            
            // 如果AI回复中包含订单总数查询请求，调用后端API获取实际数据
            if (content.contains("订单总数") || content.contains("订单数量") || content.contains("订单数")) {
                // 调用数据统计服务获取订单总数
                long orderCount = dataStatisticsService.getOrderCount();
                
                // 更新AI回复，包含实际的订单总数
                content = content.replace("订单总数", "订单总数为 " + orderCount);
                content = content.replace("订单数量", "订单数量为 " + orderCount);
                content = content.replace("订单数", "订单数为 " + orderCount);
            }
            
            // 如果AI回复中包含商品总数查询请求，调用后端API获取实际数据
            if (content.contains("商品总数") || content.contains("商品数量") || content.contains("商品数")) {
                // 调用数据统计服务获取商品总数
                long productCount = dataStatisticsService.getProductCount();
                
                // 更新AI回复，包含实际的商品总数
                content = content.replace("商品总数", "商品总数为 " + productCount);
                content = content.replace("商品数量", "商品数量为 " + productCount);
                content = content.replace("商品数", "商品数为 " + productCount);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("response", content);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("response", "AI服务暂时不可用，请稍后再试。");
            return ResponseEntity.ok(errorResponse);
        }
    }



    private String extractContent(Map<String, Object> response) {
        // 从API响应中提取内容
        if (response != null && response.containsKey("choices")) {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (!choices.isEmpty()) {
                Map<String, Object> choice = choices.get(0);
                if (choice.containsKey("message")) {
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    if (message.containsKey("content")) {
                        return (String) message.get("content");
                    }
                }
            }
        }
        return "抱歉，无法获取AI响应。";
    }
}