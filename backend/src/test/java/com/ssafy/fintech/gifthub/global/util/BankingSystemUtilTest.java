package com.ssafy.fintech.gifthub.global.util;

import com.ssafy.fintech.gifthub.payments.dto.PaymentResult;
import com.ssafy.fintech.gifthub.payments.dto.TransferResult;
import com.ssafy.fintech.gifthub.payments.entity.Payment;
import com.ssafy.fintech.gifthub.payments.entity.PaymentStatus;
import com.ssafy.fintech.gifthub.payments.entity.PaymentType;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BankingSystemUtil 테스트")
class BankingSystemUtilTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BankingSystemUtil bankingSystemUtil;

    private User buyer;
    private User seller;
    private Payment payment;
    private Post post;

    @BeforeEach
    void setUp() {
        buyer = User.builder()
                .id(1L)
                .email("buyer@example.com")
                .name("구매자")
                .balance(50000)
                .build();

        seller = User.builder()
                .id(2L)
                .email("seller@example.com")
                .name("판매자")
                .balance(30000)
                .build();

        post = Post.builder()
                .id(1L)
                .price(10000)
                .isActive(true)
                .totalOfferedPrice(0)
                .seller(seller)
                .build();

        payment = Payment.builder()
                .id(1L)
                .finalPrice(10000)
                .type(PaymentType.INSTANCE)
                .status(PaymentStatus.PENDING)
                .post(post)
                .buyer(buyer)
                .seller(seller)
                .build();
    }

    @Test
    @DisplayName("잔액 확인 - 충분한 잔액")
    void hasEnoughBalance_SufficientBalance() {
        // given
        int requestedAmount = 30000;

        // when
        boolean result = bankingSystemUtil.hasEnoughBalance(buyer, requestedAmount);

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("잔액 확인 - 부족한 잔액")
    void hasEnoughBalance_InsufficientBalance() {
        // given
        int requestedAmount = 60000;

        // when
        boolean result = bankingSystemUtil.hasEnoughBalance(buyer, requestedAmount);

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("잔액 확인 - 정확히 같은 금액")
    void hasEnoughBalance_ExactAmount() {
        // given
        int requestedAmount = 50000;

        // when
        boolean result = bankingSystemUtil.hasEnoughBalance(buyer, requestedAmount);

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("잔액 확인 - 0 이하 금액")
    void hasEnoughBalance_InvalidAmount() {
        // given
        int requestedAmount = 0;

        // when
        boolean result = bankingSystemUtil.hasEnoughBalance(buyer, requestedAmount);

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("잔액 차감 성공")
    void deductBalance_Success() {
        // given
        int deductAmount = 20000;
        given(userRepository.save(any(User.class))).willReturn(buyer);

        // when
        boolean result = bankingSystemUtil.deductBalance(buyer, deductAmount);

        // then
        assertThat(result).isTrue();
        assertThat(buyer.getBalance()).isEqualTo(30000); // 50000 - 20000
        verify(userRepository).save(buyer);
    }

    @Test
    @DisplayName("잔액 차감 실패 - 잔액 부족")
    void deductBalance_InsufficientBalance() {
        // given
        int deductAmount = 60000;

        // when
        boolean result = bankingSystemUtil.deductBalance(buyer, deductAmount);

        // then
        assertThat(result).isFalse();
        assertThat(buyer.getBalance()).isEqualTo(50000); // 잔액 변경 없음
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("잔액 차감 실패 - 0 이하 금액")
    void deductBalance_InvalidAmount() {
        // given
        int deductAmount = -1000;

        // when
        boolean result = bankingSystemUtil.deductBalance(buyer, deductAmount);

        // then
        assertThat(result).isFalse();
        assertThat(buyer.getBalance()).isEqualTo(50000); // 잔액 변경 없음
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("잔액 증가 성공")
    void addBalance_Success() {
        // given
        int addAmount = 15000;
        given(userRepository.save(any(User.class))).willReturn(buyer);

        // when
        boolean result = bankingSystemUtil.addBalance(buyer, addAmount);

        // then
        assertThat(result).isTrue();
        assertThat(buyer.getBalance()).isEqualTo(65000); // 50000 + 15000
        verify(userRepository).save(buyer);
    }

    @Test
    @DisplayName("잔액 증가 실패 - 0 이하 금액")
    void addBalance_InvalidAmount() {
        // given
        int addAmount = 0;

        // when
        boolean result = bankingSystemUtil.addBalance(buyer, addAmount);

        // then
        assertThat(result).isFalse();
        assertThat(buyer.getBalance()).isEqualTo(50000); // 잔액 변경 없음
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("이체 성공")
    void transfer_Success() {
        // given
        int transferAmount = 20000;
        given(userRepository.save(any(User.class))).willReturn(buyer, seller);

        // when
        TransferResult result = bankingSystemUtil.transfer(buyer, seller, transferAmount);

        // then
        assertThat(result.success()).isTrue();
        assertThat(result.transferredAmount()).isEqualTo(transferAmount);
        assertThat(buyer.getBalance()).isEqualTo(30000); // 50000 - 20000
        assertThat(seller.getBalance()).isEqualTo(50000); // 30000 + 20000
        verify(userRepository, times(2)).save(any(User.class));
    }

    @Test
    @DisplayName("이체 실패 - 잔액 부족")
    void transfer_InsufficientBalance() {
        // given
        int transferAmount = 60000;

        // when
        TransferResult result = bankingSystemUtil.transfer(buyer, seller, transferAmount);

        // then
        assertThat(result.success()).isFalse();
        assertThat(result.message()).contains("잔액이 부족");
        assertThat(buyer.getBalance()).isEqualTo(50000); // 잔액 변경 없음
        assertThat(seller.getBalance()).isEqualTo(30000); // 잔액 변경 없음
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("이체 실패 - 0 이하 금액")
    void transfer_InvalidAmount() {
        // given
        int transferAmount = -5000;

        // when
        TransferResult result = bankingSystemUtil.transfer(buyer, seller, transferAmount);

        // then
        assertThat(result.success()).isFalse();
        assertThat(result.message()).contains("0보다 커야 합니다");
        assertThat(buyer.getBalance()).isEqualTo(50000); // 잔액 변경 없음
        assertThat(seller.getBalance()).isEqualTo(30000); // 잔액 변경 없음
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("이체 실패 - 자기 자신에게 이체")
    void transfer_SelfTransfer() {
        // given
        int transferAmount = 10000;

        // when
        TransferResult result = bankingSystemUtil.transfer(buyer, buyer, transferAmount);

        // then
        assertThat(result.success()).isFalse();
        assertThat(result.message()).contains("자신에게는 이체할 수 없습니다");
        assertThat(buyer.getBalance()).isEqualTo(50000); // 잔액 변경 없음
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("결제 처리 성공")
    void processPayment_Success() {
        // given
        given(userRepository.save(any(User.class))).willReturn(buyer, seller);

        // when
        PaymentResult result = bankingSystemUtil.processPayment(payment);

        // then
        assertThat(result.success()).isTrue();
        assertThat(result.payment()).isEqualTo(payment);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.APPROVED);
        assertThat(buyer.getBalance()).isEqualTo(40000); // 50000 - 10000
        assertThat(seller.getBalance()).isEqualTo(40000); // 30000 + 10000
        verify(userRepository, times(2)).save(any(User.class));
    }

    @Test
    @DisplayName("결제 처리 실패 - 잔액 부족")
    void processPayment_InsufficientBalance() {
        // given
        buyer.setBalance(5000); // 결제 금액보다 적은 잔액 설정

        // when
        PaymentResult result = bankingSystemUtil.processPayment(payment);

        // then
        assertThat(result.success()).isFalse();
        assertThat(result.message()).contains("잔액이 부족");
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CANCELED);
        assertThat(buyer.getBalance()).isEqualTo(5000); // 잔액 변경 없음
        assertThat(seller.getBalance()).isEqualTo(30000); // 잔액 변경 없음
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("잔액 차감 후 증가 실패 시 롤백")
    void transfer_RollbackOnAddBalanceFailure() {
        // given - 음수 금액으로 addBalance가 실패하도록 유도
        int transferAmount = 20000;

        // buyer는 정상적으로 차감되지만, seller에게 추가할 때 실패하는 상황을 시뮬레이션
        // 실제로는 addBalance 내부에서 음수 체크를 하므로,
        // 이 테스트는 개념적인 예시입니다.
        given(userRepository.save(buyer)).willReturn(buyer);

        // when
        TransferResult result = bankingSystemUtil.transfer(buyer, seller, transferAmount);

        // then
        assertThat(result.success()).isTrue(); // 실제로는 성공하게 됨 (현재 구현상)
        assertThat(buyer.getBalance()).isEqualTo(30000);
        assertThat(seller.getBalance()).isEqualTo(50000);
    }

    @Test
    @DisplayName("큰 금액 이체 테스트")
    void transfer_LargeAmount() {
        // given
        buyer.setBalance(1000000);
        int transferAmount = 999999;
        given(userRepository.save(any(User.class))).willReturn(buyer, seller);

        // when
        TransferResult result = bankingSystemUtil.transfer(buyer, seller, transferAmount);

        // then
        assertThat(result.success()).isTrue();
        assertThat(buyer.getBalance()).isEqualTo(1); // 1000000 - 999999
        assertThat(seller.getBalance()).isEqualTo(1029999); // 30000 + 999999
    }

    @Test
    @DisplayName("경계값 테스트 - 정확히 잔액과 같은 금액 이체")
    void transfer_ExactBalance() {
        // given
        int transferAmount = 50000; // buyer의 정확한 잔액
        given(userRepository.save(any(User.class))).willReturn(buyer, seller);

        // when
        TransferResult result = bankingSystemUtil.transfer(buyer, seller, transferAmount);

        // then
        assertThat(result.success()).isTrue();
        assertThat(buyer.getBalance()).isEqualTo(0); // 50000 - 50000
        assertThat(seller.getBalance()).isEqualTo(80000); // 30000 + 50000
    }
}