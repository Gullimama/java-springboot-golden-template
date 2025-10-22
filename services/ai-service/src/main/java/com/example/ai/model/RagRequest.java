package com.example.ai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RagRequest {
    
    @NotBlank
    @Size(max = 1000, message = "Query must not exceed 1000 characters")
    private String query;
    
    private Integer maxResults;
    private Double similarityThreshold;
    private String model;
    
    // Constructors
    public RagRequest() {}
    
    public RagRequest(String query) {
        this.query = query;
    }
    
    public RagRequest(String query, Integer maxResults, Double similarityThreshold, String model) {
        this.query = query;
        this.maxResults = maxResults;
        this.similarityThreshold = similarityThreshold;
        this.model = model;
    }
    
    // Getters and Setters
    public String getQuery() {
        return query;
    }
    
    public void setQuery(String query) {
        this.query = query;
    }
    
    public Integer getMaxResults() {
        return maxResults;
    }
    
    public void setMaxResults(Integer maxResults) {
        this.maxResults = maxResults;
    }
    
    public Double getSimilarityThreshold() {
        return similarityThreshold;
    }
    
    public void setSimilarityThreshold(Double similarityThreshold) {
        this.similarityThreshold = similarityThreshold;
    }
    
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
}
