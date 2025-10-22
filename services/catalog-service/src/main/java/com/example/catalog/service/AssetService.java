package com.example.catalog.service;

import com.example.catalog.model.DocumentAsset;
import com.example.catalog.repository.DocumentAssetRepository;
import com.example.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AssetService {
    
    private final DocumentAssetRepository assetRepository;
    
    public AssetService(DocumentAssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }
    
    @Transactional(readOnly = true)
    public DocumentAsset findById(UUID id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found with id: " + id));
    }
    
    @Transactional(readOnly = true)
    public List<DocumentAsset> findByProductId(UUID productId) {
        return assetRepository.findByProductId(productId);
    }
    
    public DocumentAsset save(DocumentAsset asset) {
        return assetRepository.save(asset);
    }
    
    public void delete(UUID id) {
        DocumentAsset asset = findById(id);
        assetRepository.delete(asset);
    }
    
    public void deleteByProductId(UUID productId) {
        assetRepository.deleteByProductId(productId);
    }
}
