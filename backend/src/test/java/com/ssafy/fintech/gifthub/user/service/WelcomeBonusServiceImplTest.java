package com.ssafy.fintech.gifthub.user.service;

import com.ssafy.fintech.gifthub.global.util.BankingSystemUtil;
import com.ssafy.fintech.gifthub.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("WelcomeBonusService 테스트")
class WelcomeBonusServiceImplTest {

    @Mock
    private BankingSystemUtil bankingSystemUtil;

    @InjectMocks
    private WelcomeBonusServiceImpl welcomeBonusService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .name("테스트사용자")
                .balance(0)
                .build();

        // 가입 보너스 금액 설정
        ReflectionTestUtils.setField(welcomeBonusService, "welcomeBonusAmount", 100000);
    }

    @Test
    @DisplayName("가입 축하 보너스 지급 성공")
    void grantWelcomeBonus_Success() {
        // given
        given(bankingSystemUtil.addBalance(testUser, 100000)).willReturn(true);

        // when
        boolean result = welcomeBonusService.grantWelcomeBonus(testUser);

        // then
        assertThat(result).isTrue();
        verify(bankingSystemUtil).addBalance(testUser, 100000);
    }

    @Test
    @DisplayName("가입 축하 보너스 지급 실패")
    void grantWelcomeBonus_Failure() {
        // given
        given(bankingSystemUtil.addBalance(testUser, 100000)).willReturn(false);

        // when
        boolean result = welcomeBonusService.grantWelcomeBonus(testUser);

        // then
        assertThat(result).isFalse();
        verify(bankingSystemUtil).addBalance(testUser, 100000);
    }

    @Test
    @DisplayName("가입 축하 보너스 지급 중 예외 발생")
    void grantWelcomeBonus_Exception() {
        // given
        given(bankingSystemUtil.addBalance(testUser, 100000))
                .willThrow(new RuntimeException("잔액 업데이트 실패"));

        // when
        boolean result = welcomeBonusService.grantWelcomeBonus(testUser);

        // then
        assertThat(result).isFalse();
        verify(bankingSystemUtil).addBalance(testUser, 100000);
    }

    @Test
    @DisplayName("가입 보너스 금액 조회")
    void getWelcomeBonusAmount() {
        // when
        int amount = welcomeBonusService.getWelcomeBonusAmount();

        // then
        assertThat(amount).isEqualTo(100000);
    }
}