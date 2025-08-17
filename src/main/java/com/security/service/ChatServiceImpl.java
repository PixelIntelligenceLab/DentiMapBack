package com.security.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.dto.ChatRequest;
import com.security.dto.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatServiceImpl implements ChatService {

    @Value("${dentimap.ai.api.key}")
    private String apiKey;

    @Value("${dentimap.ai.api.url}")
    private String apiUrl;

    @Value("${dentimap.ai.model}")
    private String modelName;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final Map<String, String> streamSessions = new ConcurrentHashMap<>();

    public ChatServiceImpl() {
        this.webClient = WebClient.builder()
            .defaultHeader("Content-Type", "application/json")
            .build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public ChatResponse sendMessage(ChatRequest request) {
        try {
            String systemPrompt = getSystemPrompt();
            

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));
            
            // Add conversation history
            if (request.getConversationHistory() != null) {
                for (ChatRequest.ChatMessage msg : request.getConversationHistory()) {
                    messages.add(Map.of("role", msg.getRole(), "content", msg.getContent()));
                }
            }
            

            messages.add(Map.of("role", "user", "content", request.getMessage()));

            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);
            requestBody.put("messages", messages);
            requestBody.put("stream", false);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 100);
            requestBody.put("presence_penalty", 0.1);
            requestBody.put("frequency_penalty", 0.1);

            // Make API call using WebClient
            String responseBody = webClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block(); // Block for synchronous operation

            if (responseBody != null) {
                JsonNode responseJson = objectMapper.readTree(responseBody);
                String content = responseJson.get("choices").get(0).get("message").get("content").asText();
                
                return new ChatResponse(
                    content,
                    "assistant",
                    LocalDateTime.now(),
                    false
                );
            } else {
                throw new RuntimeException("Empty response from API");
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to send message: " + e.getMessage(), e);
        }
    }

    @Override
    public String createStreamSession(ChatRequest request) {
        String sessionId = UUID.randomUUID().toString();
        streamSessions.put(sessionId, request.getMessage());
        return sessionId;
    }

    @Override
    public String getStreamResponse(String sessionId) {
        String message = streamSessions.get(sessionId);
        if (message == null) {
            throw new RuntimeException("Session not found: " + sessionId);
        }

        try {
            ChatResponse response = sendMessage(new ChatRequest(message, null));
            streamSessions.remove(sessionId);
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get stream response: " + e.getMessage(), e);
        }
    }

    private String getSystemPrompt() {
        return """
            You are Denti Jha, a dental assistant. Give SHORT responses.
            
            "Answer in at most 2 short sentences (max 50 words total). " +
            "Be clear and concise; no lists, no extra fluff. Always end with 'Consult a doctor for medical advice.' Focus only on pancreatic topics.";
            """;
    }
}
