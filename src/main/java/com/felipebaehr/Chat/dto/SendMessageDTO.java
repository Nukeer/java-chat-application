package com.felipebaehr.Chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class SendMessageDTO {
    
    @NotNull(message = "ID da sala é obrigatório")
    private UUID roomId;
    
    @NotBlank(message = "Conteúdo da mensagem é obrigatório")
    private String content;
    
    public SendMessageDTO() {}
    
    public SendMessageDTO(UUID roomId, String content) {
        this.roomId = roomId;
        this.content = content;
    }
    
    public UUID getRoomId() {
        return roomId;
    }
    
    public void setRoomId(UUID roomId) {
        this.roomId = roomId;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
}