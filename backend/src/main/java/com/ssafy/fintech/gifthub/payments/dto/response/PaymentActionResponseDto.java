package com.ssafy.fintech.gifthub.payments.dto.response;

/**
 * 결제 액션 응답 DTO (수락/거절/취소)
 */
public record PaymentActionResponseDto(
        String status,
        String message
) {
    public static PaymentActionResponseDto of(String status, String message) {
        return new PaymentActionResponseDto(status, message);
    }

    public static PaymentActionResponseDto approved() {
        return new PaymentActionResponseDto("APPROVED", "제안이 수락되었습니다.");
    }

    public static PaymentActionResponseDto rejected() {
        return new PaymentActionResponseDto("REJECTED", "제안이 거절되었습니다.");
    }

    public static PaymentActionResponseDto canceled() {
        return new PaymentActionResponseDto("CANCELED", "제안이 취소되었습니다.");
    }
}