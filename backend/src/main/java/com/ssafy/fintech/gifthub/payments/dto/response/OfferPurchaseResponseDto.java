package com.ssafy.fintech.gifthub.payments.dto.response;

import com.ssafy.fintech.gifthub.forks.entity.Fork;
import com.ssafy.fintech.gifthub.payments.entity.Payment;

/**
 * 가격 제안 응답 DTO
 */
public record OfferPurchaseResponseDto(
        Long forkId,
        String status
) {
    public static OfferPurchaseResponseDto of(Fork fork) {
        return new OfferPurchaseResponseDto(
                fork.getId(),
                fork.getStatus().name()
        );
    }

    @Deprecated
    public static OfferPurchaseResponseDto of(Payment payment) {
        return new OfferPurchaseResponseDto(
                payment.getId(),
                payment.getStatus().name()
        );
    }
}