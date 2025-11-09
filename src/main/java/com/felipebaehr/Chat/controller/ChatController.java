package com.felipebaehr.Chat.controller;

import com.felipebaehr.Chat.dto.ChatMessageDTO;
import com.felipebaehr.Chat.dto.JoinRoomDTO;
import com.felipebaehr.Chat.dto.SendMessageDTO;
import com.felipebaehr.Chat.entity.Message;
import com.felipebaehr.Chat.entity.User;
import com.felipebaehr.Chat.service.ChatService;
import com.felipebaehr.Chat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.UUID;

@Controller
public class ChatController {

    @Autowired
    private ChatService chatService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    @SendTo("/topic/public")
    public ChatMessageDTO sendMessage(@Payload SendMessageDTO messageDTO, Principal principal) {
        String email = principal.getName();
        User user = userService.findByEmail(email);
        
        return chatService.sendMessage(messageDTO.getRoomId(), user, messageDTO.getContent(), Message.MessageType.CHAT);
    }

    @MessageMapping("/chat.join")
    public void joinRoom(@Payload JoinRoomDTO joinRoomDTO, Principal principal, SimpMessageHeaderAccessor headerAccessor) {
        String email = principal.getName();
        User user = userService.findByEmail(email);
        
        // Obter sessionId do WebSocket
        String sessionId = headerAccessor.getSessionId();
        if (sessionId != null) {
            chatService.updateUserSession(sessionId, user);
        }
        
        chatService.joinRoom(joinRoomDTO.getRoomId(), user);
        
        ChatMessageDTO joinMessage = new ChatMessageDTO();
        joinMessage.setRoomId(joinRoomDTO.getRoomId());
        joinMessage.setSenderEmail(email);
        joinMessage.setSenderName(user.getName());
        joinMessage.setContent(user.getName() + " entrou na sala");
        joinMessage.setType(Message.MessageType.JOIN);
        joinMessage.setTimestamp(LocalDateTime.now());
        
        messagingTemplate.convertAndSend("/topic/room/" + joinRoomDTO.getRoomId(), joinMessage);
    }

    @MessageMapping("/chat.leave")
    @SendTo("/topic/public")
    public ChatMessageDTO leaveRoom(@Payload JoinRoomDTO leaveDTO, Principal principal) {
        String email = principal.getName();
        User user = userService.findByEmail(email);
        
        chatService.leaveRoom(leaveDTO.getRoomId(), user);
        
        return chatService.sendSystemMessage(leaveDTO.getRoomId(), user, Message.MessageType.LEAVE, user.getName() + " saiu da sala");
    }

    @MessageMapping("/chat.typing")
    @SendTo("/topic/public")
    public ChatMessageDTO typingIndicator(@Payload JoinRoomDTO typingDTO, Principal principal) {
        String email = principal.getName();
        User user = userService.findByEmail(email);
        
        return chatService.sendSystemMessage(typingDTO.getRoomId(), user, Message.MessageType.TYPING, user.getName() + " está digitando...");
    }

    @MessageMapping("/chat.private")
    @SendToUser("/queue/messages")
    public ChatMessageDTO sendPrivateMessage(@Payload SendMessageDTO messageDTO, Principal principal) {
        String email = principal.getName();
        User user = userService.findByEmail(email);
        
        return chatService.sendMessage(messageDTO.getRoomId(), user, messageDTO.getContent(), Message.MessageType.CHAT);
    }
}