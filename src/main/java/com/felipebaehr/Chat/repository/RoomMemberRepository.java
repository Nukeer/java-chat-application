package com.felipebaehr.Chat.repository;

import com.felipebaehr.Chat.entity.RoomMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomMemberRepository extends JpaRepository<RoomMember, UUID> {
    
    List<RoomMember> findByRoomId(UUID roomId);
    
    List<RoomMember> findByUserId(UUID userId);
    
    Optional<RoomMember> findByRoomIdAndUserId(UUID roomId, UUID userId);
    
    boolean existsByRoomIdAndUserId(UUID roomId, UUID userId);
    
    @Query("SELECT rm FROM RoomMember rm JOIN FETCH rm.user WHERE rm.roomId = :roomId")
    List<RoomMember> findByRoomIdWithUser(@Param("roomId") UUID roomId);
    
    @Query("SELECT rm FROM RoomMember rm WHERE rm.roomId = :roomId AND rm.lastActive > :since")
    List<RoomMember> findActiveMembersByRoomId(@Param("roomId") UUID roomId, @Param("since") LocalDateTime since);
    
    @Modifying
    @Transactional
    @Query("UPDATE RoomMember rm SET rm.lastActive = :timestamp WHERE rm.roomId = :roomId AND rm.userId = :userId")
    void updateLastActive(@Param("roomId") UUID roomId, @Param("userId") UUID userId, @Param("timestamp") LocalDateTime timestamp);
    
    @Modifying
    @Transactional
    void deleteByRoomIdAndUserId(UUID roomId, UUID userId);
    
    long countByRoomId(UUID roomId);
}