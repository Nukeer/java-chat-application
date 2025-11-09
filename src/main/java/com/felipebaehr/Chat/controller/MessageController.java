package com.felipebaehr.Chat.controller;

import com.felipebaehr.Chat.dto.ChatMessageDTO;
import com.felipebaehr.Chat.entity.User;
import com.felipebaehr.Chat.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@Tag(name = "Messages", description = "Endpoints para gerenciamento de mensagens")
@SecurityRequirement(name = "bearerAuth")
public class MessageController {

    @Autowired
    private ChatService chatService;

    @GetMapping("/room/{roomId}")
    @Operation(summary = "Obter histórico de mensagens de uma sala", 
               description = "Retorna o histórico de mensagens de uma sala específica")
    public ResponseEntity<List<ChatMessageDTO>> getMessageHistory(
            @Parameter(description = "ID da sala", required = true)
            @PathVariable UUID roomId,
            @AuthenticationPrincipal User user) {
        
        List<ChatMessageDTO> messages = chatService.getMessageHistory(roomId, user);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/room/{roomId}/page")
    @Operation(summary = "Obter histórico de mensagens paginado", 
               description = "Retorna o histórico de mensagens de uma sala com paginação")
    public ResponseEntity<Page<ChatMessageDTO>> getMessageHistoryPageable(
            @Parameter(description = "ID da sala", required = true)
            @PathVariable UUID roomId,
            @Parameter(description = "Número da página (começa em 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamanho da página", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User user) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<ChatMessageDTO> messages = chatService.getMessageHistoryPageable(roomId, user, pageable);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/room/{roomId}/recent")
    @Operation(summary = "Obter mensagens recentes", 
               description = "Retorna as mensagens mais recentes de uma sala")
    public ResponseEntity<List<ChatMessageDTO>> getRecentMessages(
            @Parameter(description = "ID da sala", required = true)
            @PathVariable UUID roomId,
            @Parameter(description = "Quantidade de mensagens", example = "50")
            @RequestParam(defaultValue = "50") int limit,
            @AuthenticationPrincipal User user) {
        
        Pageable pageable = PageRequest.of(0, limit, Sort.by("timestamp").descending());
        Page<ChatMessageDTO> messages = chatService.getMessageHistoryPageable(roomId, user, pageable);
        return ResponseEntity.ok(messages.getContent());
    }
}