package com.example.catalog.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class ProductEvent {
    
    @JsonProperty("event_type")
    private String eventType;
    
    @JsonProperty("product_id")
    private UUID productId;
    
    private String sku;
    private String name;
    private BigDecimal price;
    
    @JsonProperty("timestamp")
    private Instant timestamp;
    
    public ProductEvent() {
        this.timestamp = Instant.now();
    }
    
    public ProductEvent(String eventType, UUID productId, String sku, String name, BigDecimal price, Instant timestamp) {
        this.eventType = eventType;
        this.productId = productId;
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.timestamp = timestamp != null ? timestamp : Instant.now();
    }
}
