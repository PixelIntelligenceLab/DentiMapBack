package com.security.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Component
public class ApplicationInfoContributor implements InfoContributor {

    @Override
    public void contribute(Info.Builder builder) {
        Map<String, Object> appInfo = new HashMap<>();
        
        // Application details
        appInfo.put("name", "DentiMap Backend");
        appInfo.put("description", "Spring Boot backend for DentiMap platform with AI chat capabilities");
        appInfo.put("version", "1.0.0");
        appInfo.put("environment", "Development");
        
        // Build information
        Map<String, Object> buildInfo = new HashMap<>();
        buildInfo.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        buildInfo.put("java.version", System.getProperty("java.version"));
        buildInfo.put("spring.boot.version", "3.2.0");
        
        // Features
        Map<String, Object> features = new HashMap<>();
        features.put("authentication", "JWT + OAuth2");
        features.put("database", "MySQL with JPA");
        features.put("email", "SMTP integration");
        features.put("ai.chat", "DentiJha integration");
        features.put("security", "Spring Security");
        
        appInfo.put("build", buildInfo);
        appInfo.put("features", features);
        
        builder.withDetail("application", appInfo);
    }
}
