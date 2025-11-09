package com.felipebaehr.Chat.dto;

import com.felipebaehr.Chat.entity.RoomMember;

import java.time.LocalDateTime;
import java.util.UUID;

public class RoomMemberDTO {
    
    private UUID id;
    private UUID roomId;
    private UUID userId;
    private String userEmail;
    private String userName;
    private LocalDateTime joinedAt;
    private LocalDateTime lastActive;
    private boolean online;
    
    public RoomMemberDTO() {}
    
    public RoomMemberDTO(UUID id, UUID roomId, UUID userId, String userEmail, String userName,
                        LocalDateTime joinedAt, LocalDateTime lastActive, boolean online) {
        this.id = id;
        this.roomId = roomId;
        this.userId = userId;
        this.userEmail = userEmail;
        this.userName = userName;
        this.joinedAt = joinedAt;
        this.lastActive = lastActive;
        this.online = online;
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
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public String getUserEmail() {
        return userEmail;
    }
    
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
    
    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
    
    public LocalDateTime getLastActive() {
        return lastActive;
    }
    
    public void setLastActive(LocalDateTime lastActive) {
        this.lastActive = lastActive;
    }
    
    public boolean isOnline() {
        return online;
    }
    
    public void setOnline(boolean online) {
        this.online = online;
    }
}