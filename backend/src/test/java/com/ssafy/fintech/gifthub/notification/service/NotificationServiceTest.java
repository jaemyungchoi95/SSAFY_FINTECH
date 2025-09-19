// src/test/java/com/ssafy/fintech/gifthub/notification/service/NotificationServiceTest.java
package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.notification.dto.response.NotificationResponseDto;
import com.ssafy.fintech.gifthub.notification.dto.response.UnreadCountResponseDto;
import com.ssafy.fintech.gifthub.notification.entity.Notification;
import com.ssafy.fintech.gifthub.notification.entity.NotificationType;
import com.ssafy.fintech.gifthub.notification.repository.NotificationRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationService 핵심 기능 테스트")
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private NotificationServiceImpl notificationService;

    @Test
    @DisplayName("알림 생성 - 정상 동작")
    void createNotification_Works() {
        // given
        Long userId = 1L;
        User user = createTestUser(userId);
        Notification savedNotification = createTestNotification(1L, user);

        given(userRepository.findById(userId)).willReturn(Optional.of(user));
        given(notificationRepository.save(any(Notification.class))).willReturn(savedNotification);

        // when
        NotificationResponseDto result = notificationService.createNotification(
                userId, "테스트", "내용", NotificationType.FORK_CREATED, null, null);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("테스트");
        assertThat(result.type()).isEqualTo("fork_created");
        assertThat(result.isRead()).isFalse();
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    @DisplayName("안읽은 알림 개수 조회 - 정상 동작")
    void getUnreadCount_Works() {
        // given
        Long userId = 1L;
        given(notificationRepository.countUnreadByRecipientId(userId)).willReturn(3L);

        // when
        UnreadCountResponseDto result = notificationService.getUnreadCount(userId);

        // then
        assertThat(result).isNotNull();
        assertThat(result.unread()).isEqualTo(3L);
    }

    @Test
    @DisplayName("알림 읽음 처리 - 정상 동작")
    void markAsRead_Works() {
        // given
        Long userId = 1L;
        Long notificationId = 1L;
        User user = createTestUser(userId);
        Notification notification = createTestNotification(notificationId, user);

        given(notificationRepository.findByIdAndRecipientId(notificationId, userId))
                .willReturn(Optional.of(notification));

        // when
        notificationService.markAsRead(userId, notificationId);

        // then
        assertThat(notification.isRead()).isTrue();
    }

    private User createTestUser(Long id) {
        return User.builder()
                .id(id)
                .email("test@test.com")
                .name("테스트")
                .balance(0)
                .build();
    }

    private Notification createTestNotification(Long id, User user) {
        return Notification.builder()
                .id(id)
                .title("테스트")
                .body("내용")
                .type(NotificationType.FORK_CREATED)
                .recipient(user)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
