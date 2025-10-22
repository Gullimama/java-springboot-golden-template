package com.example.ai.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class ChatRequest {
    
    @Valid
    @NotEmpty
    @Size(max = 10, message = "Maximum 10 messages allowed")
    private List<ChatMessage> messages;
    
    private String model;
    private Double temperature;
    private Integer maxTokens;
    
    // Constructors
    public ChatRequest() {}
    
    public ChatRequest(List<ChatMessage> messages) {
        this.messages = messages;
    }
    
    public ChatRequest(List<ChatMessage> messages, String model, Double temperature, Integer maxTokens) {
        this.messages = messages;
        this.model = model;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
    }
    
    // Getters and Setters
    public List<ChatMessage> getMessages() {
        return messages;
    }
    
    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
    }
    
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
    
    public Double getTemperature() {
        return temperature;
    }
    
    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
    
    public Integer getMaxTokens() {
        return maxTokens;
    }
    
    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }
}
