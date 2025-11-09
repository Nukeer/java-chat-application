package com.felipebaehr.Chat.controller;

import com.felipebaehr.Chat.dto.RoomDTO;
import com.felipebaehr.Chat.dto.RoomMemberDTO;
import com.felipebaehr.Chat.entity.Room;
import com.felipebaehr.Chat.entity.Room.RoomType;
import com.felipebaehr.Chat.entity.User;
import com.felipebaehr.Chat.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Rooms", description = "Endpoints para gerenciamento de salas de chat")
@SecurityRequirement(name = "bearerAuth")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping
    @Operation(summary = "Listar todas as salas públicas", 
               description = "Retorna todas as salas públicas disponíveis")
    public ResponseEntity<List<RoomDTO>> getPublicRooms() {
        List<RoomDTO> rooms = roomService.getPublicRooms();
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/my")
    @Operation(summary = "Listar minhas salas", 
               description = "Retorna as salas que o usuário participa")
    public ResponseEntity<List<RoomDTO>> getMyRooms(@AuthenticationPrincipal User user) {
        List<RoomDTO> rooms = roomService.getUserRooms(java.util.UUID.fromString(user.getId()));
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/{roomId}")
    @Operation(summary = "Obter detalhes de uma sala", 
               description = "Retorna os detalhes de uma sala específica")
    public ResponseEntity<RoomDTO> getRoom(
            @Parameter(description = "ID da sala", required = true)
            @PathVariable UUID roomId,
            @AuthenticationPrincipal User user) {
        
        RoomDTO room = roomService.getRoom(roomId, java.util.UUID.fromString(user.getId()));
        return ResponseEntity.ok(room);
    }

    @PostMapping
    @Operation(summary = "Criar nova sala", 
               description = "Cria uma nova sala de chat")
    public ResponseEntity<RoomDTO> createRoom(
            @Parameter(description = "Dados da sala", required = true)
            @RequestBody CreateRoomDTO createDTO,
            @AuthenticationPrincipal User user) {
        
        RoomDTO room = roomService.createRoom(createDTO.getName(), createDTO.getDescription(), 
                                            createDTO.getType(), java.util.UUID.fromString(user.getId()));
        return ResponseEntity.ok(room);
    }

    @PostMapping("/{roomId}/join")
    @Operation(summary = "Entrar em uma sala", 
               description = "Adiciona o usuário como membro de uma sala")
    public ResponseEntity<Void> joinRoom(
            @Parameter(description = "ID da sala", required = true)
            @PathVariable UUID roomId,
            @AuthenticationPrincipal User user) {
        
        roomService.joinRoom(roomId, java.util.UUID.fromString(user.getId()));
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{roomId}/leave")
    @Operation(summary = "Sair de uma sala", 
               description = "Remove o usuário como membro de uma sala")
    public ResponseEntity<Void> leaveRoom(
            @Parameter(description = "ID da sala", required = true)
            @PathVariable UUID roomId,
            @AuthenticationPrincipal User user) {
        
        roomService.leaveRoom(roomId, java.util.UUID.fromString(user.getId()));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{roomId}/members")
    @Operation(summary = "Listar membros da sala", 
               description = "Retorna os membros de uma sala")
    public ResponseEntity<List<RoomMemberDTO>> getRoomMembers(
            @Parameter(description = "ID da sala", required = true)
            @PathVariable UUID roomId,
            @AuthenticationPrincipal User user) {
        
        List<RoomMemberDTO> members = roomService.getRoomMembers(roomId, java.util.UUID.fromString(user.getId()));
        return ResponseEntity.ok(members);
    }

    @GetMapping("/{roomId}/online-members")
    @Operation(summary = "Listar membros online da sala", 
               description = "Retorna os membros online de uma sala")
    public ResponseEntity<List<RoomMemberDTO>> getOnlineRoomMembers(
            @Parameter(description = "ID da sala", required = true)
            @PathVariable UUID roomId,
            @AuthenticationPrincipal User user) {
        
        List<RoomMemberDTO> members = roomService.getOnlineRoomMembers(roomId, java.util.UUID.fromString(user.getId()));
        return ResponseEntity.ok(members);
    }

    // DTO interno para criação de sala
    public static class CreateRoomDTO {
        private String name;
        private String description;
        private RoomType type;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public RoomType getType() {
            return type;
        }

        public void setType(RoomType type) {
            this.type = type;
        }
    }
}