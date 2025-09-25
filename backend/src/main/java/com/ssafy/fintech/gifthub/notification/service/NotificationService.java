package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.notification.dto.response.NotificationListResponseDto;
import com.ssafy.fintech.gifthub.notification.dto.response.NotificationResponseDto;
import com.ssafy.fintech.gifthub.notification.dto.response.UnreadCountResponseDto;
import com.ssafy.fintech.gifthub.notification.entity.NotificationType;
import org.springframework.transaction.annotation.Transactional;

public interface NotificationService {

    @Transactional
    NotificationResponseDto createNotification(Long recipientUserId, String title, String body,
                                               NotificationType type, Long postId, Long forkId);

    @Transactional
    NotificationResponseDto createNotification(Long recipientUserId, String title, String body,
                                               NotificationType type, Long postId, Long forkId, Long gifticonId);

    NotificationListResponseDto getMyNotifications(Long userId, String cursor, int limit);

    UnreadCountResponseDto getUnreadCount(Long userId);

    @Transactional
    void markAsRead(Long userId, Long notificationId);
}