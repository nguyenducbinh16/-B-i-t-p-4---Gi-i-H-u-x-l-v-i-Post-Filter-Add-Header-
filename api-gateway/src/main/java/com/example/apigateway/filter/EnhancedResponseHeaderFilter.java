package com.example.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class EnhancedResponseHeaderFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(EnhancedResponseHeaderFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        // Generate Request ID để theo dõi
        String requestId = UUID.randomUUID().toString().substring(0, 8);

        // Lưu thời gian bắt đầu
        long startTime = System.currentTimeMillis();

        return chain.filter(exchange).then(
                Mono.fromRunnable(() -> {
                    ServerHttpResponse response = exchange.getResponse();
                    HttpHeaders headers = response.getHeaders();

                    // ===== 1. THÊM HEADER CƠ BẢN =====
                    headers.add("X-System-Name", "Api-Gateway-System");
                    headers.add("X-Powered-By", "Spring-Cloud-Gateway");
                    headers.add("X-Request-Id", requestId);

                    // ===== 2. THÊM HEADER THỜI GIAN =====
                    String timestamp = LocalDateTime.now()
                            .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    headers.add("X-Response-Time", timestamp);

                    // ===== 3. THÊM HEADER THỜI GIAN XỬ LÝ =====
                    long duration = System.currentTimeMillis() - startTime;
                    headers.add("X-Processing-Time", duration + "ms");

                    // ===== 4. THÊM HEADER SERVER INFO =====
                    try {
                        String hostname = InetAddress.getLocalHost().getHostName();
                        headers.add("X-Server-Host", hostname);
                    } catch (UnknownHostException e) {
                        headers.add("X-Server-Host", "unknown");
                    }

                    // ===== 5. THÊM HEADER STATUS =====
                    HttpStatus status = response.getStatusCode() != null
                            ? response.getStatusCode()
                            : HttpStatus.OK;
                    headers.add("X-Status-Code", String.valueOf(status.value()));

                    // ===== 6. THÊM HEADER CUSTOM =====
                    headers.add("X-API-Version", "v1.0.0");
                    headers.add("X-Environment", "Development");

                    // ===== LOG ĐỂ KIỂM TRA =====
                    logger.info("========================================");
                    logger.info("✅ RESPONSE HEADERS ADDED:");
                    logger.info("  ➜ X-System-Name: Api-Gateway-System");
                    logger.info("  ➜ X-Request-Id: {}", requestId);
                    logger.info("  ➜ X-Processing-Time: {}ms", duration);
                    logger.info("  ➜ X-Status-Code: {}", status.value());
                    logger.info("========================================");
                })
        );
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}