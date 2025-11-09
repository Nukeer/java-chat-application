package com.felipebaehr.Chat.repository;

import com.felipebaehr.Chat.entity.UserSession;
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
public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {
    
    Optional<UserSession> findBySessionId(String sessionId);
    
    List<UserSession> findByUserId(UUID userId);
    
    @Query("SELECT s FROM UserSession s WHERE s.status = 'ONLINE'")
    List<UserSession> findAllActive();
    
    @Query("SELECT us FROM UserSession us WHERE us.userId = :userId AND us.status = 'ONLINE'")
    List<UserSession> findActiveSessionsByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT DISTINCT us.userId FROM UserSession us WHERE us.status = 'ONLINE'")
    List<UUID> findAllActiveUserIds();
    
    @Query("SELECT us FROM UserSession us WHERE us.status = 'ACTIVE' AND us.connectedAt < :since")
    List<UserSession> findInactiveSessions(@Param("since") LocalDateTime since);
    
    @Modifying
    @Transactional
    @Query("UPDATE UserSession us SET us.status = 'DISCONNECTED', us.disconnectedAt = :timestamp WHERE us.sessionId = :sessionId")
    void disconnectSession(@Param("sessionId") String sessionId, @Param("timestamp") LocalDateTime timestamp);
    
    @Modifying
    @Transactional
    @Query("UPDATE UserSession us SET us.status = 'DISCONNECTED', us.disconnectedAt = :timestamp WHERE us.userId = :userId AND us.status = 'ACTIVE'")
    void disconnectAllUserSessions(@Param("userId") UUID userId, @Param("timestamp") LocalDateTime timestamp);
    
    long countByStatus(UserSession.SessionStatus status);
}