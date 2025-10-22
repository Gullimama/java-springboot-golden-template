package com.example.ai.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class RagResponse {
    
    private String answer;
    private List<String> sources;
    private Double confidence;
    private Integer tokensUsed;
    private Long processingTimeMs;
    
    // Constructors
    public RagResponse() {}
    
    public RagResponse(String answer, List<String> sources, Double confidence, Integer tokensUsed, Long processingTimeMs) {
        this.answer = answer;
        this.sources = sources;
        this.confidence = confidence;
        this.tokensUsed = tokensUsed;
        this.processingTimeMs = processingTimeMs;
    }
    
    // Getters and Setters
    public String getAnswer() {
        return answer;
    }
    
    public void setAnswer(String answer) {
        this.answer = answer;
    }
    
    public List<String> getSources() {
        return sources;
    }
    
    public void setSources(List<String> sources) {
        this.sources = sources;
    }
    
    public Double getConfidence() {
        return confidence;
    }
    
    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }
    
    public Integer getTokensUsed() {
        return tokensUsed;
    }
    
    public void setTokensUsed(Integer tokensUsed) {
        this.tokensUsed = tokensUsed;
    }
    
    public Long getProcessingTimeMs() {
        return processingTimeMs;
    }
    
    public void setProcessingTimeMs(Long processingTimeMs) {
        this.processingTimeMs = processingTimeMs;
    }
}
