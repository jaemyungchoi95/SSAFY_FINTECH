package com.ssafy.fintech.gifthub.notification.dto.response;

import com.ssafy.fintech.gifthub.notification.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponseDto(
        Long id,
        String title,
        String type,
        String price,
        String offeredPrice,
        boolean isRead,
        LocalDateTime expiresAt,
        LocalDateTime createdAt,
        Long postId
) {
    public static NotificationResponseDto of(Long id, String title, NotificationType type, 
                                           String price, String offeredPrice, boolean isRead,
                                           LocalDateTime expiresAt, LocalDateTime createdAt, Long postId) {
        return new NotificationResponseDto(
                id,
                title,
                type.name().toLowerCase(), // FORK_CREATED -> fork_created
                price,
                offeredPrice,
                isRead,
                expiresAt,
                createdAt,
                postId
        );
    }
}
