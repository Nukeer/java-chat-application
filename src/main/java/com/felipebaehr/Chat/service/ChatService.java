package com.felipebaehr.Chat.service;

import com.felipebaehr.Chat.dto.ChatMessageDTO;
import com.felipebaehr.Chat.dto.OnlineUserDTO;
import com.felipebaehr.Chat.entity.Message;
import com.felipebaehr.Chat.entity.Message.MessageStatus;
import com.felipebaehr.Chat.entity.Message.MessageType;
import com.felipebaehr.Chat.entity.Room;
import com.felipebaehr.Chat.entity.RoomMember;
import com.felipebaehr.Chat.entity.User;
import com.felipebaehr.Chat.entity.UserSession;
import com.felipebaehr.Chat.repository.MessageRepository;
import com.felipebaehr.Chat.repository.RoomMemberRepository;
import com.felipebaehr.Chat.repository.RoomRepository;
import com.felipebaehr.Chat.repository.UserSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private RoomRepository roomRepository;
    
    @Autowired
    private RoomMemberRepository roomMemberRepository;
    
    @Autowired
    private UserSessionRepository userSessionRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private UserService userService;

    public ChatMessageDTO sendMessage(UUID roomId, User sender, String content, MessageType type) {
        // Verificar se o usuário é membro da sala
        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, UUID.fromString(sender.getId()))) {
            throw new RuntimeException("Usuário não é membro da sala");
        }
        
        Message message = Message.builder()
                .roomId(roomId)
                .senderId(UUID.fromString(sender.getId()))
                .content(content)
                .type(type)
                .status(MessageStatus.SENT)
                .build();
        
        Message savedMessage = messageRepository.save(message);
        
        // Atualizar última atividade do membro
        roomMemberRepository.updateLastActive(roomId, UUID.fromString(sender.getId()), LocalDateTime.now());
        
        ChatMessageDTO messageDTO = convertToDTO(savedMessage, sender);
        
        // Enviar para a sala específica
        messagingTemplate.convertAndSend("/topic/room/" + roomId, messageDTO);
        
        return messageDTO;
    }

    public ChatMessageDTO sendSystemMessage(UUID roomId, User sender, Message.MessageType type, String content) {
        Message message = Message.builder()
                .roomId(roomId)
                .senderId(UUID.fromString(sender.getId()))
                .content(content)
                .type(type)
                .status(Message.MessageStatus.SENT)
                .build();
        
        Message savedMessage = messageRepository.save(message);
        
        ChatMessageDTO messageDTO = convertToDTO(savedMessage, sender);
        
        messagingTemplate.convertAndSend("/topic/room/" + roomId, messageDTO);
        
        return messageDTO;
    }

    public void joinRoom(UUID roomId, User user) {
        // Verificar se a sala existe
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Sala não encontrada"));
        
        // Verificar se já é membro
        if (roomMemberRepository.existsByRoomIdAndUserId(roomId, UUID.fromString(user.getId()))) {
            // Atualizar última atividade
            roomMemberRepository.updateLastActive(roomId, UUID.fromString(user.getId()), LocalDateTime.now());
            return;
        }
        
        // Criar novo membro
        RoomMember member = RoomMember.builder()
                .roomId(roomId)
                .userId(UUID.fromString(user.getId()))
                .joinedAt(LocalDateTime.now())
                .lastActive(LocalDateTime.now())
                .build();
        
        roomMemberRepository.save(member);
    }

    public void leaveRoom(UUID roomId, User user) {
        roomMemberRepository.deleteByRoomIdAndUserId(roomId, UUID.fromString(user.getId()));
    }

    public List<ChatMessageDTO> getMessageHistory(UUID roomId, User user) {
        // Verificar se o usuário é membro da sala
        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, UUID.fromString(user.getId()))) {
            throw new RuntimeException("Usuário não é membro da sala");
        }
        
        List<Message> messages = messageRepository.findByRoomIdOrderByTimestampDesc(roomId);
        
        return messages.stream()
                .map(message -> convertToDTO(message, user))
                .collect(Collectors.toList());
    }

    public Page<ChatMessageDTO> getMessageHistoryPageable(UUID roomId, User user, Pageable pageable) {
        // Verificar se o usuário é membro da sala
        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, UUID.fromString(user.getId()))) {
            throw new RuntimeException("Usuário não é membro da sala");
        }
        
        Page<Message> messages = messageRepository.findByRoomIdWithSender(roomId, pageable);
        
        return messages.map(message -> convertToDTO(message, user));
    }



    public void disconnectUserSession(String sessionId) {
        userSessionRepository.disconnectSession(sessionId, LocalDateTime.now());
    }

    public List<UUID> getOnlineUsers() {
        return userSessionRepository.findAllActiveUserIds();
    }

    public long getOnlineUsersCount() {
        return userSessionRepository.countByStatus(UserSession.SessionStatus.ONLINE);
    }
    
    public List<OnlineUserDTO> getOnlineUsersInfo() {
        List<UUID> onlineUserIds = userSessionRepository.findAllActiveUserIds();
        
        return onlineUserIds.stream()
                .map(userId -> {
                    User user = userService.findById(userId.toString());
                    List<UserSession> sessions = userSessionRepository.findActiveSessionsByUserId(userId);
                    
                    if (!sessions.isEmpty()) {
                        UserSession session = sessions.get(0); // Pegar a primeira sessão
                        return new OnlineUserDTO(
                                UUID.fromString(user.getId()),
                                user.getEmail(),
                                user.getName(),
                                session.getConnectedAt(),
                                session.getSessionId()
                        );
                    }
                    return null;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }
    
    public void updateUserSession(String sessionId, User user) {
        UserSession session = userSessionRepository.findBySessionId(sessionId)
                .orElse(UserSession.builder()
                        .sessionId(sessionId)
                        .userId(UUID.fromString(user.getId()))
                        .status(UserSession.SessionStatus.ONLINE)
                        .connectedAt(LocalDateTime.now())
                        .build());
        
        if (session.getUserId() == null) {
            session.setUserId(UUID.fromString(user.getId()));
        }
        session.setStatus(UserSession.SessionStatus.ONLINE);
        session.setLastActive(LocalDateTime.now());
        
        userSessionRepository.save(session);
    }
    
    private ChatMessageDTO convertToDTO(Message message, User currentUser) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(message.getId());
        dto.setRoomId(message.getRoomId());
        
        User sender = userService.findById(message.getSenderId().toString());
        if (sender != null) {
            dto.setSenderEmail(sender.getEmail());
            dto.setSenderName(sender.getName());
        } else {
            dto.setSenderEmail("unknown");
            dto.setSenderName("unknown");
        }
        
        dto.setContent(message.getContent());
        dto.setType(message.getType());
        dto.setTimestamp(message.getTimestamp());
        
        return dto;
    }
}