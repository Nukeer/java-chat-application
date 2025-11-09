package com.felipebaehr.Chat.service;

import com.felipebaehr.Chat.dto.AuthDto;
import com.felipebaehr.Chat.dto.UserDto;
import com.felipebaehr.Chat.entity.RefreshToken;
import com.felipebaehr.Chat.entity.User;
import com.felipebaehr.Chat.exception.AuthenticationException;
import com.felipebaehr.Chat.exception.InvalidTokenException;
import com.felipebaehr.Chat.exception.ResourceNotFoundException;
import com.felipebaehr.Chat.repository.RefreshTokenRepository;
import com.felipebaehr.Chat.util.CookieUtil;
import com.felipebaehr.Chat.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    
    private final UserService userService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;
    private final CookieUtil cookieUtil;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    
    @Transactional
    public AuthDto.AuthResponse login(String email, String password, HttpServletResponse response) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            User user = userService.findByEmail(email);
            String accessToken = jwtUtil.generateAccessToken(user);
            String refreshToken = createRefreshToken(user);
            
            cookieUtil.addAuthCookie(response, accessToken, 900); // 15 minutos
            cookieUtil.addRefreshCookie(response, refreshToken, 604800); // 7 dias
            
            log.info("Login bem-sucedido para usuário: {}", email);
            
            return new AuthDto.AuthResponse(
                    UserDto.fromEntity(user),
                    accessToken,
                    refreshToken
            );
            
        } catch (Exception e) {
            log.error("Falha no login para email: {}", email, e);
            throw new AuthenticationException("Credenciais inválidas");
        }
    }
    
    @Transactional
    public AuthDto.AuthResponse register(String name, String email, String password, HttpServletResponse response) {
        User user = userService.createUser(name, email, password, User.Role.USER);
        
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = createRefreshToken(user);
        
        cookieUtil.addAuthCookie(response, accessToken, 900); // 15 minutos
        cookieUtil.addRefreshCookie(response, refreshToken, 604800); // 7 dias
        
        log.info("Registro bem-sucedido para usuário: {}", email);
        
        return new AuthDto.AuthResponse(
                UserDto.fromEntity(user),
                accessToken,
                refreshToken
        );
    }
    
    @Transactional
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = cookieUtil.getRefreshToken(request).orElse(null);
        
        if (refreshToken != null) {
            refreshTokenRepository.findByToken(refreshToken)
                    .ifPresent(token -> {
                        token.setRevoked(true);
                        refreshTokenRepository.save(token);
                    });
        }
        
        cookieUtil.clearAllAuthCookies(response);
        SecurityContextHolder.clearContext();
        
        log.info("Logout realizado com sucesso");
    }
    
    @Transactional
    public AuthDto.AuthResponse refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String refreshTokenValue = cookieUtil.getRefreshToken(request)
                .orElseThrow(() -> new InvalidTokenException("Refresh token não encontrado"));
        
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new InvalidTokenException("Refresh token inválido"));
        
        if (refreshToken.getRevoked() || refreshToken.isExpired()) {
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
            throw new InvalidTokenException("Refresh token expirado ou revogado");
        }
        
        User user = refreshToken.getUser();
        String newAccessToken = jwtUtil.generateAccessToken(user);
        String newRefreshToken = createRefreshToken(user);
        
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        
        cookieUtil.addAuthCookie(response, newAccessToken, 900); // 15 minutos
        cookieUtil.addRefreshCookie(response, newRefreshToken, 604800); // 7 dias
        
        log.info("Token atualizado para usuário: {}", user.getEmail());
        
        return new AuthDto.AuthResponse(
                UserDto.fromEntity(user),
                newAccessToken,
                newRefreshToken
        );
    }
    
    @Transactional(readOnly = true)
    public UserDto validateToken(HttpServletRequest request) {
        String accessToken = cookieUtil.getAuthToken(request)
                .orElseThrow(() -> new InvalidTokenException("Token de acesso não encontrado"));
        
        if (!jwtUtil.validateToken(accessToken)) {
            throw new InvalidTokenException("Token de acesso inválido");
        }
        
        String userId = jwtUtil.getUserIdFromToken(accessToken);
        User user = userService.findById(userId);
        
        return UserDto.fromEntity(user);
    }
    
    private String createRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));
        refreshToken.setRevoked(false);
        
        RefreshToken savedToken = refreshTokenRepository.save(refreshToken);
        return savedToken.getToken();
    }
}