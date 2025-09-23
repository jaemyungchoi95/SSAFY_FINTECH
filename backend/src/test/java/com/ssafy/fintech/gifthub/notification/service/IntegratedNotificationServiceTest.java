// src/test/java/com/ssafy/fintech/gifthub/notification/service/IntegratedNotificationServiceTest.java
package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.fcm.service.FcmService;
import com.ssafy.fintech.gifthub.notification.entity.NotificationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("IntegratedNotificationService 핵심 기능 테스트")
class IntegratedNotificationServiceTest {

    @Mock private NotificationService notificationService;
    @Mock private FcmService fcmService;
    @InjectMocks private IntegratedNotificationService integratedNotificationService;

    @Test
    @DisplayName("통합 알림 발송 - 정상 동작")
    void sendNotification_Works() {
        // when
        integratedNotificationService.sendNotification(
                1L, "제목", "내용", NotificationType.FORK_CREATED, 1L, 1L);

        // then - 두 서비스 모두 호출되는지 확인
        verify(notificationService).createNotification(
                eq(1L), eq("제목"), eq("내용"), eq(NotificationType.FORK_CREATED), eq(1L), eq(1L));
        verify(fcmService).sendMessageToUser(eq(1L), eq("제목"), eq("내용"), anyMap());
    }
}