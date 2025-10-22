package com.example.ai.service;

import com.example.ai.model.EmbeddingRequest;
import com.example.ai.model.EmbeddingResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest as SpringAiEmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse as SpringAiEmbeddingResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmbeddingService.class);
    
    private final EmbeddingModel embeddingModel;
    
    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }
    
    public EmbeddingResponse generateEmbedding(EmbeddingRequest request) {
        logger.info("Generating embedding for text: {}", request.getText().substring(0, Math.min(100, request.getText().length())));
        
        long startTime = System.currentTimeMillis();
        
        try {
            SpringAiEmbeddingRequest springRequest = new SpringAiEmbeddingRequest(
                    List.of(request.getText()),
                    null
            );
            
            SpringAiEmbeddingResponse response = embeddingModel.call(springRequest);
            
            long processingTime = System.currentTimeMillis() - startTime;
            
            List<Float> embedding = response.getResult().getOutput();
            
            EmbeddingResponse embeddingResponse = new EmbeddingResponse(
                    request.getModel() != null ? request.getModel() : "text-embedding-ada-002",
                    "embedding",
                    embedding,
                    embedding.size()
            );
            
            logger.info("Generated embedding with {} dimensions in {}ms", embedding.size(), processingTime);
            
            return embeddingResponse;
            
        } catch (Exception e) {
            logger.error("Failed to generate embedding", e);
            throw new RuntimeException("Failed to generate embedding", e);
        }
    }
}
