package com.example.order.event;

import com.example.order.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderEventPublisher.class);
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    public OrderEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    
    public void publishOrderCreated(Order order) {
        try {
            OrderEvent event = OrderEvent.builder()
                    .eventType("ORDER_CREATED")
                    .orderId(order.getId())
                    .userId(order.getUserId())
                    .status(order.getStatus().name())
                    .totalPrice(order.getTotalPrice())
                    .build();
            
            kafkaTemplate.send("order.created.v1", event);
            logger.info("Published order created event for order: {}", order.getId());
        } catch (Exception e) {
            logger.error("Failed to publish order created event", e);
        }
    }
    
    public void publishOrderConfirmed(Order order) {
        try {
            OrderEvent event = OrderEvent.builder()
                    .eventType("ORDER_CONFIRMED")
                    .orderId(order.getId())
                    .userId(order.getUserId())
                    .status(order.getStatus().name())
                    .totalPrice(order.getTotalPrice())
                    .build();
            
            kafkaTemplate.send("order.confirmed.v1", event);
            logger.info("Published order confirmed event for order: {}", order.getId());
        } catch (Exception e) {
            logger.error("Failed to publish order confirmed event", e);
        }
    }
    
    public void publishOrderCancelled(Order order) {
        try {
            OrderEvent event = OrderEvent.builder()
                    .eventType("ORDER_CANCELLED")
                    .orderId(order.getId())
                    .userId(order.getUserId())
                    .status(order.getStatus().name())
                    .totalPrice(order.getTotalPrice())
                    .build();
            
            kafkaTemplate.send("order.cancelled.v1", event);
            logger.info("Published order cancelled event for order: {}", order.getId());
        } catch (Exception e) {
            logger.error("Failed to publish order cancelled event", e);
        }
    }
    
    public void publishOrderDeleted(Order order) {
        try {
            OrderEvent event = OrderEvent.builder()
                    .eventType("ORDER_DELETED")
                    .orderId(order.getId())
                    .userId(order.getUserId())
                    .status(order.getStatus().name())
                    .totalPrice(order.getTotalPrice())
                    .build();
            
            kafkaTemplate.send("order.deleted.v1", event);
            logger.info("Published order deleted event for order: {}", order.getId());
        } catch (Exception e) {
            logger.error("Failed to publish order deleted event", e);
        }
    }
}
