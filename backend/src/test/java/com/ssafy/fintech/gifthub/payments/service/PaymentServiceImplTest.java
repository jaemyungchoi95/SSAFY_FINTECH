package com.ssafy.fintech.gifthub.payments.service;

import com.ssafy.fintech.gifthub.forks.service.ForkService;
import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.global.util.BankingSystemUtil;
import com.ssafy.fintech.gifthub.payments.dto.PaymentResult;
import com.ssafy.fintech.gifthub.payments.dto.request.OfferPurchaseRequestDto;
import com.ssafy.fintech.gifthub.payments.dto.response.InstancePurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.OfferPurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.PaymentActionResponseDto;
import com.ssafy.fintech.gifthub.payments.entity.Payment;
import com.ssafy.fintech.gifthub.payments.entity.PaymentStatus;
import com.ssafy.fintech.gifthub.payments.entity.PaymentType;
import com.ssafy.fintech.gifthub.payments.repository.PaymentRepository;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentServiceImpl 테스트")
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BankingSystemUtil bankingSystemUtil;

    @Mock
    private ForkService forkService;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private User buyer;
    private User seller;
    private Post post;
    private Payment payment;
    private Gifticon gifticon;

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

        gifticon = Gifticon.builder()
                .id(1L)
                .status(GifticonStatus.FOR_SALE)
                .build();

        post = Post.builder()
                .id(1L)
                .price(10000)
                .isActive(true)
                .totalOfferedPrice(0)
                .seller(seller)
                .gifticon(gifticon)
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
    @DisplayName("즉시구매 성공")
    void instantPurchase_Success() {
        // given
        given(postRepository.findById(1L)).willReturn(Optional.of(post));
        given(userRepository.findById(1L)).willReturn(Optional.of(buyer));
        given(bankingSystemUtil.hasEnoughBalance(buyer, 10000)).willReturn(true);
        given(paymentRepository.save(any(Payment.class))).willReturn(payment);
        given(bankingSystemUtil.processPayment(any(Payment.class))).willReturn(PaymentResult.success(payment));

        // when
        InstancePurchaseResponseDto result = paymentService.instantPurchase(1L, 1L);

        // then
        assertThat(result).isNotNull();
        assertThat(result.paymentId()).isEqualTo(1L);

        verify(paymentRepository).save(any(Payment.class));
        verify(bankingSystemUtil).processPayment(any(Payment.class));
    }

    @Test
    @DisplayName("즉시구매 실패 - 존재하지 않는 포스트")
    void instantPurchase_PostNotFound() {
        // given
        given(postRepository.findById(1L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> paymentService.instantPurchase(1L, 1L))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.POST_NOT_FOUND);
    }

    @Test
    @DisplayName("즉시구매 실패 - 비활성화된 포스트")
    void instantPurchase_PostNotActive() {
        // given
        post = Post.builder()
                .id(1L)
                .price(10000)
                .isActive(false)
                .totalOfferedPrice(0)
                .seller(seller)
                .gifticon(gifticon)
                .build();

        given(postRepository.findById(1L)).willReturn(Optional.of(post));

        // when & then
        assertThatThrownBy(() -> paymentService.instantPurchase(1L, 1L))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.POST_NOT_ACTIVE);
    }

    @Test
    @DisplayName("즉시구매 실패 - 존재하지 않는 사용자")
    void instantPurchase_UserNotFound() {
        // given
        given(postRepository.findById(1L)).willReturn(Optional.of(post));
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> paymentService.instantPurchase(1L, 1L))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.USER_NOT_FOUND);
    }

    @Test
    @DisplayName("즉시구매 실패 - 자기 자신 구매")
    void instantPurchase_SelfPurchase() {
        // given
        given(postRepository.findById(1L)).willReturn(Optional.of(post));
        given(userRepository.findById(2L)).willReturn(Optional.of(seller)); // seller의 ID로 구매 시도

        // when & then
        assertThatThrownBy(() -> paymentService.instantPurchase(2L, 1L))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.SELF_PURCHASE_NOT_ALLOWED);
    }

    @Test
    @DisplayName("즉시구매 실패 - 잔액 부족")
    void instantPurchase_InsufficientBalance() {
        // given
        given(postRepository.findById(1L)).willReturn(Optional.of(post));
        given(userRepository.findById(1L)).willReturn(Optional.of(buyer));
        given(bankingSystemUtil.hasEnoughBalance(buyer, 10000)).willReturn(false);

        // when & then
        assertThatThrownBy(() -> paymentService.instantPurchase(1L, 1L))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INSUFFICIENT_BALANCE);
    }

    @Test
    @DisplayName("즉시구매 실패 - 결제 처리 실패")
    void instantPurchase_PaymentProcessingFailed() {
        // given
        given(postRepository.findById(1L)).willReturn(Optional.of(post));
        given(userRepository.findById(1L)).willReturn(Optional.of(buyer));
        given(bankingSystemUtil.hasEnoughBalance(buyer, 10000)).willReturn(true);
        given(paymentRepository.save(any(Payment.class))).willReturn(payment);
        given(bankingSystemUtil.processPayment(any(Payment.class))).willReturn(PaymentResult.failure("결제 실패", payment));

        // when & then
        assertThatThrownBy(() -> paymentService.instantPurchase(1L, 1L))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAYMENT_PROCESSING_FAILED);
    }

    @Test
    @DisplayName("가격제안 생성 - ForkService 위임")
    void createOffer_DelegateToForkService() {
        // given
        OfferPurchaseRequestDto request = new OfferPurchaseRequestDto(8000);
        OfferPurchaseResponseDto expectedResponse = new OfferPurchaseResponseDto(1L, "PENDING");

        given(forkService.createOffer(1L, 1L, request)).willReturn(expectedResponse);

        // when
        OfferPurchaseResponseDto result = paymentService.createOffer(1L, 1L, request);

        // then
        assertThat(result).isEqualTo(expectedResponse);
        verify(forkService).createOffer(1L, 1L, request);
    }

    @Test
    @DisplayName("가격제안 수락 - ForkService 위임")
    void approveOffer_DelegateToForkService() {
        // given
        PaymentActionResponseDto expectedResponse = PaymentActionResponseDto.approved();

        given(forkService.approveOffer(1L, 2L)).willReturn(expectedResponse);

        // when
        PaymentActionResponseDto result = paymentService.approveOffer(1L, 2L);

        // then
        assertThat(result).isEqualTo(expectedResponse);
        verify(forkService).approveOffer(1L, 2L);
    }

    @Test
    @DisplayName("가격제안 거절 - ForkService 위임")
    void rejectOffer_DelegateToForkService() {
        // given
        PaymentActionResponseDto expectedResponse = PaymentActionResponseDto.rejected();

        given(forkService.rejectOffer(1L, 2L)).willReturn(expectedResponse);

        // when
        PaymentActionResponseDto result = paymentService.rejectOffer(1L, 2L);

        // then
        assertThat(result).isEqualTo(expectedResponse);
        verify(forkService).rejectOffer(1L, 2L);
    }

    @Test
    @DisplayName("가격제안 취소 - ForkService 위임")
    void cancelOffer_DelegateToForkService() {
        // given
        PaymentActionResponseDto expectedResponse = PaymentActionResponseDto.canceled();

        given(forkService.cancelOffer(1L, 1L)).willReturn(expectedResponse);

        // when
        PaymentActionResponseDto result = paymentService.cancelOffer(1L, 1L);

        // then
        assertThat(result).isEqualTo(expectedResponse);
        verify(forkService).cancelOffer(1L, 1L);
    }
}