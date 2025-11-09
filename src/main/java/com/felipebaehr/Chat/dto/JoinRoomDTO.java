package com.felipebaehr.Chat.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class JoinRoomDTO {
    
    @NotNull(message = "ID da sala é obrigatório")
    private UUID roomId;
    
    public JoinRoomDTO() {}
    
    public JoinRoomDTO(UUID roomId) {
        this.roomId = roomId;
    }
    
    public UUID getRoomId() {
        return roomId;
    }
    
    public void setRoomId(UUID roomId) {
        this.roomId = roomId;
    }
}