package com.example.catalog.model;

import com.example.common.model.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

@Entity
@Table(name = "document_assets")
public class DocumentAsset extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;
    
    @NotBlank
    @Column(name = "object_key", nullable = false)
    private String objectKey;
    
    @NotBlank
    @Column(name = "content_type", nullable = false)
    private String contentType;
    
    @NotNull
    @Positive
    @Column(nullable = false)
    private Long size;
    
    // Constructors
    public DocumentAsset() {}
    
    public DocumentAsset(Product product, String objectKey, String contentType, Long size) {
        this.product = product;
        this.objectKey = objectKey;
        this.contentType = contentType;
        this.size = size;
    }
    
    // Getters and Setters
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
    }
    
    public String getObjectKey() {
        return objectKey;
    }
    
    public void setObjectKey(String objectKey) {
        this.objectKey = objectKey;
    }
    
    public String getContentType() {
        return contentType;
    }
    
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
    
    public Long getSize() {
        return size;
    }
    
    public void setSize(Long size) {
        this.size = size;
    }
}
