package com.ssafy.fintech.gifthub.user.integration;

import com.ssafy.fintech.gifthub.auth.service.CustomOAuth2User;
import com.ssafy.fintech.gifthub.auth.service.OAuth2UserInfo;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import com.ssafy.fintech.gifthub.user.service.UserService;
import com.ssafy.fintech.gifthub.user.service.WelcomeBonusService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * 회원가입 보너스 통합 테스트
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@DisplayName("회원가입 보너스 통합 테스트")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class WelcomeBonusIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WelcomeBonusService welcomeBonusService;

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("신규 사용자 회원가입 시 보너스 지급 - 전체 플로우 검증")
    void newUserRegistration_ShouldReceiveWelcomeBonus() {
        // given
        String email = "newuser@example.com";
        String name = "신규사용자";

        CustomOAuth2User oAuth2User = createMockOAuth2User(email, name);

        // when - 사용자 등록 (이벤트 발행 포함)
        User registeredUser = userService.processOAuth2User(oAuth2User);

        // then - 이벤트 처리가 완료될 때까지 대기하고 검증
        await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> {
                    User savedUser = userRepository.findById(registeredUser.getId()).orElseThrow();
                    assertThat(savedUser.getBalance()).isEqualTo(welcomeBonusService.getWelcomeBonusAmount());
                });

        // 최종 검증
        User finalUser = userRepository.findByEmail(email).orElseThrow();
        assertThat(finalUser.getEmail()).isEqualTo(email);
        assertThat(finalUser.getName()).isEqualTo(name);
        assertThat(finalUser.getBalance()).isEqualTo(100000); // 기본 보너스 금액
    }

    @Test
    @DisplayName("기존 사용자 로그인 시 보너스 지급하지 않음 - 전체 플로우 검증")
    void existingUserLogin_ShouldNotReceiveWelcomeBonus() {
        // given - 기존 사용자 생성
        String email = "existing@example.com";
        String name = "기존사용자";

        User existingUser = User.builder()
                .email(email)
                .name(name)
                .balance(50000) // 기존 잔액
                .build();
        userRepository.save(existingUser);

        CustomOAuth2User oAuth2User = createMockOAuth2User(email, "수정된이름");

        // when - 기존 사용자 로그인
        User processedUser = userService.processOAuth2User(oAuth2User);

        // then - 잠시 대기 후 검증 (이벤트가 처리되지 않았는지 확인)
        await().during(Duration.ofSeconds(2))
                .atMost(Duration.ofSeconds(3))
                .untilAsserted(() -> {
                    User savedUser = userRepository.findById(processedUser.getId()).orElseThrow();
                    assertThat(savedUser.getBalance()).isEqualTo(50000); // 잔액 변경 없음
                });

        // 최종 검증
        User finalUser = userRepository.findByEmail(email).orElseThrow();
        assertThat(finalUser.getName()).isEqualTo("수정된이름"); // 프로필은 업데이트됨
        assertThat(finalUser.getBalance()).isEqualTo(50000); // 보너스 지급되지 않음
    }

    @Test
    @DisplayName("통합 테스트 - 정상 플로우에서는 사용자 생성과 보너스 지급이 모두 성공")
    void integrationFlow_ShouldCreateUserAndGrantBonus() {
        // given
        String email = "integration@example.com";
        String name = "통합테스트사용자";
        CustomOAuth2User oAuth2User = createMockOAuth2User(email, name);

        // when - 정상적인 사용자 등록
        User registeredUser = userService.processOAuth2User(oAuth2User);

        // then - 사용자 생성 확인
        assertThat(registeredUser).isNotNull();
        assertThat(registeredUser.getEmail()).isEqualTo(email);
        assertThat(registeredUser.getName()).isEqualTo(name);

        // 잠시 후 보너스 지급 확인 (이벤트 처리 대기)
        await().atMost(Duration.ofSeconds(3))
                .untilAsserted(() -> {
                    User savedUser = userRepository.findById(registeredUser.getId()).orElseThrow();
                    assertThat(savedUser.getBalance()).isEqualTo(100000);
                });
    }

    /**
     * Mock OAuth2User 생성 헬퍼 메서드
     */
    private CustomOAuth2User createMockOAuth2User(String email, String name) {
        Map<String, Object> attributes = Map.of(
                "userId", "test123",
                "email", email,
                "name", name
        );

        OAuth2UserInfo userInfo = new OAuth2UserInfo(attributes) {
            @Override
            public String getName() { return name; }
            @Override
            public String getEmail() { return email; }
        };

        return new CustomOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                "userId",
                userInfo
        );
    }
}