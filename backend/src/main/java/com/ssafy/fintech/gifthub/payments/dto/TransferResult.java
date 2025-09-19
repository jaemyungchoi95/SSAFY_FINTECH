package com.ssafy.fintech.gifthub.payments.dto;

/**
 * 계좌 이체 결과를 나타내는 record
 * BankingSystemUtil.transfer() 메서드의 반환 타입
 */
public record TransferResult(
        boolean success,
        String message,
        int transferredAmount
) {
    public static TransferResult success(int amount) {
        return new TransferResult(true, "이체가 성공적으로 완료되었습니다.", amount);
    }

    public static TransferResult failure(String message) {
        return new TransferResult(false, message, 0);
    }

    public static TransferResult insufficientBalance(int requestedAmount, int availableBalance) {
        return new TransferResult(
                false,
                String.format("잔액이 부족합니다. 요청 금액: %d원, 사용 가능 금액: %d원", requestedAmount, availableBalance),
                0
        );
    }
}