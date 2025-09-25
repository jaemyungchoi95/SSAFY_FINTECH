package com.ssafy.fintech.gifthub.notification.listener;

import com.ssafy.fintech.gifthub.notification.event.ForkAcceptedEvent;
import com.ssafy.fintech.gifthub.notification.event.ForkCreatedEvent;
import com.ssafy.fintech.gifthub.notification.event.ForkRejectedEvent;
import com.ssafy.fintech.gifthub.notification.event.OrderCompletedEvent;
import com.ssafy.fintech.gifthub.notification.service.IntegratedNotificationService;
import com.ssafy.fintech.gifthub.notification.service.NotificationDataService;
import com.ssafy.fintech.gifthub.notification.service.NotificationMessageGenerator;
import com.ssafy.fintech.gifthub.notification.service.NotificationMessageGenerator.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j(topic = "NotificationEventListener")
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final IntegratedNotificationService integratedNotificationService;
    private final NotificationMessageGenerator messageGenerator;
    private final NotificationDataService notificationDataService;

    @TransactionalEventListener
    @Async
    public void handleForkCreatedEvent(ForkCreatedEvent event) {
        log.info("찔러보기 생성 이벤트 처리 - forkId: {}, postId: {}", event.getForkId(), event.getPostId());

        try {
            //  Post 데이터 조회
            NotificationDataService.PostNotificationData postData =
                    notificationDataService.getPostNotificationData(event.getPostId());

            //  Fork 데이터 실제 조회로 변경
            NotificationDataService.ForkNotificationData forkData =
                    notificationDataService.getForkNotificationData(event.getForkId());

            NotificationMessage message = messageGenerator.generateForkCreatedMessage(
                    postData.menuName(), forkData.offeredPrice());

            // 판매자에게 알림 발송
            integratedNotificationService.sendNotification(
                    event.getSellerUserId(),
                    message.title(),
                    message.body(),
                    message.type(),
                    event.getPostId(),
                    event.getForkId()
            );
        } catch (Exception e) {
            log.error("찔러보기 생성 알림 처리 실패 - forkId: {}, error: {}", event.getForkId(), e.getMessage());
        }
    }

    @TransactionalEventListener
    @Async
    public void handleForkAcceptedEvent(ForkAcceptedEvent event) {
        log.info("찔러보기 수락 이벤트 처리 - forkId: {}, postId: {}", event.getForkId(), event.getPostId());

        try {
            //  Post 데이터 조회
            NotificationDataService.PostNotificationData postData =
                    notificationDataService.getPostNotificationData(event.getPostId());

            //  Fork 데이터 실제 조회로 변경
            NotificationDataService.ForkNotificationData forkData =
                    notificationDataService.getForkNotificationData(event.getForkId());

            NotificationMessage message = messageGenerator.generateForkAcceptedMessage(
                    postData.menuName(), forkData.offeredPrice());

            // 구매자에게 알림 발송
            integratedNotificationService.sendNotification(
                    event.getBuyerUserId(),
                    message.title(),
                    message.body(),
                    message.type(),
                    event.getPostId(),
                    event.getForkId()
            );
        } catch (Exception e) {
            log.error("찔러보기 수락 알림 처리 실패 - forkId: {}, error: {}", event.getForkId(), e.getMessage());
        }
    }

    @TransactionalEventListener
    @Async
    public void handleForkRejectedEvent(ForkRejectedEvent event) {
        log.info("찔러보기 거절 이벤트 처리 - forkId: {}, postId: {}", event.getForkId(), event.getPostId());

        try {
            //  Post 데이터 조회
            NotificationDataService.PostNotificationData postData =
                    notificationDataService.getPostNotificationData(event.getPostId());

            //  Fork 데이터 실제 조회로 변경
            NotificationDataService.ForkNotificationData forkData =
                    notificationDataService.getForkNotificationData(event.getForkId());

            NotificationMessage message = messageGenerator.generateForkRejectedMessage(
                    postData.menuName(), forkData.offeredPrice());

            // 구매자에게 알림 발송
            integratedNotificationService.sendNotification(
                    event.getBuyerUserId(),
                    message.title(),
                    message.body(),
                    message.type(),
                    event.getPostId(),
                    event.getForkId()
            );
        } catch (Exception e) {
            log.error("찔러보기 거절 알림 처리 실패 - forkId: {}, error: {}", event.getForkId(), e.getMessage());
        }
    }

    @TransactionalEventListener
    @Async
    public void handleOrderCompletedEvent(OrderCompletedEvent event) {
        log.info("거래 완료 이벤트 처리 - orderId: {}, postId: {}", event.getOrderId(), event.getPostId());

        try {
            //  Post 데이터 조회
            NotificationDataService.PostNotificationData postData =
                    notificationDataService.getPostNotificationData(event.getPostId());

            //  실제 Payment에서 최종 가격 조회
            NotificationDataService.PaymentNotificationData paymentData =
                    notificationDataService.getPaymentNotificationData(event.getOrderId());

            // 판매자에게 알림
            NotificationMessage sellerMessage = messageGenerator.generateOrderCompletedMessage(
                    postData.menuName(), paymentData.finalPrice(), true);
            integratedNotificationService.sendNotification(
                    event.getSellerUserId(),
                    sellerMessage.title(),
                    sellerMessage.body(),
                    sellerMessage.type(),
                    event.getPostId(),
                    event.getForkId()
            );

            // 구매자에게 알림
            NotificationMessage buyerMessage = messageGenerator.generateOrderCompletedMessage(
                    postData.menuName(), paymentData.finalPrice(), false);
            integratedNotificationService.sendNotification(
                    event.getBuyerUserId(),
                    buyerMessage.title(),
                    buyerMessage.body(),
                    buyerMessage.type(),
                    event.getPostId(),
                    event.getForkId()
            );
        } catch (Exception e) {
            log.error("거래 완료 알림 처리 실패 - orderId: {}, error: {}", event.getOrderId(), e.getMessage());
        }
    }
}