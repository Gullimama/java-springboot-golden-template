package com.example.order.service;

import com.example.order.model.Order;
import com.example.order.model.OrderItem;
import com.example.order.model.OrderStatus;
import com.example.order.repository.OrderRepository;
import com.example.common.exception.ResourceNotFoundException;
import com.example.common.exception.ValidationException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final OrderEventPublisher eventPublisher;
    private final ProductCacheService productCacheService;
    
    public OrderService(OrderRepository orderRepository, 
                       OrderEventPublisher eventPublisher,
                       ProductCacheService productCacheService) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
        this.productCacheService = productCacheService;
    }
    
    @Transactional(readOnly = true)
    public Page<Order> findAll(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }
    
    @Transactional(readOnly = true)
    public Order findById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }
    
    @Transactional(readOnly = true)
    public Page<Order> findByUserId(String userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable);
    }
    
    @Transactional(readOnly = true)
    public List<Order> findByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    public Order create(Order order) {
        // Validate products exist and get current prices
        for (OrderItem item : order.getItems()) {
            if (!productCacheService.productExists(item.getProductId())) {
                throw new ValidationException("Product not found: " + item.getProductId());
            }
            // Update price from cache
            item.setUnitPrice(productCacheService.getProductPrice(item.getProductId()));
        }
        
        // Recalculate total price
        order.setTotalPrice(order.calculateTotalPrice());
        
        Order savedOrder = orderRepository.save(order);
        eventPublisher.publishOrderCreated(savedOrder);
        return savedOrder;
    }
    
    @CacheEvict(value = "orders", key = "#id")
    public Order confirm(UUID id) {
        Order order = findById(id);
        order.confirm();
        Order updatedOrder = orderRepository.save(order);
        eventPublisher.publishOrderConfirmed(updatedOrder);
        return updatedOrder;
    }
    
    @CacheEvict(value = "orders", key = "#id")
    public Order cancel(UUID id) {
        Order order = findById(id);
        order.cancel();
        Order updatedOrder = orderRepository.save(order);
        eventPublisher.publishOrderCancelled(updatedOrder);
        return updatedOrder;
    }
    
    @CacheEvict(value = "orders", key = "#id")
    public void delete(UUID id) {
        Order order = findById(id);
        orderRepository.delete(order);
        eventPublisher.publishOrderDeleted(order);
    }
}
