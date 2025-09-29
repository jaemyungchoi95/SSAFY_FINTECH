package com.ssafy.fintech.gifthub.notification.dto.response;

public record UnreadCountResponseDto(
        long unread
) {
    public static UnreadCountResponseDto of(long unread) {
        return new UnreadCountResponseDto(unread);
    }
}
