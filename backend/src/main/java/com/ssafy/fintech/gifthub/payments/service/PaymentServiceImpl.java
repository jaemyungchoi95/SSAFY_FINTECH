package com.ssafy.fintech.gifthub.payments.service;

import com.ssafy.fintech.gifthub.forks.repository.ForkRepository;
import com.ssafy.fintech.gifthub.forks.service.ForkService;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.global.util.BankingSystemUtil;
import com.ssafy.fintech.gifthub.notification.event.OrderCompletedEvent;
import com.ssafy.fintech.gifthub.payments.dto.PaymentResult;
import com.ssafy.fintech.gifthub.payments.dto.request.OfferPurchaseRequestDto;
import com.ssafy.fintech.gifthub.payments.dto.response.InstancePurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.OfferPurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.PaymentActionResponseDto;
import com.ssafy.fintech.gifthub.payments.entity.Payment;
import com.ssafy.fintech.gifthub.payments.repository.PaymentRepository;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final BankingSystemUtil bankingSystemUtil;
    private final ForkRepository forkRepository;
    private final ForkService forkService;
    private final ApplicationEventPublisher eventPublisher; //  이벤트 발행을 위한 의존성 추가
    private final com.ssafy.fintech.gifthub.global.service.RedisService redisService;

    @Transactional
    @Override
    public InstancePurchaseResponseDto instantPurchase(Long buyerUserId, Long postId) {
        log.info("즉시구매 시작 - postId: {}, buyerUserId: {}", postId, buyerUserId);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> CustomException.of(ErrorCode.POST_NOT_FOUND));

        if (!post.isActive()) {
            throw CustomException.of(ErrorCode.POST_NOT_ACTIVE);
        }

        User buyer = userRepository.findById(buyerUserId)
                .orElseThrow(() -> CustomException.of(ErrorCode.USER_NOT_FOUND));

        User seller = post.getSeller();

        if (seller.getId().equals(buyerUserId)) {
            throw CustomException.of(ErrorCode.SELF_PURCHASE_NOT_ALLOWED);
        }

        if (!bankingSystemUtil.hasEnoughBalance(buyer, post.getPrice())) {
            throw CustomException.of(ErrorCode.INSUFFICIENT_BALANCE);
        }

        Payment payment = Payment.startOfPaymentInstance(
                post.getPrice(),
                post,
                seller,
                buyer);

        Payment savedPayment = paymentRepository.save(payment);

        PaymentResult result = bankingSystemUtil.processPayment(payment);
        if (result.success()) {
            savedPayment.approve();
            post.markAsSold();

            // 기프티콘 소유주를 구매자로 변경
            post.getGifticon().transferOwnership(buyer);

            // 해당 게시글의 모든 PENDING 상태 가격 제안을 취소 처리
            int cancelledForksCount = forkRepository.cancelForksByPostId(postId);

            // Redis에 거래가 추가
            redisService.addPriceInfo(
                post.getGifticon().getMenu().getBrand().getName(),
                post.getGifticon().getMenu().getName(),
                post.getPrice()
            );

            //  즉시구매 완료 이벤트 발행 (판매자, 구매자 모두에게 알림)
            eventPublisher.publishEvent(new OrderCompletedEvent(
                    savedPayment.getId(),
                    post.getId(),
                    buyer.getId(),
                    seller.getId(),
                    null  // forkId는 null (즉시구매이므로)
            ));



            log.info("즉시구매 성공 - paymentId: {}, 새 소유주: {}, 취소된 가격 제안 수: {}",
                    savedPayment.getId(), buyer.getEmail(), cancelledForksCount);
        } else {
            savedPayment.fail();
            log.error("즉시구매 실패 - paymentId: {}, 사유: {}", savedPayment.getId(), result.message());
            throw CustomException.of(ErrorCode.PAYMENT_PROCESSING_FAILED);
        }

        return InstancePurchaseResponseDto.of(savedPayment);
    }

    @Transactional
    @Override
    public OfferPurchaseResponseDto createOffer(Long buyerUserId, Long postId, OfferPurchaseRequestDto request) {
        return forkService.createOffer(buyerUserId, postId, request);
    }

    @Transactional
    @Override
    public PaymentActionResponseDto approveOffer(Long forkId, Long sellerUserId) {
        return forkService.approveOffer(forkId, sellerUserId);
    }

    @Transactional
    @Override
    public PaymentActionResponseDto rejectOffer(Long forkId, Long sellerUserId) {
        return forkService.rejectOffer(forkId, sellerUserId);
    }

    @Transactional
    @Override
    public PaymentActionResponseDto cancelOffer(Long forkId, Long buyerUserId) {
        return forkService.cancelOffer(forkId, buyerUserId);
    }
}