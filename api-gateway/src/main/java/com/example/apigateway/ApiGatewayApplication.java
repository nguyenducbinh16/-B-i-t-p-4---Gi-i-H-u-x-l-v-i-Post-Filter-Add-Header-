package com.example.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;


@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
        System.out.println("========================================");
        System.out.println("🚀 API Gateway đã khởi động thành công!");
        System.out.println("📌 Địa chỉ: http://localhost:8080");
        System.out.println("========================================");
        System.out.println("📋 Các route đã được cấu hình:");
        System.out.println("  ✅ /api/v1/customers/** → Customer Service (8081)");
        System.out.println("  ✅ /api/v1/products/**  → Product Service (8082)");
        System.out.println("  ✅ /api/v1/orders/**    → Order Service (8083)");
        System.out.println("========================================");
    }
}