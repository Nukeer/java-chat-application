package com.felipebaehr.Chat.security;

import com.felipebaehr.Chat.util.CookieUtil;
import com.felipebaehr.Chat.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    
    private final JwtUtil jwtUtil;
    private final CookieUtil cookieUtil;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        log.info("=== JwtAuthenticationFilter executando para: {} ===", request.getRequestURI());
        
        Optional<String> tokenOptional = cookieUtil.getAuthToken(request);
        
        log.info("Token encontrado: {}", tokenOptional.isPresent());
        
        if (tokenOptional.isPresent()) {
            String token = tokenOptional.get();
            log.info("Token JWT: {}", token.substring(0, Math.min(50, token.length())) + "...");
            
            try {
                if (jwtUtil.validateToken(token)) {
                    String email = jwtUtil.getEmailFromToken(token);
                    log.info("Email extraído do token: {}", email);
                    
                    if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        String role = jwtUtil.getRoleFromToken(token);
                        log.info("Role extraído do token: {}", role);
                        
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        email, 
                                        null, 
                                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                                );
                        
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        
                        log.info("=== AUTENTICAÇÃO JWT BEM-SUCEDIDA PARA: {} ===", email);
                    }
                } else {
                    log.warn("Token JWT inválido");
                }
            } catch (Exception e) {
                log.error("Erro ao processar token JWT: {}", e.getMessage(), e);
            }
        } else {
            log.warn("Nenhum token encontrado nos cookies");
        }
        
        filterChain.doFilter(request, response);
    }
}