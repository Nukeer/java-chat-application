package com.felipebaehr.Chat.service;

import com.felipebaehr.Chat.dto.UserDto;
import com.felipebaehr.Chat.entity.User;
import com.felipebaehr.Chat.exception.DuplicateResourceException;
import com.felipebaehr.Chat.exception.ResourceNotFoundException;
import com.felipebaehr.Chat.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado com email: " + email));
        
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities("ROLE_" + user.getRole().name())
                .build();
    }
    
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "email", email));
    }
    
    @Transactional(readOnly = true)
    public User findById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
    }
    
    @Transactional(readOnly = true)
    public User findById(UUID id) {
        return userRepository.findById(id.toString())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id.toString()));
    }
    
    @Transactional
    public User createUser(String name, String email, String password, User.Role role) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email já está em uso: " + email);
        }
        
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        
        User savedUser = userRepository.save(user);
        log.info("Usuário criado com sucesso: {}", email);
        return savedUser;
    }
    
    @Transactional(readOnly = true)
    public UserDto getUserProfile(String userId) {
        User user = findById(userId);
        return UserDto.fromEntity(user);
    }
    
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAllOrderByCreatedAtDesc()
                .stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}