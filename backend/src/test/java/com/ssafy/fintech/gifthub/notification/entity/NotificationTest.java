// src/test/java/com/ssafy/fintech/gifthub/notification/entity/NotificationTest.java
package com.ssafy.fintech.gifthub.notification.entity;

import com.ssafy.fintech.gifthub.user.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Notification Entity 핵심 기능 테스트")
class NotificationTest {

    @Test
    @DisplayName("알림 생성 - 정상 동작")
    void createNotification_Works() {
        // given
        User user = User.builder()
                .id(1L)
                .email("test@test.com")
                .name("테스트")
                .balance(0)
                .build();

        // when
        Notification notification = Notification.of(
                "제목", "내용", NotificationType.FORK_CREATED, user, null, null);

        // then
        assertThat(notification.getTitle()).isEqualTo("제목");
        assertThat(notification.getBody()).isEqualTo("내용");
        assertThat(notification.getType()).isEqualTo(NotificationType.FORK_CREATED);
        assertThat(notification.getRecipient()).isEqualTo(user);
        assertThat(notification.isRead()).isFalse(); // 기본값 확인
    }

    @Test
    @DisplayName("읽음 처리 - 정상 동작")
    void markAsRead_Works() {
        // given
        User user = User.builder().id(1L).email("test@test.com").name("테스트").balance(0).build();
        Notification notification = Notification.of(
                "제목", "내용", NotificationType.FORK_CREATED, user, null, null);

        // when
        notification.markAsRead();

        // then
        assertThat(notification.isRead()).isTrue();
    }
}