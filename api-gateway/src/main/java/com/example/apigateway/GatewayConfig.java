package com.example.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Route 1: Customer Service
                .route("customer-service-route", r -> r
                        .path("/api/v1/customers/**")
                        .uri("http://localhost:8081"))

                // Route 2: Product Service
                .route("product-service-route", r -> r
                        .path("/api/v1/products/**")
                        .uri("http://localhost:8082"))

                // Route 3: Order Service
                .route("order-service-route", r -> r
                        .path("/api/v1/orders/**")
                        .uri("http://localhost:8083"))

                .build();
    }
}