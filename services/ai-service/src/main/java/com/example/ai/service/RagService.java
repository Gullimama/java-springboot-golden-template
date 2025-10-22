package com.example.ai.service;

import com.example.ai.model.RagRequest;
import com.example.ai.model.RagResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {
    
    private static final Logger logger = LoggerFactory.getLogger(RagService.class);
    
    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    
    public RagService(ChatClient chatClient, VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }
    
    public RagResponse query(RagRequest request) {
        logger.info("Processing RAG query: {}", request.getQuery());
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Search for relevant documents
            SearchRequest searchRequest = SearchRequest.query(request.getQuery())
                    .withTopK(request.getMaxResults() != null ? request.getMaxResults() : 5)
                    .withSimilarityThreshold(request.getSimilarityThreshold() != null ? 
                            request.getSimilarityThreshold() : 0.7);
            
            List<org.springframework.ai.document.Document> documents = vectorStore.similaritySearch(searchRequest);
            
            if (documents.isEmpty()) {
                return new RagResponse(
                        "I couldn't find any relevant information to answer your question.",
                        List.of(),
                        0.0,
                        0,
                        System.currentTimeMillis() - startTime
                );
            }
            
            // Build context from retrieved documents
            String context = documents.stream()
                    .map(doc -> doc.getContent())
                    .collect(Collectors.joining("\n\n"));
            
            // Create prompt with context
            String systemPrompt = "You are a helpful AI assistant. Use the following context to answer the user's question. " +
                    "If the context doesn't contain enough information to answer the question, say so. " +
                    "Always cite the sources when possible.\n\nContext:\n" + context;
            
            String userPrompt = "Question: " + request.getQuery();
            
            Prompt prompt = new Prompt(List.of(
                    new SystemMessage(systemPrompt),
                    new UserMessage(userPrompt)
            ));
            
            ChatResponse response = chatClient.call(prompt);
            String answer = response.getResult().getOutput().getContent();
            
            // Extract sources
            List<String> sources = documents.stream()
                    .map(doc -> doc.getMetadata().getOrDefault("source", "Unknown").toString())
                    .distinct()
                    .collect(Collectors.toList());
            
            long processingTime = System.currentTimeMillis() - startTime;
            
            // Calculate confidence based on similarity scores
            double confidence = documents.stream()
                    .mapToDouble(doc -> doc.getMetadata().getOrDefault("similarity", 0.0).toString().equals("") ? 0.0 : 
                            Double.parseDouble(doc.getMetadata().getOrDefault("similarity", 0.0).toString()))
                    .average()
                    .orElse(0.0);
            
            logger.info("Processed RAG query in {}ms with {} documents", processingTime, documents.size());
            
            return new RagResponse(
                    answer,
                    sources,
                    confidence,
                    estimateTokens(answer),
                    processingTime
            );
            
        } catch (Exception e) {
            logger.error("Failed to process RAG query", e);
            throw new RuntimeException("Failed to process RAG query", e);
        }
    }
    
    private int estimateTokens(String text) {
        // Simple token estimation: roughly 4 characters per token
        return text.length() / 4;
    }
}
