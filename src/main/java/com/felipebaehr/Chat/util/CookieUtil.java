package com.felipebaehr.Chat.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@Component
public class CookieUtil {
    
    private static final Logger log = LoggerFactory.getLogger(CookieUtil.class);
    
    @Value("${auth.cookie.name}")
    private String authCookieName;
    
    @Value("${auth.refresh.cookie.name}")
    private String refreshCookieName;
    
    @Value("${auth.cookie.http-only}")
    private boolean httpOnly;
    
    @Value("${auth.cookie.secure}")
    private boolean secure;
    
    @Value("${auth.cookie.same-site}")
    private String sameSite;
    
    @Value("${auth.cookie.domain}")
    private String domain;
    
    @Value("${auth.cookie.path}")
    private String path;
    
    public void addAuthCookie(HttpServletResponse response, String token, int maxAge) {
        addCookie(response, authCookieName, token, maxAge, false);
    }
    
    public void addRefreshCookie(HttpServletResponse response, String token, int maxAge) {
        addCookie(response, refreshCookieName, token, maxAge, false);
    }
    
    public void addCookie(HttpServletResponse response, String name, String value, int maxAge, boolean isHttpOnly) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(isHttpOnly);
        cookie.setSecure(secure);
        cookie.setDomain(domain);
        cookie.setPath(path);
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }
    
    public Optional<String> getAuthToken(HttpServletRequest request) {
        return getCookieValue(request, authCookieName);
    }
    
    public Optional<String> getRefreshToken(HttpServletRequest request) {
        return getCookieValue(request, refreshCookieName);
    }
    
    public Optional<String> getCookieValue(HttpServletRequest request, String name) {
        log.debug("Procurando cookie: {}", name);
        
        if (request.getCookies() == null) {
            log.debug("Nenhum cookie encontrado na requisição");
            return Optional.empty();
        }
        
        log.debug("Total de cookies encontrados: {}", request.getCookies().length);
        
        Optional<String> result = Arrays.stream(request.getCookies())
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
        
        if (result.isPresent()) {
            log.debug("Cookie {} encontrado com valor: {}", name, result.get().substring(0, Math.min(20, result.get().length())) + "...");
        } else {
            log.debug("Cookie {} não encontrado", name);
        }
        
        return result;
    }
    
    public void clearAuthCookie(HttpServletResponse response) {
        clearCookie(response, authCookieName);
    }
    
    public void clearRefreshCookie(HttpServletResponse response) {
        clearCookie(response, refreshCookieName);
    }
    
    public void clearCookie(HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, null);
        cookie.setHttpOnly(httpOnly);
        cookie.setSecure(secure);
        cookie.setDomain(domain);
        cookie.setPath(path);
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
    
    public void clearAllAuthCookies(HttpServletResponse response) {
        clearAuthCookie(response);
        clearRefreshCookie(response);
    }
}