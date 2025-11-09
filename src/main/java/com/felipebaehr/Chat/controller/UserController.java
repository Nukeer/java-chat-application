package com.felipebaehr.Chat.controller;

import com.felipebaehr.Chat.dto.UserDto;
import com.felipebaehr.Chat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "Usuário", description = "Endpoints de usuário")
public class UserController {
    
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    
    @GetMapping("/profile")
    @Operation(summary = "Obter perfil do usuário", description = "Retorna dados do usuário autenticado")
    public ResponseEntity<UserDto> getProfile(Authentication authentication) {
        log.info("=== UserController.getProfile chamado ===");
        log.info("Authentication: {}", authentication);
        
        if (authentication == null) {
            log.warn("Authentication é null - usuário não autenticado");
            return ResponseEntity.status(401).build();
        }
        
        String email = authentication.getName();
        log.info("Solicitando perfil do usuário: {}", email);
        
        String userId = userService.findByEmail(email).getId();
        UserDto userDto = userService.getUserProfile(userId);
        
        return ResponseEntity.ok(userDto);
    }
}