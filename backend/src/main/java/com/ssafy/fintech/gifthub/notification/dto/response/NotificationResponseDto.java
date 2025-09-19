package com.ssafy.fintech.gifthub.notification.dto.response;

import com.ssafy.fintech.gifthub.notification.entity.Notification;
import com.ssafy.fintech.gifthub.notification.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponseDto(
        Long id,
        String title,
        String type,
        boolean isRead,
        LocalDateTime createdAt,
        Long postId,
        Long forkId
) {
    public static NotificationResponseDto from(Notification n) {
        return new NotificationResponseDto(
                n.getId(),
                n.getTitle(),
                n.getType().name().toLowerCase(),
                n.isRead(),
                n.getCreatedAt(),
                n.getPost() != null ? n.getPost().getId() : null,
                n.getFork() != null ? n.getFork().getId() : null
        );
    }
}
