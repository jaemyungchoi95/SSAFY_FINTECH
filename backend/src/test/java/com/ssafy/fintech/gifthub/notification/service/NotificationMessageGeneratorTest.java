// src/test/java/com/ssafy/fintech/gifthub/notification/service/NotificationMessageGeneratorTest.java
package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.notification.entity.NotificationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("NotificationMessageGenerator 핵심 기능 테스트")
class NotificationMessageGeneratorTest {

    private final NotificationMessageGenerator generator = new NotificationMessageGenerator();

    @Test
    @DisplayName("찔러보기 생성 메시지 - 정상 생성")
    void generateForkCreatedMessage_Works() {
        // when
        NotificationMessageGenerator.NotificationMessage result =
                generator.generateForkCreatedMessage("스타벅스 아메리카노", 4000);

        // then
        assertThat(result.title()).isEqualTo("스타벅스 아메리카노");
        assertThat(result.body()).contains("4,000원");
        assertThat(result.body()).contains("찔러보기 제안");
        assertThat(result.type()).isEqualTo(NotificationType.FORK_CREATED);
    }

    @Test
    @DisplayName("찔러보기 수락 메시지 - 정상 생성")
    void generateForkAcceptedMessage_Works() {
        // when
        NotificationMessageGenerator.NotificationMessage result =
                generator.generateForkAcceptedMessage("스타벅스 아메리카노", 3500);

        // then
        assertThat(result.title()).isEqualTo("스타벅스 아메리카노");
        assertThat(result.body()).contains("3,500원");
        assertThat(result.body()).contains("수락");
        assertThat(result.type()).isEqualTo(NotificationType.FORK_ACCEPTED);
    }
}