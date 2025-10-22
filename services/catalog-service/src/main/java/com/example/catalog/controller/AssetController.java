package com.example.catalog.controller;

import com.example.catalog.model.DocumentAsset;
import com.example.catalog.model.Product;
import com.example.catalog.service.AssetService;
import com.example.catalog.service.ProductService;
import io.minio.GetPresignedUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/assets")
@Tag(name = "Assets", description = "Asset management API")
public class AssetController {
    
    private final AssetService assetService;
    private final ProductService productService;
    private final MinioClient minioClient;
    
    public AssetController(AssetService assetService, ProductService productService, MinioClient minioClient) {
        this.assetService = assetService;
        this.productService = productService;
        this.minioClient = minioClient;
    }
    
    @PostMapping("/upload-url")
    @Operation(summary = "Get upload URL", description = "Get a pre-signed URL for uploading an asset")
    public ResponseEntity<UploadUrlResponse> getUploadUrl(
            @RequestParam UUID productId,
            @RequestParam String fileName,
            @RequestParam String contentType) {
        
        Product product = productService.findById(productId);
        String objectKey = "products/" + productId + "/" + fileName;
        
        try {
            String uploadUrl = minioClient.getPresignedUrl(
                    GetPresignedUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket("catalog-assets")
                            .object(objectKey)
                            .expiry(Duration.ofMinutes(10))
                            .build()
            );
            
            return ResponseEntity.ok(new UploadUrlResponse(uploadUrl, objectKey));
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate upload URL", e);
        }
    }
    
    @PostMapping("/confirm-upload")
    @Operation(summary = "Confirm upload", description = "Confirm asset upload and create metadata")
    public ResponseEntity<DocumentAsset> confirmUpload(
            @RequestParam UUID productId,
            @RequestParam String objectKey,
            @RequestParam String contentType,
            @RequestParam Long size) {
        
        Product product = productService.findById(productId);
        DocumentAsset asset = new DocumentAsset(product, objectKey, contentType, size);
        DocumentAsset savedAsset = assetService.save(asset);
        
        return ResponseEntity.ok(savedAsset);
    }
    
    @GetMapping("/{assetId}/download-url")
    @Operation(summary = "Get download URL", description = "Get a pre-signed URL for downloading an asset")
    public ResponseEntity<DownloadUrlResponse> getDownloadUrl(@PathVariable UUID assetId) {
        DocumentAsset asset = assetService.findById(assetId);
        
        try {
            String downloadUrl = minioClient.getPresignedUrl(
                    GetPresignedUrlArgs.builder()
                            .method(Method.GET)
                            .bucket("catalog-assets")
                            .object(asset.getObjectKey())
                            .expiry(Duration.ofMinutes(10))
                            .build()
            );
            
            return ResponseEntity.ok(new DownloadUrlResponse(downloadUrl));
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate download URL", e);
        }
    }
    
    @DeleteMapping("/{assetId}")
    @Operation(summary = "Delete asset", description = "Delete an asset and its metadata")
    public ResponseEntity<Void> deleteAsset(@PathVariable UUID assetId) {
        assetService.delete(assetId);
        return ResponseEntity.noContent().build();
    }
    
    // Response DTOs
    public record UploadUrlResponse(String uploadUrl, String objectKey) {}
    public record DownloadUrlResponse(String downloadUrl) {}
}
