package com.felipebaehr.Chat.controller;

import com.felipebaehr.Chat.dto.OnlineUserDTO;
import com.felipebaehr.Chat.entity.User;
import com.felipebaehr.Chat.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/online-users")
@Tag(name = "Online Users", description = "Endpoints para gerenciamento de usuários online")
@SecurityRequirement(name = "bearerAuth")
public class OnlineUsersController {

    @Autowired
    private ChatService chatService;

    @GetMapping
    @Operation(summary = "Listar usuários online", 
               description = "Retorna a quantidade e lista de usuários online")
    public ResponseEntity<OnlineUsersResponse> getOnlineUsers() {
        long count = chatService.getOnlineUsersCount();
        List<OnlineUserDTO> users = chatService.getOnlineUsersInfo();
        
        return ResponseEntity.ok(new OnlineUsersResponse(count, users));
    }

    @GetMapping("/count")
    @Operation(summary = "Obter contagem de usuários online", 
               description = "Retorna apenas a quantidade de usuários online")
    public ResponseEntity<Long> getOnlineUsersCount() {
        long count = chatService.getOnlineUsersCount();
        return ResponseEntity.ok(count);
    }

    @PostMapping("/update-session")
    @Operation(summary = "Atualizar sessão do usuário", 
               description = "Atualiza a sessão WebSocket do usuário")
    public ResponseEntity<Void> updateUserSession(
            @RequestParam String sessionId,
            @AuthenticationPrincipal User user) {
        
        chatService.updateUserSession(sessionId, user);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/disconnect-session")
    @Operation(summary = "Desconectar sessão do usuário", 
               description = "Remove a sessão WebSocket do usuário")
    public ResponseEntity<Void> disconnectUserSession(@RequestParam String sessionId) {
        chatService.disconnectUserSession(sessionId);
        return ResponseEntity.ok().build();
    }

    // Classes internas para respostas
    public static class OnlineUsersResponse {
        private long count;
        private List<OnlineUserDTO> users;

        public OnlineUsersResponse(long count, List<OnlineUserDTO> users) {
            this.count = count;
            this.users = users;
        }

        public long getCount() {
            return count;
        }

        public void setCount(long count) {
            this.count = count;
        }

        public List<OnlineUserDTO> getUsers() {
            return users;
        }

        public void setUsers(List<OnlineUserDTO> users) {
            this.users = users;
        }
    }
}