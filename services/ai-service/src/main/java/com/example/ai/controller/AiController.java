package com.example.ai.controller;

import com.example.ai.model.*;
import com.example.ai.service.ChatService;
import com.example.ai.service.EmbeddingService;
import com.example.ai.service.RagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI", description = "AI service API")
public class AiController {
    
    private final ChatService chatService;
    private final EmbeddingService embeddingService;
    private final RagService ragService;
    
    public AiController(ChatService chatService, EmbeddingService embeddingService, RagService ragService) {
        this.chatService = chatService;
        this.embeddingService = embeddingService;
        this.ragService = ragService;
    }
    
    @PostMapping("/chat")
    @Operation(summary = "Chat with AI", description = "Send messages to the AI chat service")
    public ResponseEntity<ChatMessage> chat(@Valid @RequestBody ChatRequest request) {
        ChatMessage response = chatService.generateResponse(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Streaming chat", description = "Stream chat responses from the AI service")
    public Flux<ChatMessage> chatStream(@Valid @RequestBody ChatRequest request) {
        return chatService.generateStreamingResponse(request);
    }
    
    @PostMapping("/embeddings")
    @Operation(summary = "Generate embeddings", description = "Generate vector embeddings for text")
    public ResponseEntity<EmbeddingResponse> generateEmbedding(@Valid @RequestBody EmbeddingRequest request) {
        EmbeddingResponse response = embeddingService.generateEmbedding(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/rag/query")
    @Operation(summary = "RAG query", description = "Query using Retrieval-Augmented Generation")
    public ResponseEntity<RagResponse> ragQuery(@Valid @RequestBody RagRequest request) {
        RagResponse response = ragService.query(request);
        return ResponseEntity.ok(response);
    }
}
