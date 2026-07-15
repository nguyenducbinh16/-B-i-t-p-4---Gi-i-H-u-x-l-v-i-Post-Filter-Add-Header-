package com.example.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class ResponseHeaderFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(ResponseHeaderFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        // ===== GỌI REQUEST TIẾP TỤC =====
        return chain.filter(exchange).then(
                Mono.fromRunnable(() -> {
                    // ===== POST-FILTER: THÊM HEADER VÀO RESPONSE =====

                    // Lấy Response Headers
                    HttpHeaders headers = exchange.getResponse().getHeaders();

                    // Thêm Header X-System-Name
                    headers.add("X-System-Name", "Api-Gateway-System");

                    // Thêm Header X-Powered-By
                    headers.add("X-Powered-By", "Spring-Cloud-Gateway");

                    // Thêm Header X-Response-Time (thời gian xử lý)
                    String responseTime = String.valueOf(System.currentTimeMillis());
                    headers.add("X-Response-Time", responseTime);

                    // Log để kiểm tra
                    logger.info("✅ Added headers to response: X-System-Name, X-Powered-By");
                    logger.info("📤 Response Headers: {}", headers);
                })
        );
    }

    @Override
    public int getOrder() {
        // Chạy sau các filter khác để đảm bảo response đã được tạo
        return Ordered.LOWEST_PRECEDENCE - 1;
    }
}