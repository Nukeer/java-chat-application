package com.felipebaehr.Chat.dto;

import com.felipebaehr.Chat.entity.Message.MessageType;

import java.time.LocalDateTime;
import java.util.UUID;

public class ChatMessageDTO {
    
    private UUID id;
    private UUID roomId;
    private String senderEmail;
    private String senderName;
    private String content;
    private MessageType type;
    private LocalDateTime timestamp;
    
    public ChatMessageDTO() {}
    
    public ChatMessageDTO(UUID id, UUID roomId, String senderEmail, String senderName, 
                         String content, MessageType type, LocalDateTime timestamp) {
        this.id = id;
        this.roomId = roomId;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
        this.content = content;
        this.type = type;
        this.timestamp = timestamp;
    }
    
    // Getters e Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getRoomId() {
        return roomId;
    }
    
    public void setRoomId(UUID roomId) {
        this.roomId = roomId;
    }
    
    public String getSenderEmail() {
        return senderEmail;
    }
    
    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }
    
    public String getSenderName() {
        return senderName;
    }
    
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public MessageType getType() {
        return type;
    }
    
    public void setType(MessageType type) {
        this.type = type;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}