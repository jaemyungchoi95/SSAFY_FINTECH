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
        Long forkId,
        Integer price,
        Integer offeredPrice,
        Long recipientUserId,
        String menuImageUrl
) {
    public static NotificationResponseDto from(Notification n, String menuImageUrl) {
        // 찔러보기 관련 알림인지 확인
        boolean isForkNotification = n.getType() == NotificationType.FORK_CREATED ||
                n.getType() == NotificationType.FORK_ACCEPTED ||
                n.getType() == NotificationType.FORK_REJECTED;

        Integer price = null;
        Integer offeredPrice = null;

        // 찔러보기 알림이고 필요한 관계 데이터가 있는 경우에만 가격 정보 포함
        if (isForkNotification && n.getFork() != null && n.getPost() != null) {
            price = n.getPost().getPrice();           // 원래 판매가
            offeredPrice = n.getFork().getOfferedPrice(); // 찔러본 가격
        }

        return new NotificationResponseDto(
                n.getId(),
                n.getTitle(),
                n.getType().name().toLowerCase(),
                n.isRead(),
                n.getCreatedAt(),
                n.getPost() != null ? n.getPost().getId() : null,
                n.getFork() != null ? n.getFork().getId() : null,
                price,
                offeredPrice,
                n.getRecipient().getId(),
                menuImageUrl
        );
    }
}