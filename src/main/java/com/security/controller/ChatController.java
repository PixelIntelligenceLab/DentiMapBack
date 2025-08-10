package com.security.controller;

import com.security.dto.ApiResponse;
import com.security.dto.ChatRequest;
import com.security.dto.ChatResponse;
import com.security.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://127.0.0.1:3000", "http://localhost:3000/DentiMap"}, allowCredentials = "true")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/send")
    public ResponseEntity<ApiResponse> sendMessage(@Valid @RequestBody ChatRequest request, 
                                                  HttpServletRequest httpRequest) {
        try {
            // Check if user is authenticated
            if (httpRequest.getSession().getAttribute("SPRING_SECURITY_CONTEXT") == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Authentication required. Please login to use DentiJha."));
            }
            
            ChatResponse response = chatService.sendMessage(request);
            return ResponseEntity.ok(ApiResponse.success("Message sent successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to send message: " + e.getMessage()));
        }
    }

    @PostMapping("/stream")
    public ResponseEntity<ApiResponse> streamMessage(@Valid @RequestBody ChatRequest request,
                                                    HttpServletRequest httpRequest) {
        // Check if user is authenticated
        if (httpRequest.getSession().getAttribute("SPRING_SECURITY_CONTEXT") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required. Please login to use DentiJha."));
        }
        try {

            String sessionId = chatService.createStreamSession(request);
            Map<String, Object> responseData = Map.of(
                "sessionId", sessionId,
                "message", "Stream session created successfully"
            );
            return ResponseEntity.ok(ApiResponse.success("Stream session created", responseData));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to create stream session: " + e.getMessage()));
        }
    }

    @GetMapping("/stream/{sessionId}")
    public ResponseEntity<String> getStreamResponse(@PathVariable String sessionId,
                                                   HttpServletRequest httpRequest) {
        // Check if user is authenticated
        if (httpRequest.getSession().getAttribute("SPRING_SECURITY_CONTEXT") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Authentication required. Please login to use DentiJha.");
        }
        try {
            String response = chatService.getStreamResponse(sessionId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}
