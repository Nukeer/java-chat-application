package com.felipebaehr.Chat.controller;

import com.felipebaehr.Chat.dto.UserDto;
import com.felipebaehr.Chat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Endpoints administrativos")
public class AdminController {
    
    private static final Logger log = LoggerFactory.getLogger(AdminController.class);
    private final UserService userService;
    
    @GetMapping("/users")
    @Operation(summary = "Listar usuários", description = "Retorna todos os usuários ordenados por criação")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        log.info("Solicitando lista de todos os usuários (admin)");
        List<UserDto> users = userService.getAllUsers();
        
        return ResponseEntity.ok(users);
    }
}