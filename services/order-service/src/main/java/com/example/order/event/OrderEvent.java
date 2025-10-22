package com.example.order.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class OrderEvent {
    
    @JsonProperty("event_type")
    private String eventType;
    
    @JsonProperty("order_id")
    private UUID orderId;
    
    @JsonProperty("user_id")
    private String userId;
    
    private String status;
    private BigDecimal totalPrice;
    
    @JsonProperty("timestamp")
    private Instant timestamp;
    
    public OrderEvent() {
        this.timestamp = Instant.now();
    }
    
    public OrderEvent(String eventType, UUID orderId, String userId, String status, BigDecimal totalPrice, Instant timestamp) {
        this.eventType = eventType;
        this.orderId = orderId;
        this.userId = userId;
        this.status = status;
        this.totalPrice = totalPrice;
        this.timestamp = timestamp != null ? timestamp : Instant.now();
    }
}
