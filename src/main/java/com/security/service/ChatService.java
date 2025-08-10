package com.security.service;

import com.security.dto.ChatRequest;
import com.security.dto.ChatResponse;

public interface ChatService {
    
    ChatResponse sendMessage(ChatRequest request);
    
    String createStreamSession(ChatRequest request);
    
    String getStreamResponse(String sessionId);
}
