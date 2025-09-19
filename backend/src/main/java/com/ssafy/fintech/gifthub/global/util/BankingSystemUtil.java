package com.ssafy.fintech.gifthub.global.util;

import com.ssafy.fintech.gifthub.payments.dto.PaymentResult;
import com.ssafy.fintech.gifthub.payments.dto.TransferResult;
import com.ssafy.fintech.gifthub.payments.entity.Payment;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 사용자 잔액 관리와 결제 처리를 담당하는 유틸리티 클래스
 * 모든 돈 관련 로직을 중앙화하여 처리
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BankingSystemUtil {

    private final UserRepository userRepository;

    public boolean hasEnoughBalance(User user, int amount) {
        if (amount <= 0) {
            log.warn("Invalid amount for balance check: {}", amount);
            return false;
        }

        boolean hasBalance = user.getBalance() >= amount;
        log.debug("Balance check for user {}: requested={}, available={}, sufficient={}",
                user.getId(), amount, user.getBalance(), hasBalance);

        return hasBalance;
    }

    /**
     * 사용자 잔액 차감 (트랜잭션 내에서 호출되어야 함)
     */
    public boolean deductBalance(User user, int amount) {
        if (amount <= 0) {
            log.error("차감할 금액은 0보다 커야 합니다: amount={}", amount);
            return false;
        }

        if (!hasEnoughBalance(user, amount)) {
            log.error("잔액이 부족합니다: userId={}, balance={}, amount={}",
                    user.getId(), user.getBalance(), amount);
            return false;
        }

        int newBalance = user.getBalance() - amount;
        user.setBalance(newBalance);
        userRepository.save(user);

        log.info("Balance deducted: user={}, amount={}, newBalance={}",
                user.getId(), amount, newBalance);
        return true;
    }

    /**
     * 사용자 잔액 증가 (트랜잭션 내에서 호출되어야 함)
     */
    public boolean addBalance(User user, int amount) {
        if (amount <= 0) {
            log.error("증가할 금액은 0보다 커야 합니다: amount={}", amount);
            return false;
        }

        int newBalance = user.getBalance() + amount;
        user.setBalance(newBalance);
        userRepository.save(user);

        log.info("Balance added: user={}, amount={}, newBalance={}",
                user.getId(), amount, newBalance);
        return true;
    }

    /**
     * 계좌 이체 (구매자 → 판매자)
     */
    @Transactional
    public TransferResult transfer(User from, User to, int amount) {
        log.info("Transfer initiated: from={}, to={}, amount={}",
                from.getId(), to.getId(), amount);

        // 입력 검증
        if (amount <= 0) {
            return TransferResult.failure("이체 금액은 0보다 커야 합니다.");
        }

        if (from.getId().equals(to.getId())) {
            return TransferResult.failure("자신에게는 이체할 수 없습니다.");
        }

        // 잔액 확인
        if (!hasEnoughBalance(from, amount)) {
            return TransferResult.insufficientBalance(amount, from.getBalance());
        }

        // 이체 실행
        if (!deductBalance(from, amount)) {
            return TransferResult.failure("송금자 계좌에서 차감 실패");
        }

        if (!addBalance(to, amount)) {
            // 차감은 성공했지만 증가 실패 시 롤백
            addBalance(from, amount);
            return TransferResult.failure("수취인 계좌에 입금 실패");
        }

        log.info("Transfer completed successfully: from={}, to={}, amount={}",
                from.getId(), to.getId(), amount);

        return TransferResult.success(amount);
    }

    /**
     * 결제 처리 (INSTANCE/OFFER 공통)
     * Payment 객체의 상태를 업데이트하고 실제 이체를 수행
     */
    @Transactional
    public PaymentResult processPayment(Payment payment) {
        log.info("Payment processing initiated: paymentId={}, type={}, amount={}",
                payment.getId(), payment.getType(), payment.getFinalPrice());

        // 이체 실행
        TransferResult transferResult = transfer(
                payment.getBuyer(),
                payment.getSeller(),
                payment.getFinalPrice()
        );

        if (transferResult.success()) {
            // 결제 성공
            payment.approve();
            log.info("Payment approved: paymentId={}", payment.getId());
            return PaymentResult.success(payment);
        } else {
            // 결제 실패
            payment.cancel();
            log.warn("Payment failed: paymentId={}, reason={}",
                    payment.getId(), transferResult.message());

            if (transferResult.message().contains("잔액이 부족")) {
                return PaymentResult.insufficientBalance(payment);
            } else {
                return PaymentResult.failure(transferResult.message(), payment);
            }
        }
    }
}
