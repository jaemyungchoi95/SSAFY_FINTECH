package com.ssafy.fintech.gifthub.user.event;

import com.ssafy.fintech.gifthub.user.service.WelcomeBonusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class WelcomeBonusEventHandler {

    private final WelcomeBonusService welcomeBonusService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void handleUserRegistered(UserRegisteredEvent event) {
        // 신규 사용자 또는 재가입 사용자인 경우 보너스 지급
        if (event.isNewUser() || event.isReactivatedUser()) {
            String eventType = event.isNewUser() ? "신규 사용자 가입" : "재가입";
            log.info("{} 이벤트 수신 - 사용자: {}", eventType, event.user().getEmail());

            boolean success = welcomeBonusService.grantWelcomeBonus(event.user());

            if (success) {
                log.info("{} 축하 보너스 지급 완료 - 사용자: {}, 보너스: {}원",
                        eventType,
                        event.user().getEmail(),
                        welcomeBonusService.getWelcomeBonusAmount());
            } else {
                log.error("{} 축하 보너스 지급 실패 - 사용자: {}",
                        eventType,
                        event.user().getEmail());
            }
        } else {
            log.debug("기존 사용자 로그인 이벤트 - 보너스 지급 스킵: {}", event.user().getEmail());
        }
    }
}