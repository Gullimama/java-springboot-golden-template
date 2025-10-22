package com.example.ai.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class EmbeddingResponse {
    
    private String model;
    private String object;
    private List<Float> embedding;
    private Integer dimensions;
    
    // Constructors
    public EmbeddingResponse() {}
    
    public EmbeddingResponse(String model, String object, List<Float> embedding, Integer dimensions) {
        this.model = model;
        this.object = object;
        this.embedding = embedding;
        this.dimensions = dimensions;
    }
    
    // Getters and Setters
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
    
    public String getObject() {
        return object;
    }
    
    public void setObject(String object) {
        this.object = object;
    }
    
    public List<Float> getEmbedding() {
        return embedding;
    }
    
    public void setEmbedding(List<Float> embedding) {
        this.embedding = embedding;
    }
    
    public Integer getDimensions() {
        return dimensions;
    }
    
    public void setDimensions(Integer dimensions) {
        this.dimensions = dimensions;
    }
}
