package com.ssafy.fintech.gifthub.notification.repository;

import com.ssafy.fintech.gifthub.notification.entity.Notification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 커서 기반 페이징 (createdAt, id)
    @Query("SELECT n FROM Notification n " +
           "WHERE n.recipient.id = :userId " +
           "AND (:cursorCreatedAt IS NULL OR n.createdAt < :cursorCreatedAt OR (n.createdAt = :cursorCreatedAt AND n.id < :cursorId)) " +
           "ORDER BY n.createdAt DESC, n.id DESC")
    List<Notification> findByRecipientIdWithCursor(
            @Param("userId") Long userId,
            @Param("cursorCreatedAt") LocalDateTime cursorCreatedAt,
            @Param("cursorId") Long cursorId,
            Pageable pageable
    );

    // 미확인 알림 개수 (long 타입)
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.recipient.id = :userId AND n.isRead = false")
    long countUnreadByRecipientId(@Param("userId") Long userId);

    // 개별 알림 조회
    Optional<Notification> findByIdAndRecipientId(Long id, Long recipientId);

    // 특정 사용자의 모든 미읽음 알림을 읽음 처리
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.recipient.id = :userId AND n.isRead = false")
    int markAllAsReadByUserId(@Param("userId") Long userId);
}