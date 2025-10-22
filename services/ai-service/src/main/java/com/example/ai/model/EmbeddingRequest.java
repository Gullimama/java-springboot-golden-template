package com.example.ai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmbeddingRequest {
    
    @NotBlank
    @Size(max = 8192, message = "Text must not exceed 8192 characters")
    private String text;
    
    private String model;
    
    // Constructors
    public EmbeddingRequest() {}
    
    public EmbeddingRequest(String text) {
        this.text = text;
    }
    
    public EmbeddingRequest(String text, String model) {
        this.text = text;
        this.model = model;
    }
    
    // Getters and Setters
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
}
