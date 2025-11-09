package com.felipebaehr.Chat.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "rooms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Room {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomType type;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private User createdByUser;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<RoomMember> members = new ArrayList<>();
    
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Message> messages = new ArrayList<>();
    
    public enum RoomType {
        PUBLIC, PRIVATE
    }
    
    // Getters and setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public RoomType getType() {
        return type;
    }
    
    public void setType(RoomType type) {
        this.type = type;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public User getCreatedByUser() {
        return createdByUser;
    }
    
    public void setCreatedByUser(User createdByUser) {
        this.createdByUser = createdByUser;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public List<RoomMember> getMembers() {
        return members;
    }
    
    public void setMembers(List<RoomMember> members) {
        this.members = members;
    }
    
    public List<Message> getMessages() {
        return messages;
    }
    
    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }
    
    // Builder pattern
    public static RoomBuilder builder() {
        return new RoomBuilder();
    }
    
    public static class RoomBuilder {
        private Room room = new Room();
        
        public RoomBuilder id(UUID id) {
            room.id = id;
            return this;
        }
        
        public RoomBuilder name(String name) {
            room.name = name;
            return this;
        }
        
        public RoomBuilder type(RoomType type) {
            room.type = type;
            return this;
        }
        
        public RoomBuilder description(String description) {
            room.description = description;
            return this;
        }
        
        public RoomBuilder createdByUser(User createdByUser) {
            room.createdByUser = createdByUser;
            return this;
        }
        
        public RoomBuilder createdAt(LocalDateTime createdAt) {
            room.createdAt = createdAt;
            return this;
        }
        
        public RoomBuilder members(List<RoomMember> members) {
            room.members = members;
            return this;
        }
        
        public RoomBuilder messages(List<Message> messages) {
            room.messages = messages;
            return this;
        }
        
        public Room build() {
            return room;
        }
    }
}