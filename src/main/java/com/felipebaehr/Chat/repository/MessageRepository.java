package com.felipebaehr.Chat.repository;

import com.felipebaehr.Chat.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {
    
    List<Message> findByRoomIdOrderByTimestampDesc(UUID roomId);
    
    Page<Message> findByRoomIdOrderByTimestampDesc(UUID roomId, Pageable pageable);
    
    @Query("SELECT m FROM Message m WHERE m.roomId = :roomId AND m.timestamp > :timestamp ORDER BY m.timestamp ASC")
    List<Message> findByRoomIdAndTimestampAfter(@Param("roomId") UUID roomId, @Param("timestamp") LocalDateTime timestamp);
    
    @Query("SELECT COUNT(m) FROM Message m WHERE m.roomId = :roomId AND m.senderId != :userId AND m.timestamp > :timestamp")
    long countUnreadMessages(@Param("roomId") UUID roomId, @Param("userId") UUID userId, @Param("timestamp") LocalDateTime timestamp);
    
    @Query("SELECT m FROM Message m JOIN FETCH m.sender WHERE m.roomId = :roomId ORDER BY m.timestamp DESC")
    Page<Message> findByRoomIdWithSender(@Param("roomId") UUID roomId, Pageable pageable);
}