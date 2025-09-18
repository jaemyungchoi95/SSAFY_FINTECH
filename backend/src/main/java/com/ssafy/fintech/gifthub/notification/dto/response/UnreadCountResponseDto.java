package com.ssafy.fintech.gifthub.notification.dto.response;

public record UnreadCountResponseDto(
        int unread
) {
    public static UnreadCountResponseDto of(int unread) {
        return new UnreadCountResponseDto(unread);
    }
}
