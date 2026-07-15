package com.example.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.UUID;

@Component
public class CompleteLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(CompleteLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // ===== PRE-FILTER: LOG REQUEST =====
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        long startTime = System.currentTimeMillis();

        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();
        String clientIp = exchange.getRequest().getRemoteAddress() != null
                ? exchange.getRequest().getRemoteAddress().getHostName()
                : "unknown";

        logger.info("┌─────────────────────────────────────────────────────────");
        logger.info("│ 📨 REQUEST [{}] STARTED", requestId);
        logger.info("│    Method: {}", method);
        logger.info("│    Path: {}", path);
        logger.info("│    Client IP: {}", clientIp);
        logger.info("└─────────────────────────────────────────────────────────");

        return chain.filter(exchange).then(
                Mono.fromRunnable(() -> {
                    // ===== POST-FILTER: LOG RESPONSE & ADD HEADERS =====
                    long duration = System.currentTimeMillis() - startTime;
                    HttpStatus status = exchange.getResponse().getStatusCode() != null
                            ? exchange.getResponse().getStatusCode()
                            : HttpStatus.OK;

                    // Thêm headers
                    HttpHeaders headers = exchange.getResponse().getHeaders();
                    headers.add("X-System-Name", "Api-Gateway-System");
                    headers.add("X-Request-Id", requestId);
                    headers.add("X-Processing-Time", duration + "ms");
                    headers.add("X-Status-Code", String.valueOf(status.value()));

                    try {
                        String hostname = InetAddress.getLocalHost().getHostName();
                        headers.add("X-Server-Host", hostname);
                    } catch (UnknownHostException e) {
                        headers.add("X-Server-Host", "unknown");
                    }

                    // Log response
                    logger.info("┌─────────────────────────────────────────────────────────");
                    logger.info("│ ✅ REQUEST [{}] COMPLETED", requestId);
                    logger.info("│    Duration: {} ms", duration);
                    logger.info("│    Status: {}", status.value());
                    logger.info("│    Headers added: X-System-Name, X-Request-Id, X-Processing-Time");
                    logger.info("└─────────────────────────────────────────────────────────");
                })
        );
    }

    @Override
    public int getOrder() {
        return -1;
    }
}