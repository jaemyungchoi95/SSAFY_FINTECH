package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.forks.entity.Fork;
import com.ssafy.fintech.gifthub.forks.repository.ForkRepository;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.payments.entity.Payment;
import com.ssafy.fintech.gifthub.payments.repository.PaymentRepository;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j(topic = "NotificationDataService")
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class NotificationDataService {

    private final PostRepository postRepository;
    private final ForkRepository forkRepository;
    private final PaymentRepository paymentRepository;

    public PostNotificationData getPostNotificationData(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> CustomException.of(ErrorCode.POST_NOT_FOUND));

        String menuName = post.getGifticon().getMenu().getName();
        int postPrice = post.getPrice();

        return new PostNotificationData(menuName, postPrice);
    }

    //  Fork 데이터 조회 메서드 추가
    public ForkNotificationData getForkNotificationData(Long forkId) {
        Fork fork = forkRepository.findById(forkId)
                .orElseThrow(() -> CustomException.of(ErrorCode.FORK_NOT_FOUND));

        return new ForkNotificationData(
                fork.getOfferedPrice(),
                fork.getBuyer().getName(),
                fork.getPost().getSeller().getName()
        );
    }

    //  Payment 데이터 조회 메서드 추가
    public PaymentNotificationData getPaymentNotificationData(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> CustomException.of(ErrorCode.PAYMENT_NOT_FOUND));

        return new PaymentNotificationData(
                payment.getFinalPrice(),
                payment.getType().name(),
                payment.getStatus().name()
        );
    }

    public record PostNotificationData(
            String menuName,
            int postPrice
    ) {}

    //  Fork 알림 데이터 레코드 추가
    public record ForkNotificationData(
            int offeredPrice,
            String buyerName,
            String sellerName
    ) {}

    //  Payment 알림 데이터 레코드 추가
    public record PaymentNotificationData(
            int finalPrice,
            String paymentType,
            String paymentStatus
    ) {}
}