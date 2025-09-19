package com.ssafy.fintech.gifthub.payments.dto.response;

import com.ssafy.fintech.gifthub.payments.entity.Payment;

public record InstancePurchaseResponseDto(
        Long paymentId,
        String status
) {
    public static InstancePurchaseResponseDto of(Payment payment) {
        return new InstancePurchaseResponseDto(
                payment.getId(),
                payment.getStatus().name()
        );
    }
}