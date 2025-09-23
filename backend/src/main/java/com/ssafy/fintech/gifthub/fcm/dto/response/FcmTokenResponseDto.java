package com.ssafy.fintech.gifthub.fcm.dto.response;

import com.ssafy.fintech.gifthub.fcm.entity.FcmToken;

import java.time.LocalDateTime;

public record FcmTokenResponseDto(
        Long id,
        String token,
        LocalDateTime createdAt,
        LocalDateTime expiredAt,
        boolean isExpired
) {
    public static FcmTokenResponseDto from(FcmToken fcmToken) {
        return new FcmTokenResponseDto(
                fcmToken.getId(),
                fcmToken.getToken(),
                fcmToken.getCreatedAt(),
                fcmToken.getExpiredAt(),
                fcmToken.isExpired()
        );
    }
}
