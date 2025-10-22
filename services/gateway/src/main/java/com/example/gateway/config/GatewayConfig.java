package com.example.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {
    
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Catalog Service Routes
                .route("catalog-service", r -> r
                        .path("/api/v1/products/**")
                        .uri("http://catalog-service:8080"))
                
                // Order Service Routes
                .route("order-service", r -> r
                        .path("/api/v1/orders/**")
                        .uri("http://order-service:8080"))
                
                // AI Service Routes
                .route("ai-service", r -> r
                        .path("/api/v1/ai/**")
                        .uri("http://ai-service:8080"))
                
                // GraphQL Route
                .route("graphql", r -> r
                        .path("/graphql")
                        .uri("http://catalog-service:8080"))
                
                // Swagger UI Routes
                .route("catalog-swagger", r -> r
                        .path("/catalog/swagger-ui/**")
                        .uri("http://catalog-service:8080/swagger-ui/"))
                
                .route("order-swagger", r -> r
                        .path("/order/swagger-ui/**")
                        .uri("http://order-service:8080/swagger-ui/"))
                
                .route("ai-swagger", r -> r
                        .path("/ai/swagger-ui/**")
                        .uri("http://ai-service:8080/swagger-ui/"))
                
                .build();
    }
}
