package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.notification.entity.NotificationType;
import org.springframework.stereotype.Component;

@Component
public class NotificationMessageGenerator {

    public NotificationMessage generateForkCreatedMessage(String menuName, int offeredPrice) {
        String title = menuName;
        String body = String.format("%,d원에 찔러보기 제안이 도착했습니다.", offeredPrice);
        
        return new NotificationMessage(title, body, NotificationType.FORK_CREATED);
    }

    public NotificationMessage generateForkAcceptedMessage(String menuName, int finalPrice) {
        String title = menuName;
        String body = String.format("찔러보기가 수락되었습니다! %,d원에 거래가 성사되었습니다.", finalPrice);
        
        return new NotificationMessage(title, body, NotificationType.FORK_ACCEPTED);
    }

    public NotificationMessage generateForkRejectedMessage(String menuName, int offeredPrice) {
        String title = menuName;
        String body = String.format("%,d원 찔러보기가 거절되었습니다.", offeredPrice);
        
        return new NotificationMessage(title, body, NotificationType.FORK_REJECTED);
    }

    public NotificationMessage generateOrderCompletedMessage(String menuName, int finalPrice, boolean isSeller) {
        String title = menuName;
        String body;
        
        if (isSeller) {
            body = String.format("상품이 %,d원에 판매 완료되었습니다.", finalPrice);
        } else {
            body = String.format("상품을 %,d원에 구매 완료했습니다.", finalPrice);
        }
        
        return new NotificationMessage(title, body, NotificationType.ORDER_COMPLETED);
    }

    public record NotificationMessage(
            String title,
            String body,
            NotificationType type
    ) {}
}
