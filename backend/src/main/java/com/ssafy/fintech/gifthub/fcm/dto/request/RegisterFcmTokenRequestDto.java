package com.ssafy.fintech.gifthub.fcm.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RegisterFcmTokenRequestDto(
        @NotBlank(message = "FCM 토큰은 필수입니다.")
        String token
) {
}
