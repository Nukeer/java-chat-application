package com.felipebaehr.Chat.controller;

import com.felipebaehr.Chat.dto.AuthDto;
import com.felipebaehr.Chat.dto.UserDto;
import com.felipebaehr.Chat.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints de autenticação e tokens")
public class AuthController {
    
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;
    
    @PostMapping("/login")
    @Operation(summary = "Login com email e senha", description = "Autentica o usuário e retorna tokens de acesso e refresh via cookies")
    public ResponseEntity<AuthDto.AuthResponse> login(
            @Valid @RequestBody AuthDto.LoginRequest request,
            HttpServletResponse response) {
        
        log.info("Tentativa de login para email: {}", request.getEmail());
        AuthDto.AuthResponse authResponse = authService.login(
                request.getEmail(), 
                request.getPassword(), 
                response
        );
        
        return ResponseEntity.ok(authResponse);
    }
    
    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário", description = "Cria usuário padrão (ROLE_USER) e retorna tokens")
    public ResponseEntity<AuthDto.AuthResponse> register(
            @Valid @RequestBody AuthDto.RegisterRequest request,
            HttpServletResponse response) {
        
        log.info("Tentativa de registro para email: {}", request.getEmail());
        AuthDto.AuthResponse authResponse = authService.register(
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                response
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Remove cookies e invalida sessão no cliente")
    public ResponseEntity<Void> logout(
            HttpServletRequest request,
            HttpServletResponse response) {
        
        log.info("Requisição de logout recebida");
        authService.logout(request, response);
        
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Gera novo access token a partir do refresh token válido no cookie")
    public ResponseEntity<AuthDto.AuthResponse> refreshToken(
            HttpServletRequest request,
            HttpServletResponse response) {
        
        log.info("Requisição de refresh token recebida");
        AuthDto.AuthResponse authResponse = authService.refreshToken(request, response);
        
        return ResponseEntity.ok(authResponse);
    }
    
    @GetMapping("/validate")
    @Operation(summary = "Validar token", description = "Valida o token presente nos cookies e retorna informações do usuário")
    public ResponseEntity<UserDto> validateToken(HttpServletRequest request) {
        log.info("Validação de token solicitada");
        UserDto userDto = authService.validateToken(request);
        
        return ResponseEntity.ok(userDto);
    }
}