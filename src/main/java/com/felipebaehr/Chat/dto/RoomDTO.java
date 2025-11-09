package com.felipebaehr.Chat.dto;

import com.felipebaehr.Chat.entity.Room;
import com.felipebaehr.Chat.entity.Room.RoomType;

import java.time.LocalDateTime;
import java.util.UUID;

public class RoomDTO {
    
    private UUID id;
    private String name;
    private RoomType type;
    private String description;
    private UUID createdBy;
    private String createdByName;
    private LocalDateTime createdAt;
    private long memberCount;
    
    public RoomDTO() {}
    
    public RoomDTO(UUID id, String name, RoomType type, String description, 
                   UUID createdBy, String createdByName, LocalDateTime createdAt, long memberCount) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.description = description;
        this.createdBy = createdBy;
        this.createdByName = createdByName;
        this.createdAt = createdAt;
        this.memberCount = memberCount;
    }
    
    // Getters e Setters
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
    
    public UUID getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getCreatedByName() {
        return createdByName;
    }
    
    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public long getMemberCount() {
        return memberCount;
    }
    
    public void setMemberCount(long memberCount) {
        this.memberCount = memberCount;
    }
    
    public static RoomDTO fromEntity(Room room, long memberCount) {
        RoomDTO dto = new RoomDTO();
        dto.setId(room.getId());
        dto.setName(room.getName());
        dto.setType(room.getType());
        dto.setDescription(room.getDescription());
        dto.setCreatedBy(UUID.fromString(room.getCreatedByUser().getId()));
        dto.setCreatedByName(room.getCreatedByUser().getName());
        dto.setCreatedAt(room.getCreatedAt());
        dto.setMemberCount(memberCount);
        return dto;
    }
}