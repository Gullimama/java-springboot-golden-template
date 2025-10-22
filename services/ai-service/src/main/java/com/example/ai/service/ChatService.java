package com.example.ai.service;

import com.example.ai.model.ChatMessage;
import com.example.ai.model.ChatRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);
    
    private final ChatClient chatClient;
    
    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    
    public ChatMessage generateResponse(ChatRequest request) {
        logger.info("Generating chat response for {} messages", request.getMessages().size());
        
        long startTime = System.currentTimeMillis();
        
        try {
            List<Message> messages = new ArrayList<>();
            
            // Add system message if not present
            boolean hasSystemMessage = request.getMessages().stream()
                    .anyMatch(msg -> "system".equals(msg.getRole()));
            
            if (!hasSystemMessage) {
                messages.add(new SystemMessage("You are a helpful AI assistant for an e-commerce platform. " +
                        "You can help users with product information, order status, and general questions."));
            }
            
            // Convert chat messages to Spring AI messages
            for (ChatMessage chatMessage : request.getMessages()) {
                if ("user".equals(chatMessage.getRole())) {
                    messages.add(new UserMessage(chatMessage.getContent()));
                } else if ("assistant".equals(chatMessage.getRole())) {
                    messages.add(new org.springframework.ai.chat.messages.AssistantMessage(chatMessage.getContent()));
                } else if ("system".equals(chatMessage.getRole())) {
                    messages.add(new SystemMessage(chatMessage.getContent()));
                }
            }
            
            Prompt prompt = new Prompt(messages);
            ChatResponse response = chatClient.call(prompt);
            
            long processingTime = System.currentTimeMillis() - startTime;
            
            String content = response.getResult().getOutput().getContent();
            
            logger.info("Generated chat response in {}ms", processingTime);
            
            return ChatMessage.assistant(content);
            
        } catch (Exception e) {
            logger.error("Failed to generate chat response", e);
            throw new RuntimeException("Failed to generate chat response", e);
        }
    }
    
    public Flux<ChatMessage> generateStreamingResponse(ChatRequest request) {
        logger.info("Generating streaming chat response for {} messages", request.getMessages().size());
        
        try {
            List<Message> messages = new ArrayList<>();
            
            // Add system message if not present
            boolean hasSystemMessage = request.getMessages().stream()
                    .anyMatch(msg -> "system".equals(msg.getRole()));
            
            if (!hasSystemMessage) {
                messages.add(new SystemMessage("You are a helpful AI assistant for an e-commerce platform. " +
                        "You can help users with product information, order status, and general questions."));
            }
            
            // Convert chat messages to Spring AI messages
            for (ChatMessage chatMessage : request.getMessages()) {
                if ("user".equals(chatMessage.getRole())) {
                    messages.add(new UserMessage(chatMessage.getContent()));
                } else if ("assistant".equals(chatMessage.getRole())) {
                    messages.add(new org.springframework.ai.chat.messages.AssistantMessage(chatMessage.getContent()));
                } else if ("system".equals(chatMessage.getRole())) {
                    messages.add(new SystemMessage(chatMessage.getContent()));
                }
            }
            
            Prompt prompt = new Prompt(messages);
            
            return chatClient.stream(prompt)
                    .map(response -> {
                        String content = response.getResult().getOutput().getContent();
                        return ChatMessage.assistant(content);
                    });
            
        } catch (Exception e) {
            logger.error("Failed to generate streaming chat response", e);
            return Flux.error(new RuntimeException("Failed to generate streaming chat response", e));
        }
    }
}
