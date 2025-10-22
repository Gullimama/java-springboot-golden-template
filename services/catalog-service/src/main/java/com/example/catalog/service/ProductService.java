package com.example.catalog.service;

import com.example.catalog.model.Product;
import com.example.catalog.repository.ProductRepository;
import com.example.common.exception.ResourceNotFoundException;
import com.example.common.exception.ValidationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    private final ProductEventPublisher eventPublisher;
    
    public ProductService(ProductRepository productRepository, ProductEventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.eventPublisher = eventPublisher;
    }
    
    @Transactional(readOnly = true)
    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }
    
    @Transactional(readOnly = true)
    public Product findById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }
    
    @Transactional(readOnly = true)
    public Product findBySku(String sku) {
        return productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with sku: " + sku));
    }
    
    @Transactional(readOnly = true)
    public Page<Product> searchProducts(String query, Pageable pageable) {
        return productRepository.searchProducts(query, pageable);
    }
    
    @Transactional(readOnly = true)
    public Page<Product> findByPriceRange(java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, Pageable pageable) {
        return productRepository.findByPriceRange(minPrice, maxPrice, pageable);
    }
    
    public Product create(Product product) {
        if (productRepository.existsBySku(product.getSku())) {
            throw new ValidationException("Product with SKU " + product.getSku() + " already exists");
        }
        
        Product savedProduct = productRepository.save(product);
        eventPublisher.publishProductCreated(savedProduct);
        return savedProduct;
    }
    
    public Product update(UUID id, Product product) {
        Product existingProduct = findById(id);
        
        // Check if SKU is being changed and if new SKU already exists
        if (!existingProduct.getSku().equals(product.getSku()) && 
            productRepository.existsBySku(product.getSku())) {
            throw new ValidationException("Product with SKU " + product.getSku() + " already exists");
        }
        
        existingProduct.setSku(product.getSku());
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setTags(product.getTags());
        
        Product updatedProduct = productRepository.save(existingProduct);
        eventPublisher.publishProductUpdated(updatedProduct);
        return updatedProduct;
    }
    
    public void delete(UUID id) {
        Product product = findById(id);
        productRepository.delete(product);
        eventPublisher.publishProductDeleted(product);
    }
}
