package com.example.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component  // 🔴 QUAN TRỌNG: Đánh dấu là Bean để Spring tự động nhận diện
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // ===== BƯỚC 1: Lấy thông tin Request =====
        // Lấy đường dẫn (Path) của Request
        String path = exchange.getRequest().getURI().getPath();

        // Lấy phương thức HTTP (GET, POST, PUT, DELETE...)
        String method = exchange.getRequest().getMethod().name();

        // Lấy địa chỉ IP của Client
        String clientIp = exchange.getRequest().getRemoteAddress() != null
                ? exchange.getRequest().getRemoteAddress().getHostName()
                : "unknown";

        // Lấy headers (nếu cần)
        String userAgent = exchange.getRequest().getHeaders().getFirst("User-Agent");

        // ===== BƯỚC 2: In log ra Console =====
        logger.info("========================================");
        logger.info("📝 INCOMING REQUEST:");
        logger.info("  ➜ Method: {}", method);
        logger.info("  ➜ Path: {}", path);
        logger.info("  ➜ Client IP: {}", clientIp);
        logger.info("  ➜ User-Agent: {}", userAgent);
        logger.info("  ➜ Full URL: {}", exchange.getRequest().getURI());
        logger.info("========================================");

        // ===== BƯỚC 3: Cho Request đi tiếp =====
        // Gọi chain.filter để tiếp tục xử lý request
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // Trả về thứ tự ưu tiên của Filter
        // Số càng nhỏ -> chạy càng sớm
        // -1: Chạy trước tất cả các filter khác
        return -1;
    }
}