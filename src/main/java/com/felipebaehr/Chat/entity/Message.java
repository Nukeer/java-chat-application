package com.felipebaehr.Chat.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "room_id", nullable = false)
    private UUID roomId;
    
    @Column(name = "sender_id", nullable = false)
    private UUID senderId;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageType type;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageStatus status;
    
    @CreationTimestamp
    @Column(name = "timestamp", nullable = false, updatable = false)
    private LocalDateTime timestamp;
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    // Builder pattern
    public static MessageBuilder builder() {
        return new MessageBuilder();
    }
    
    public static class MessageBuilder {
        private Message message = new Message();
        
        public MessageBuilder id(UUID id) {
            message.id = id;
            return this;
        }
        
        public MessageBuilder roomId(UUID roomId) {
            message.roomId = roomId;
            return this;
        }
        
        public MessageBuilder senderId(UUID senderId) {
            message.senderId = senderId;
            return this;
        }
        
        public MessageBuilder content(String content) {
            message.content = content;
            return this;
        }
        
        public MessageBuilder type(MessageType type) {
            message.type = type;
            return this;
        }
        
        public MessageBuilder status(MessageStatus status) {
            message.status = status;
            return this;
        }
        
        public MessageBuilder timestamp(LocalDateTime timestamp) {
            message.timestamp = timestamp;
            return this;
        }
        
        public Message build() {
            return message;
        }
    }
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", insertable = false, updatable = false)
    private Room room;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", insertable = false, updatable = false)
    private User sender;
    
    public UUID getId() {
        return id;
    }
    
    public UUID getRoomId() {
        return roomId;
    }
    
    public UUID getSenderId() {
        return senderId;
    }
    
    public String getContent() {
        return content;
    }
    
    public MessageType getType() {
        return type;
    }
    
    public MessageStatus getStatus() {
        return status;
    }
    
    public User getSender() {
        return sender;
    }
    
    public enum MessageType {
        CHAT, JOIN, LEAVE, TYPING
    }
    
    public enum MessageStatus {
        SENT, DELIVERED, READ
    }
}