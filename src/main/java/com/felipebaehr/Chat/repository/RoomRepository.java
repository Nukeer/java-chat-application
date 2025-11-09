package com.felipebaehr.Chat.repository;

import com.felipebaehr.Chat.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {
    
    List<Room> findByTypeOrderByCreatedAtDesc(Room.RoomType type);
    
    @Query("SELECT r FROM Room r WHERE r.type = 'PUBLIC' ORDER BY r.createdAt DESC")
    List<Room> findPublicRoomsOrderByCreatedAtDesc();
    
    @Query("SELECT r FROM Room r JOIN r.members m WHERE m.userId = :userId ORDER BY m.lastActive DESC")
    List<Room> findRoomsByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT r FROM Room r JOIN r.members m WHERE m.userId = :userId AND r.id = :roomId")
    Optional<Room> findRoomByUserIdAndRoomId(@Param("userId") UUID userId, @Param("roomId") UUID roomId);
    
    @Query("SELECT COUNT(r) > 0 FROM Room r JOIN r.members m WHERE m.userId = :userId AND r.id = :roomId")
    boolean existsByUserIdAndRoomId(@Param("userId") UUID userId, @Param("roomId") UUID roomId);
}