package com.example.gateway.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/gateway")
@Tag(name = "Gateway", description = "API Gateway information")
public class GatewayController {
    
    @GetMapping("/health")
    @Operation(summary = "Gateway health check", description = "Check the health status of the API Gateway")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "api-gateway",
                "timestamp", System.currentTimeMillis()
        ));
    }
    
    @GetMapping("/info")
    @Operation(summary = "Gateway information", description = "Get information about the API Gateway")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of(
                "service", "api-gateway",
                "version", "1.0.0",
                "description", "API Gateway for microservices architecture",
                "endpoints", Map.of(
                        "products", "/api/v1/products",
                        "orders", "/api/v1/orders",
                        "ai", "/api/v1/ai",
                        "graphql", "/graphql"
                )
        ));
    }
}
