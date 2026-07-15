package com.example.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class LoggingFilterAdvanced implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilterAdvanced.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Tạo Request ID để theo dõi
        String requestId = UUID.randomUUID().toString().substring(0, 8);

        // Lưu thời gian bắt đầu
        long startTime = System.currentTimeMillis();

        // Lấy thông tin Request
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();
        String queryParams = exchange.getRequest().getURI().getQuery();
        String clientIp = exchange.getRequest().getRemoteAddress() != null
                ? exchange.getRequest().getRemoteAddress().getHostName()
                : "unknown";
        String userAgent = exchange.getRequest().getHeaders().getFirst("User-Agent");
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // ===== LOG TRƯỚC KHI XỬ LÝ =====
        logger.info("┌─────────────────────────────────────────────────────────");
        logger.info("│ 📨 REQUEST STARTED [{}]", requestId);
        logger.info("│    ⏰ Time: {}", timestamp);
        logger.info("│    🔗 Method: {}", method);
        logger.info("│    📍 Path: {}", path);
        if (queryParams != null) {
            logger.info("│    📄 Query Params: {}", queryParams);
        }
        logger.info("│    🌐 Client IP: {}", clientIp);
        logger.info("│    💻 User-Agent: {}", userAgent);
        logger.info("└─────────────────────────────────────────────────────────");

        // ===== GỌI REQUEST TIẾP TỤC =====
        // Sử dụng Mono để log sau khi request hoàn thành
        return chain.filter(exchange).then(
                Mono.fromRunnable(() -> {
                    // ===== LOG SAU KHI XỬ LÝ =====
                    long endTime = System.currentTimeMillis();
                    long duration = endTime - startTime;

                    // Lấy Response Status
                    int statusCode = exchange.getResponse().getStatusCode() != null
                            ? exchange.getResponse().getStatusCode().value()
                            : 0;

                    logger.info("┌─────────────────────────────────────────────────────────");
                    logger.info("│ ✅ REQUEST COMPLETED [{}]", requestId);
                    logger.info("│    ⏱️  Duration: {} ms", duration);
                    logger.info("│    📊 Status: {}", statusCode);
                    logger.info("└─────────────────────────────────────────────────────────");
                })
        );
    }

    @Override
    public int getOrder() {
        return -1;  // Chạy đầu tiên
    }
}