package com.ssafy.fintech.gifthub.forks.service;

import com.ssafy.fintech.gifthub.forks.entity.Fork;
import com.ssafy.fintech.gifthub.forks.entity.ForkStatus;
import com.ssafy.fintech.gifthub.forks.repository.ForkRepository;
import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.global.util.BankingSystemUtil;
import com.ssafy.fintech.gifthub.notification.event.ForkAcceptedEvent;
import com.ssafy.fintech.gifthub.notification.event.ForkCreatedEvent;
import com.ssafy.fintech.gifthub.notification.event.ForkRejectedEvent;
import com.ssafy.fintech.gifthub.notification.event.OrderCompletedEvent;
import com.ssafy.fintech.gifthub.payments.dto.request.OfferPurchaseRequestDto;
import com.ssafy.fintech.gifthub.payments.dto.response.MyOfferResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.OfferPurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.PaymentActionResponseDto;
import com.ssafy.fintech.gifthub.payments.entity.Payment;
import com.ssafy.fintech.gifthub.payments.repository.PaymentRepository;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ForkServiceImpl implements ForkService {

    private final ForkRepository forkRepository;
    private final PaymentRepository paymentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final BankingSystemUtil bankingSystemUtil;
    private final ApplicationEventPublisher eventPublisher; //  이벤트 발행을 위한 의존성 추가
    private final S3Service s3Service;
    private final com.ssafy.fintech.gifthub.global.service.RedisService redisService;

    @Transactional
    @Override
    public OfferPurchaseResponseDto createOffer(Long buyerUserId, Long postId, OfferPurchaseRequestDto request) {

        processExpiredOffers();

        log.info("가격제안 생성 시작 - postId: {}, buyerUserId: {}, offerPrice: {}",
                postId, buyerUserId, request.offerPrice());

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

        // 이미 PENDING 상태의 제안이 있는지 확인
        if (forkRepository.existsByPostAndBuyerAndStatus(post, buyer, ForkStatus.PENDING)) {
            throw CustomException.of(ErrorCode.DUPLICATE_OFFER);
        }

        if (!bankingSystemUtil.hasEnoughBalance(buyer, request.offerPrice())) {
            throw CustomException.of(ErrorCode.INSUFFICIENT_BALANCE);
        }

        // Fork 엔티티 생성
        Fork fork = Fork.createOffer(request.offerPrice(), post, buyer);
        fork = forkRepository.save(fork);

        // 제안 금액만큼 선결제 (에스크로 방식)
        boolean deductResult = bankingSystemUtil.deductBalance(buyer, request.offerPrice());
        if (!deductResult) {
            forkRepository.delete(fork);
            log.error("가격제안 선결제 실패 - forkId: {}, 사유: 잔액 부족 또는 차감 실패", fork.getId());
            throw CustomException.of(ErrorCode.INSUFFICIENT_BALANCE);
        }

        // 에스크로에 제안 금액 추가
        post.addOfferedPrice(request.offerPrice());
        postRepository.save(post);

        log.info("가격제안 생성 및 선결제 완료 - forkId: {}, 차감금액: {}, 에스크로 잔액: {}",
                fork.getId(), request.offerPrice(), post.getEscrowBalance());

        //  찔러보기 생성 이벤트 발행 (판매자에게 알림)
        eventPublisher.publishEvent(new ForkCreatedEvent(
                fork.getId(),
                postId,
                buyerUserId,
                seller.getId()
        ));

        return OfferPurchaseResponseDto.of(fork);
    }

    /**
     * 만료된 제안들을 자동으로 처리
     */
    @Transactional
    public void processExpiredOffers() {
        List<Fork> expiredOffers = forkRepository.findPendingOffers();

        for (Fork expiredFork : expiredOffers) {
            // 환불 처리
            boolean refundResult = bankingSystemUtil.addBalance(expiredFork.getBuyer(), expiredFork.getOfferedPrice());
            if (refundResult) {
                // 에스크로에서 차감
                expiredFork.getPost().deductOfferedPrice(expiredFork.getOfferedPrice());
                postRepository.save(expiredFork.getPost());
                // 상태를 OFFER_EXPIRED로 변경
                expiredFork.expire();
                log.info("만료된 제안 환불 완료 - forkId: {}, 환불금액: {}", expiredFork.getId(), expiredFork.getOfferedPrice());
            } else {
                log.error("만료된 제안 환불 실패 - forkId: {}, 환불금액: {}", expiredFork.getId(), expiredFork.getOfferedPrice());
            }
        }
    }

    @Transactional
    @Override
    public PaymentActionResponseDto approveOffer(Long forkId, Long sellerUserId) {
        processExpiredOffers();

        log.info("제안 수락 시작 - forkId: {}, sellerUserId: {}", forkId, sellerUserId);

        Fork fork = forkRepository.findById(forkId)
                .orElseThrow(() -> CustomException.of(ErrorCode.FORK_NOT_FOUND));

        if (!fork.getPost().getSeller().getId().equals(sellerUserId)) {
            throw CustomException.of(ErrorCode.UNAUTHORIZED_ACCESS);
        }

        if (!fork.isPending()) {
            throw CustomException.of(ErrorCode.FORK_ALREADY_PROCESSED);
        }

        if (!fork.getPost().isActive()) {
            throw CustomException.of(ErrorCode.POST_NOT_AVAILABLE);
        }

        // 이미 차감된 돈을 판매자에게 이체
        boolean transferResult = bankingSystemUtil.addBalance(fork.getPost().getSeller(), fork.getOfferedPrice());

        if (transferResult) {
            // Fork 상태를 ACCEPTED로 변경
            fork.accept();

            // Payment 엔티티 생성 (거래 완료 기록용)
            Payment payment = Payment.completeOfferPayment(fork);
            paymentRepository.save(payment);

            // 에스크로에서 수락된 제안 금액 차감
            fork.getPost().deductOfferedPrice(fork.getOfferedPrice());

            // 포스트를 판매 완료로 마킹
            fork.getPost().markAsSold();

            // 기프티콘 소유주를 구매자로 변경
            fork.getPost().getGifticon().transferOwnership(fork.getBuyer());

            // 다른 모든 PENDING 제안들을 자동으로 거절하고 환불
            refundOtherPendingOffers(fork.getPost(), fork);

            postRepository.save(fork.getPost());

            // Redis에 거래가 추가
            log.info("redisService.addPriceInfo");
            redisService.addPriceInfo(
                fork.getPost().getGifticon().getMenu().getBrand().getName(),
                fork.getPost().getGifticon().getMenu().getName(),
                fork.getOfferedPrice()
            );

            //  찔러보기 수락 이벤트 발행 (구매자에게 알림)
            eventPublisher.publishEvent(new ForkAcceptedEvent(
                    fork.getId(),
                    fork.getPost().getId(),
                    fork.getBuyer().getId(),
                    sellerUserId
            ));

            //  거래 완료 이벤트 발행 (판매자, 구매자 모두에게 알림)
            eventPublisher.publishEvent(new OrderCompletedEvent(
                    payment.getId(),
                    fork.getPost().getId(),
                    fork.getBuyer().getId(),
                    sellerUserId,
                    fork.getId()
            ));

            log.info("제안 수락 성공 - forkId: {}, 에스크로 잔액: {}",
                    forkId, fork.getPost().getEscrowBalance());
            return PaymentActionResponseDto.approved();
        } else {
            log.error("제안 수락 실패 - forkId: {}, 사유: 판매자 계좌 이체 실패", forkId);
            throw CustomException.of(ErrorCode.PAYMENT_FAILED);
        }
    }

    @Transactional
    @Override
    public PaymentActionResponseDto rejectOffer(Long forkId, Long sellerUserId) {
        processExpiredOffers();

        log.info("제안 거절 시작 - forkId: {}, sellerUserId: {}", forkId, sellerUserId);

        Fork fork = forkRepository.findById(forkId)
                .orElseThrow(() -> CustomException.of(ErrorCode.FORK_NOT_FOUND));

        if (!fork.getPost().getSeller().getId().equals(sellerUserId)) {
            throw CustomException.of(ErrorCode.UNAUTHORIZED_ACCESS);
        }

        if (!fork.isPending()) {
            throw CustomException.of(ErrorCode.FORK_ALREADY_PROCESSED);
        }

        // 구매자에게 환불
        boolean refundResult = bankingSystemUtil.addBalance(fork.getBuyer(), fork.getOfferedPrice());
        if (!refundResult) {
            log.error("제안 거절 중 환불 실패 - forkId: {}, 환불금액: {}", forkId, fork.getOfferedPrice());
            throw CustomException.of(ErrorCode.PAYMENT_PROCESSING_FAILED);
        }

        // 에스크로에서 제안 금액 차감
        fork.getPost().deductOfferedPrice(fork.getOfferedPrice());
        fork.getPost().validateEscrowBalance();
        postRepository.save(fork.getPost());

        // Fork 상태를 REJECTED로 변경
        fork.reject();

        //  찔러보기 거절 이벤트 발행 (구매자에게 알림)
        eventPublisher.publishEvent(new ForkRejectedEvent(
                fork.getId(),
                fork.getPost().getId(),
                fork.getBuyer().getId(),
                sellerUserId
        ));

        log.info("제안 거절 및 환불 완료 - forkId: {}, 환불금액: {}, 에스크로 잔액: {}",
                forkId, fork.getOfferedPrice(), fork.getPost().getEscrowBalance());

        return PaymentActionResponseDto.rejected();
    }

    @Transactional
    @Override
    public PaymentActionResponseDto cancelOffer(Long forkId, Long buyerUserId) {
        // 내 제안 취소 전에 만료된 제안들 처리
        processExpiredOffers();

        log.info("제안 취소 시작 - forkId: {}, buyerUserId: {}", forkId, buyerUserId);

        Fork fork = forkRepository.findById(forkId)
                .orElseThrow(() -> CustomException.of(ErrorCode.FORK_NOT_FOUND));

        if (!fork.getBuyer().getId().equals(buyerUserId)) {
            throw CustomException.of(ErrorCode.UNAUTHORIZED_ACCESS);
        }

        if (!fork.isPending()) {
            throw CustomException.of(ErrorCode.FORK_ALREADY_PROCESSED);
        }

        // 구매자에게 환불
        boolean refundResult = bankingSystemUtil.addBalance(fork.getBuyer(), fork.getOfferedPrice());
        if (!refundResult) {
            log.error("제안 취소 중 환불 실패 - forkId: {}, 환불금액: {}", forkId, fork.getOfferedPrice());
            throw CustomException.of(ErrorCode.PAYMENT_PROCESSING_FAILED);
        }

        // 에스크로에서 제안 금액 차감
        fork.getPost().deductOfferedPrice(fork.getOfferedPrice());
        fork.getPost().validateEscrowBalance();
        postRepository.save(fork.getPost());

        // Fork 삭제 (취소된 제안은 기록 불필요)
        forkRepository.delete(fork);

        log.info("제안 취소 및 환불 완료 - forkId: {}, 환불금액: {}, 에스크로 잔액: {}",
                forkId, fork.getOfferedPrice(), fork.getPost().getEscrowBalance());

        return PaymentActionResponseDto.canceled();
    }

    /**
     * 특정 제안이 수락되었을 때 같은 포스트의 다른 모든 PENDING 제안들을 거절하고 환불
     */
    private void refundOtherPendingOffers(Post post, Fork acceptedFork) {
        List<Fork> pendingOffers = forkRepository.findByPostAndStatus(post, ForkStatus.PENDING);

        for (Fork pendingFork : pendingOffers) {
            if (!pendingFork.getId().equals(acceptedFork.getId())) {
                // 환불 처리
                boolean refundResult = bankingSystemUtil.addBalance(pendingFork.getBuyer(), pendingFork.getOfferedPrice());
                if (refundResult) {
                    // 에스크로에서 차감
                    post.deductOfferedPrice(pendingFork.getOfferedPrice());
                    // 상태를 CANCELLED로 변경
                    pendingFork.cancel();
                    log.info("자동 환불 완료 - forkId: {}, 환불금액: {}", pendingFork.getId(), pendingFork.getOfferedPrice());
                } else {
                    log.error("자동 환불 실패 - forkId: {}, 환불금액: {}", pendingFork.getId(), pendingFork.getOfferedPrice());
                }
            }
        }
    }

    // 내가 제안한 가격 제안 조회
    @Override
    public SliceResponseDto<MyOfferResponseDto> getMyOffers(Long buyerUserId, String cursor, int limit) {
        // 내 제안 조회 전 만료된 제안들 처리
        processExpiredOffers();

        log.info("내 제안 목록 조회 - buyerUserId: {}, cursor: {}, limit: {}", buyerUserId, cursor, limit);

        User buyer = userRepository.findById(buyerUserId)
                .orElseThrow(() -> CustomException.of(ErrorCode.USER_NOT_FOUND));

        // 커서 디코딩
        CursorTokenUtil.Payload cursorPayload = CursorTokenUtil.decodeOrNull(cursor);
        LocalDateTime createdAt = null;
        Long id = null;

        if (cursorPayload != null) {
            createdAt = cursorPayload.k1AsDateTime();
            id = cursorPayload.k2();
        }

        // limit + 1로 조회해서 hasNext 확인
        Pageable pageable = PageRequest.of(0, limit + 1);
        List<Fork> forks = forkRepository.findByBuyerWithCursor(buyer, createdAt, id, pageable);

        // hasNext 판단 및 마지막 요소 제거
        boolean hasNext = forks.size() > limit;
        if (hasNext) {
            forks.removeLast();
        }

        // 응답 데이터 변환
        List<MyOfferResponseDto> responses = forks.stream()
                .map(fork -> {
                    String s3ImageUrl = null;
                    if (fork.getPost().getGifticon().getS3Image() != null) {
                        s3ImageUrl = s3Service.getPresignedUrl(
                                fork.getPost().getGifticon().getS3Image().getBucket(),
                                fork.getPost().getGifticon().getS3Image().getS3Key()
                        );
                    }
                    return MyOfferResponseDto.fromFork(fork, s3ImageUrl);
                })
                .toList();

        // 다음 커서 생성
        String nextCursor = null;
        if (hasNext && !forks.isEmpty()) {
            Fork lastFork = forks.getLast();
            nextCursor = CursorTokenUtil.encodeLatest(lastFork.getCreatedAt(), lastFork.getId());
        }

        return SliceResponseDto.of(nextCursor, responses);
    }
}