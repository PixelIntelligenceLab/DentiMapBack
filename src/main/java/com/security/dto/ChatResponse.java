package com.security.dto;

import java.time.LocalDateTime;

public class ChatResponse {
    
    private String message;
    private String role;
    private LocalDateTime timestamp;
    private boolean isStreaming;
    
    public ChatResponse() {}
    
    public ChatResponse(String message, String role, LocalDateTime timestamp, boolean isStreaming) {
        this.message = message;
        this.role = role;
        this.timestamp = timestamp;
        this.isStreaming = isStreaming;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public boolean isStreaming() {
        return isStreaming;
    }
    
    public void setStreaming(boolean streaming) {
        isStreaming = streaming;
    }
}
