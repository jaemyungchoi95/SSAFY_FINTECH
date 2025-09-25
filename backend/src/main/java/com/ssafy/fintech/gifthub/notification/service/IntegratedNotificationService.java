package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.fcm.service.FcmService;
import com.ssafy.fintech.gifthub.notification.entity.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j(topic = "IntegratedNotificationService")
@Service
@RequiredArgsConstructor
public class IntegratedNotificationService {

    private final NotificationService notificationService;
    private final FcmService fcmService;

    @Transactional
    public void sendNotification(Long recipientUserId, String title, String body,
                                 NotificationType type, Long postId, Long forkId) {
        sendNotification(recipientUserId, title, body, type, postId, forkId, null);
    }

    @Transactional
    public void sendNotification(Long recipientUserId, String title, String body,
                                 NotificationType type, Long postId, Long forkId, Long gifticonId) {
        try {
            // 1. 알림 DB 저장
            notificationService.createNotification(recipientUserId, title, body, type, postId, forkId, gifticonId);

            // 2. FCM 푸시 발송
            Map<String, String> fcmData = Map.of(
                    "type", type.name().toLowerCase(),
                    "post_id", postId != null ? String.valueOf(postId) : "",
                    "fork_id", forkId != null ? String.valueOf(forkId) : "",
                    "gifticon_id", gifticonId != null ? String.valueOf(gifticonId) : ""
            );

            fcmService.sendMessageToUser(recipientUserId, title, body, fcmData);

            log.info("통합 알림 발송 완료 - recipientId: {}, type: {}, title: {}",
                    recipientUserId, type, title);

        } catch (Exception e) {
            log.error("통합 알림 발송 실패 - recipientId: {}, type: {}, error: {}",
                    recipientUserId, type, e.getMessage(), e);
            // 알림 저장은 성공했지만 FCM 발송 실패 시에도 트랜잭션은 유지
            // FCM 발송 실패는 치명적이지 않음
        }
    }
}