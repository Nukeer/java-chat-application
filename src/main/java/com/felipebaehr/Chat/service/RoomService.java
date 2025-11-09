package com.felipebaehr.Chat.service;

import com.felipebaehr.Chat.dto.RoomDTO;
import com.felipebaehr.Chat.dto.RoomMemberDTO;
import com.felipebaehr.Chat.entity.Room;
import com.felipebaehr.Chat.entity.Room.RoomType;
import com.felipebaehr.Chat.entity.RoomMember;
import com.felipebaehr.Chat.entity.User;
import com.felipebaehr.Chat.entity.UserSession;
import com.felipebaehr.Chat.repository.RoomMemberRepository;
import com.felipebaehr.Chat.repository.RoomRepository;
import com.felipebaehr.Chat.repository.UserSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;
    
    @Autowired
    private RoomMemberRepository roomMemberRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserSessionRepository userSessionRepository;

    @Transactional(readOnly = true)
    public List<RoomDTO> getPublicRooms() {
        List<Room> rooms = roomRepository.findPublicRoomsOrderByCreatedAtDesc();
        return rooms.stream()
                .map(room -> {
                    long memberCount = roomMemberRepository.countByRoomId(room.getId());
                    return RoomDTO.fromEntity(room, memberCount);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RoomDTO> getUserRooms(UUID userId) {
        List<Room> rooms = roomRepository.findRoomsByUserId(userId);
        return rooms.stream()
                .map(room -> {
                    long memberCount = roomMemberRepository.countByRoomId(room.getId());
                    return RoomDTO.fromEntity(room, memberCount);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RoomDTO getRoom(UUID roomId, UUID userId) {
        // Verificar se o usuário é membro da sala
        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new RuntimeException("Usuário não é membro da sala");
        }
        
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Sala não encontrada"));
        
        long memberCount = roomMemberRepository.countByRoomId(roomId);
        return RoomDTO.fromEntity(room, memberCount);
    }

    @Transactional
    public RoomDTO createRoom(String name, String description, RoomType type, UUID createdByUserId) {
        User creator = userService.findById(createdByUserId.toString());
        
        Room room = new Room();
        room.setName(name);
        room.setDescription(description);
        room.setType(type);
        room.setCreatedByUser(creator);
        
        Room savedRoom = roomRepository.save(room);
        
        // Adicionar o criador como membro
        RoomMember member = new RoomMember();
        member.setRoomId(savedRoom.getId());
        member.setUserId(UUID.fromString(creator.getId()));
        member.setJoinedAt(LocalDateTime.now());
        member.setLastActive(LocalDateTime.now());
        
        roomMemberRepository.save(member);
        
        return RoomDTO.fromEntity(savedRoom, 1L);
    }

    @Transactional
    public void joinRoom(UUID roomId, UUID userId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Sala não encontrada"));
        
        // Verificar se já é membro
        if (roomMemberRepository.existsByRoomIdAndUserId(roomId, userId)) {
            return;
        }
        
        RoomMember member = new RoomMember();
        member.setRoomId(roomId);
        member.setUserId(userId);
        member.setJoinedAt(LocalDateTime.now());
        member.setLastActive(LocalDateTime.now());
        
        roomMemberRepository.save(member);
    }

    @Transactional
    public void leaveRoom(UUID roomId, UUID userId) {
        roomMemberRepository.deleteByRoomIdAndUserId(roomId, userId);
    }

    @Transactional(readOnly = true)
    public List<RoomMemberDTO> getRoomMembers(UUID roomId, UUID currentUserId) {
        // Verificar se o usuário é membro da sala
        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, currentUserId)) {
            throw new RuntimeException("Usuário não é membro da sala");
        }
        
        List<RoomMember> members = roomMemberRepository.findByRoomIdWithUser(roomId);
        List<UUID> onlineUserIds = userSessionRepository.findAllActiveUserIds();
        
        return members.stream()
                .map(member -> {
                    User user = userService.findById(member.getUserId());
                    boolean isOnline = onlineUserIds.contains(user.getId());
                    
                    RoomMemberDTO dto = new RoomMemberDTO();
                    dto.setId(member.getId());
                    dto.setRoomId(member.getRoomId());
                    dto.setUserId(member.getUserId());
                    dto.setUserEmail(user.getEmail());
                    dto.setUserName(user.getName());
                    dto.setJoinedAt(member.getJoinedAt());
                    dto.setLastActive(member.getLastActive());
                    dto.setOnline(isOnline);
                    
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RoomMemberDTO> getOnlineRoomMembers(UUID roomId, UUID currentUserId) {
        // Verificar se o usuário é membro da sala
        if (!roomMemberRepository.existsByRoomIdAndUserId(roomId, currentUserId)) {
            throw new RuntimeException("Usuário não é membro da sala");
        }
        
        // Considerar online se esteve ativo nos últimos 5 minutos
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        List<RoomMember> activeMembers = roomMemberRepository.findActiveMembersByRoomId(roomId, fiveMinutesAgo);
        List<UUID> onlineUserIds = userSessionRepository.findAllActiveUserIds();
        
        return activeMembers.stream()
                .filter(member -> onlineUserIds.contains(member.getUserId()))
                .map(member -> {
                    User user = userService.findById(member.getUserId());
                    
                    RoomMemberDTO dto = new RoomMemberDTO();
                    dto.setId(member.getId());
                    dto.setRoomId(member.getRoomId());
                    dto.setUserId(member.getUserId());
                    dto.setUserEmail(user.getEmail());
                    dto.setUserName(user.getName());
                    dto.setJoinedAt(member.getJoinedAt());
                    dto.setLastActive(member.getLastActive());
                    dto.setOnline(true);
                    
                    return dto;
                })
                .collect(Collectors.toList());
    }
}