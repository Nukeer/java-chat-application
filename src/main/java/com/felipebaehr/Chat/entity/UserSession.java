package com.felipebaehr.Chat.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_sessions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    @Column(name = "session_id", nullable = false, length = 255)
    private String sessionId;
    
    @CreationTimestamp
    @Column(name = "connected_at", nullable = false, updatable = false)
    private LocalDateTime connectedAt;
    
    @UpdateTimestamp
    @Column(name = "disconnected_at")
    private LocalDateTime disconnectedAt;
    
    public LocalDateTime getDisconnectedAt() {
        return disconnectedAt;
    }
    
    public void setDisconnectedAt(LocalDateTime disconnectedAt) {
        this.disconnectedAt = disconnectedAt;
    }
    
    public LocalDateTime getLastActive() {
        return disconnectedAt != null ? disconnectedAt : connectedAt;
    }
    
    public void setLastActive(LocalDateTime lastActive) {
        this.disconnectedAt = lastActive;
    }
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SessionStatus status;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public LocalDateTime getConnectedAt() {
        return connectedAt;
    }
    
    public void setConnectedAt(LocalDateTime connectedAt) {
        this.connectedAt = connectedAt;
    }
    
    public SessionStatus getStatus() {
        return status;
    }
    
    public void setStatus(SessionStatus status) {
        this.status = status;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public enum SessionStatus {
        ONLINE, AWAY, OFFLINE
    }
    
    // Builder pattern
    public static UserSessionBuilder builder() {
        return new UserSessionBuilder();
    }
    
    public static class UserSessionBuilder {
        private UserSession session = new UserSession();
        
        public UserSessionBuilder id(UUID id) {
            session.id = id;
            return this;
        }
        
        public UserSessionBuilder userId(UUID userId) {
            session.userId = userId;
            return this;
        }
        
        public UserSessionBuilder sessionId(String sessionId) {
            session.sessionId = sessionId;
            return this;
        }
        
        public UserSessionBuilder connectedAt(LocalDateTime connectedAt) {
            session.connectedAt = connectedAt;
            return this;
        }
        
        public UserSessionBuilder disconnectedAt(LocalDateTime disconnectedAt) {
            session.disconnectedAt = disconnectedAt;
            return this;
        }
        
        public UserSessionBuilder status(SessionStatus status) {
            session.status = status;
            return this;
        }
        
        public UserSession build() {
            return session;
        }
    }
}