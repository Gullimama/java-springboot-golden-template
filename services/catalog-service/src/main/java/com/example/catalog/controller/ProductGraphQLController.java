package com.example.catalog.controller;

import com.example.catalog.model.Product;
import com.example.catalog.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.UUID;

@Controller
public class ProductGraphQLController {
    
    private final ProductService productService;
    
    public ProductGraphQLController(ProductService productService) {
        this.productService = productService;
    }
    
    @QueryMapping
    public Product productById(@Argument UUID id) {
        return productService.findById(id);
    }
    
    @QueryMapping
    public Product productBySku(@Argument String sku) {
        return productService.findBySku(sku);
    }
    
    @QueryMapping
    public Page<Product> products(@Argument Integer page, @Argument Integer size) {
        PageRequest pageRequest = PageRequest.of(page != null ? page : 0, size != null ? size : 20);
        return productService.findAll(pageRequest);
    }
    
    @QueryMapping
    public Page<Product> searchProducts(@Argument String query, @Argument Integer page, @Argument Integer size) {
        PageRequest pageRequest = PageRequest.of(page != null ? page : 0, size != null ? size : 20);
        return productService.searchProducts(query, pageRequest);
    }
    
    @QueryMapping
    public Page<Product> productsByPriceRange(
            @Argument BigDecimal minPrice, 
            @Argument BigDecimal maxPrice, 
            @Argument Integer page, 
            @Argument Integer size) {
        PageRequest pageRequest = PageRequest.of(page != null ? page : 0, size != null ? size : 20);
        return productService.findByPriceRange(minPrice, maxPrice, pageRequest);
    }
    
    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Product product = new Product(
                input.sku(),
                input.name(),
                input.description(),
                input.price(),
                input.tags()
        );
        return productService.create(product);
    }
    
    @MutationMapping
    public Product updateProduct(@Argument UUID id, @Argument ProductInput input) {
        Product product = new Product(
                input.sku(),
                input.name(),
                input.description(),
                input.price(),
                input.tags()
        );
        return productService.update(id, product);
    }
    
    @MutationMapping
    public Boolean deleteProduct(@Argument UUID id) {
        productService.delete(id);
        return true;
    }
    
    // Input DTO
    public record ProductInput(
            String sku,
            String name,
            String description,
            BigDecimal price,
            java.util.List<String> tags
    ) {}
}
