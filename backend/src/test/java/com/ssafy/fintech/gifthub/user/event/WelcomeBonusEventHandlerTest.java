package com.ssafy.fintech.gifthub.user.event;

import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.service.WelcomeBonusService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WelcomeBonusEventHandler 테스트")
class WelcomeBonusEventHandlerTest {

    @Mock
    private WelcomeBonusService welcomeBonusService;

    @InjectMocks
    private WelcomeBonusEventHandler eventHandler;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .name("테스트사용자")
                .balance(0)
                .build();
    }

    @Test
    @DisplayName("신규 사용자 이벤트 - 보너스 지급 호출")
    void handleUserRegistered_NewUser() {
        // given
        UserRegisteredEvent event = UserRegisteredEvent.newUser(testUser);
        given(welcomeBonusService.grantWelcomeBonus(testUser)).willReturn(true);
        given(welcomeBonusService.getWelcomeBonusAmount()).willReturn(100000);

        // when
        eventHandler.handleUserRegistered(event);

        // then
        verify(welcomeBonusService).grantWelcomeBonus(testUser);
        verify(welcomeBonusService).getWelcomeBonusAmount();
    }

    @Test
    @DisplayName("기존 사용자 이벤트 - 보너스 지급 호출하지 않음")
    void handleUserRegistered_ExistingUser() {
        // given
        UserRegisteredEvent event = UserRegisteredEvent.existingUser(testUser);

        // when
        eventHandler.handleUserRegistered(event);

        // then
        verify(welcomeBonusService, never()).grantWelcomeBonus(any());
        verify(welcomeBonusService, never()).getWelcomeBonusAmount();
    }

    @Test
    @DisplayName("신규 사용자 이벤트 - 보너스 지급 실패")
    void handleUserRegistered_NewUser_BonusFailure() {
        // given
        UserRegisteredEvent event = UserRegisteredEvent.newUser(testUser);
        given(welcomeBonusService.grantWelcomeBonus(testUser)).willReturn(false);

        // when
        eventHandler.handleUserRegistered(event);

        // then
        verify(welcomeBonusService).grantWelcomeBonus(testUser);
        verify(welcomeBonusService, never()).getWelcomeBonusAmount();
    }
}