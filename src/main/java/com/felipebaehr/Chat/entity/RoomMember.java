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
@Table(name = "room_members")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomMember {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "room_id", nullable = false)
    private UUID roomId;
    
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    @CreationTimestamp
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;
    
    @UpdateTimestamp
    @Column(name = "last_active", nullable = false)
    private LocalDateTime lastActive;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", insertable = false, updatable = false)
    private Room room;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    // Getters and setters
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
    
    public Room getRoom() {
        return room;
    }
    
    public void setRoom(Room room) {
        this.room = room;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
     
    // Builder pattern
    public static RoomMemberBuilder builder() {
        return new RoomMemberBuilder();
    }
    
    public static class RoomMemberBuilder {
        private RoomMember roomMember = new RoomMember();
        
        public RoomMemberBuilder id(UUID id) {
            roomMember.id = id;
            return this;
        }
        
        public RoomMemberBuilder roomId(UUID roomId) {
            roomMember.roomId = roomId;
            return this;
        }
        
        public RoomMemberBuilder userId(UUID userId) {
            roomMember.userId = userId;
            return this;
        }
        
        public RoomMemberBuilder joinedAt(LocalDateTime joinedAt) {
            roomMember.joinedAt = joinedAt;
            return this;
        }
        
        public RoomMemberBuilder lastActive(LocalDateTime lastActive) {
            roomMember.lastActive = lastActive;
            return this;
        }
        
        public RoomMemberBuilder room(Room room) {
            roomMember.room = room;
            return this;
        }
        
        public RoomMemberBuilder user(User user) {
            roomMember.user = user;
            return this;
        }
        
        public RoomMember build() {
            return roomMember;
        }
    }
}