package com.example.catalog.repository;

import com.example.catalog.model.DocumentAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentAssetRepository extends JpaRepository<DocumentAsset, UUID> {
    
    List<DocumentAsset> findByProductId(UUID productId);
    
    void deleteByProductId(UUID productId);
}
