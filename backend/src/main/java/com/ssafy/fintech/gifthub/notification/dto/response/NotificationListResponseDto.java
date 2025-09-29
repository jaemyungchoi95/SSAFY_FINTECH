package com.ssafy.fintech.gifthub.notification.dto.response;

import java.util.List;

public record NotificationListResponseDto(
        String cursor,
        int limit,
        List<NotificationResponseDto> notifications
) {
    public static NotificationListResponseDto of(String cursor, int limit, List<NotificationResponseDto> notifications) {
        return new NotificationListResponseDto(cursor, limit, notifications);
    }
}



