package com.ssafy.fintech.gifthub.payments.dto;

import com.ssafy.fintech.gifthub.payments.entity.Payment;

/**
 * 결제 처리 결과를 나타내는 record
 * BankingSystemUtil.processPayment() 메서드의 반환 타입
 */
public record PaymentResult(
        boolean success,
        String message,
        Payment payment
) {
    public static PaymentResult success(Payment payment) {
        return new PaymentResult(true, "결제가 성공적으로 완료되었습니다.", payment);
    }

    public static PaymentResult failure(String message, Payment payment) {
        return new PaymentResult(false, message, payment);
    }

    public static PaymentResult insufficientBalance(Payment payment) {
        return new PaymentResult(
                false,
                "구매자의 잔액이 부족하여 결제를 완료할 수 없습니다.",
                payment
        );
    }
}