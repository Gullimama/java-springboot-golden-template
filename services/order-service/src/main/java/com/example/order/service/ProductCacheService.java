package com.example.order.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ProductCacheService {
    
    // In-memory cache for demo purposes
    // In production, this would be backed by Redis
    private final ConcurrentMap<UUID, ProductInfo> productCache = new ConcurrentHashMap<>();
    
    @Cacheable(value = "products", key = "#productId")
    public boolean productExists(UUID productId) {
        return productCache.containsKey(productId);
    }
    
    @Cacheable(value = "product-prices", key = "#productId")
    public BigDecimal getProductPrice(UUID productId) {
        ProductInfo productInfo = productCache.get(productId);
        if (productInfo == null) {
            throw new RuntimeException("Product not found in cache: " + productId);
        }
        return productInfo.getPrice();
    }
    
    public void updateProductCache(UUID productId, String name, BigDecimal price) {
        productCache.put(productId, new ProductInfo(name, price));
    }
    
    public void removeProductFromCache(UUID productId) {
        productCache.remove(productId);
    }
    
    // Inner class for product info
    private static class ProductInfo {
        private final String name;
        private final BigDecimal price;
        
        public ProductInfo(String name, BigDecimal price) {
            this.name = name;
            this.price = price;
        }
        
        public String getName() {
            return name;
        }
        
        public BigDecimal getPrice() {
            return price;
        }
    }
}
