package com.felipebaehr.Chat.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class OnlineUserDTO {
    
    private UUID userId;
    private String email;
    private String name;
    private LocalDateTime connectedAt;
    private String sessionId;
    
    public OnlineUserDTO() {}
    
    public OnlineUserDTO(UUID userId, String email, String name, LocalDateTime connectedAt, String sessionId) {
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.connectedAt = connectedAt;
        this.sessionId = sessionId;
    }
    
    // Getters e Setters
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public LocalDateTime getConnectedAt() {
        return connectedAt;
    }
    
    public void setConnectedAt(LocalDateTime connectedAt) {
        this.connectedAt = connectedAt;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}