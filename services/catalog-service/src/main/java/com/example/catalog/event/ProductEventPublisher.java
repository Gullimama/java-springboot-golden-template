package com.example.catalog.event;

import com.example.catalog.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ProductEventPublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductEventPublisher.class);
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    public ProductEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    
    public void publishProductCreated(Product product) {
        try {
            ProductEvent event = ProductEvent.builder()
                    .eventType("PRODUCT_CREATED")
                    .productId(product.getId())
                    .sku(product.getSku())
                    .name(product.getName())
                    .price(product.getPrice())
                    .build();
            
            kafkaTemplate.send("catalog.product.created.v1", event);
            logger.info("Published product created event for product: {}", product.getId());
        } catch (Exception e) {
            logger.error("Failed to publish product created event", e);
        }
    }
    
    public void publishProductUpdated(Product product) {
        try {
            ProductEvent event = ProductEvent.builder()
                    .eventType("PRODUCT_UPDATED")
                    .productId(product.getId())
                    .sku(product.getSku())
                    .name(product.getName())
                    .price(product.getPrice())
                    .build();
            
            kafkaTemplate.send("catalog.product.updated.v1", event);
            logger.info("Published product updated event for product: {}", product.getId());
        } catch (Exception e) {
            logger.error("Failed to publish product updated event", e);
        }
    }
    
    public void publishProductDeleted(Product product) {
        try {
            ProductEvent event = ProductEvent.builder()
                    .eventType("PRODUCT_DELETED")
                    .productId(product.getId())
                    .sku(product.getSku())
                    .name(product.getName())
                    .price(product.getPrice())
                    .build();
            
            kafkaTemplate.send("catalog.product.deleted.v1", event);
            logger.info("Published product deleted event for product: {}", product.getId());
        } catch (Exception e) {
            logger.error("Failed to publish product deleted event", e);
        }
    }
}
