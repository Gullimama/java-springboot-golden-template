package com.example.gateway.filter;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import io.github.bucket4j.Bandwidth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter implements GlobalFilter, Ordered {
    
    private static final Logger logger = LoggerFactory.getLogger(RateLimitingFilter.class);
    
    // Rate limiting configuration
    private static final int REQUESTS_PER_MINUTE = 100;
    private static final int BURST_CAPACITY = 200;
    
    // In-memory bucket storage (in production, use Redis)
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        
        // Get client identifier (IP address or user ID)
        String clientId = getClientIdentifier(request);
        
        // Get or create bucket for client
        Bucket bucket = buckets.computeIfAbsent(clientId, this::createBucket);
        
        // Check if request is allowed
        if (bucket.tryConsume(1)) {
            logger.debug("Request allowed for client: {}", clientId);
            return chain.filter(exchange);
        } else {
            logger.warn("Rate limit exceeded for client: {}", clientId);
            response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            response.getHeaders().add("X-Rate-Limit-Remaining", "0");
            response.getHeaders().add("X-Rate-Limit-Reset", String.valueOf(System.currentTimeMillis() + 60000));
            return response.setComplete();
        }
    }
    
    private String getClientIdentifier(ServerHttpRequest request) {
        // Try to get user ID from header first
        String userId = request.getHeaders().getFirst("X-User-Id");
        if (userId != null && !userId.isEmpty()) {
            return "user:" + userId;
        }
        
        // Fall back to IP address
        String clientIp = request.getRemoteAddress() != null ? 
                request.getRemoteAddress().getAddress().getHostAddress() : "unknown";
        return "ip:" + clientIp;
    }
    
    private Bucket createBucket(String clientId) {
        return Bucket4j.builder()
                .addLimit(Bandwidth.classic(REQUESTS_PER_MINUTE, Refill.intervally(REQUESTS_PER_MINUTE, Duration.ofMinutes(1))))
                .addLimit(Bandwidth.classic(BURST_CAPACITY, Refill.intervally(BURST_CAPACITY, Duration.ofMinutes(1))))
                .build();
    }
    
    @Override
    public int getOrder() {
        return -50; // After authentication
    }
}
