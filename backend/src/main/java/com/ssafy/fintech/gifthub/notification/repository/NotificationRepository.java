package com.ssafy.fintech.gifthub.notification.repository;

import com.ssafy.fintech.gifthub.notification.entity.Notification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 첫 페이지(최신순)
    @Query("SELECT n FROM Notification n " +
           "WHERE n.recipient.id = :userId " +
           "ORDER BY n.createdAt DESC, n.id DESC")
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(
            @Param("userId") Long userId,
            Pageable pageable
    );

    // 커서 기반 페이징 (createdAt, id)
    @Query("SELECT n FROM Notification n " +
           "WHERE n.recipient.id = :userId " +
           "AND (n.createdAt < :cursorCreatedAt OR (n.createdAt = :cursorCreatedAt AND n.id < :cursorId)) " +
           "ORDER BY n.createdAt DESC, n.id DESC")
    List<Notification> findByRecipientIdWithCursor(
            @Param("userId") Long userId,
            @Param("cursorCreatedAt") LocalDateTime cursorCreatedAt,
            @Param("cursorId") Long cursorId,
            Pageable pageable
    );

    // 미확인 알림 개수
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.recipient.id = :userId AND n.isRead = false")
    int countUnreadByRecipientId(@Param("userId") Long userId);

    // 개별 알림 조회
    Optional<Notification> findByIdAndRecipientId(Long id, Long recipientId);
}



