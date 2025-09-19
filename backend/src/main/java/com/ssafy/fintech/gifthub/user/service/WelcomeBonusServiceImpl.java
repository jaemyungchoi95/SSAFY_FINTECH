package com.ssafy.fintech.gifthub.user.service;

import com.ssafy.fintech.gifthub.global.util.BankingSystemUtil;
import com.ssafy.fintech.gifthub.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class WelcomeBonusServiceImpl implements WelcomeBonusService {

    private final BankingSystemUtil bankingSystemUtil;

    @Value("${app.welcome.bonus.amount}")
    private int welcomeBonusAmount;

    @Override
    @Transactional
    public boolean grantWelcomeBonus(User user) {
        log.info("회원가입 축하 보너스 지급 시작 - 사용자: {}, 지급금액: {}원",
                user.getEmail(), welcomeBonusAmount);

        try {
            boolean success = bankingSystemUtil.addBalance(user, welcomeBonusAmount);

            if (success) {
                log.info("회원가입 축하 보너스 지급 완료 - 사용자: {}, 지급금액: {}원, 현재잔액: {}원",
                        user.getEmail(), welcomeBonusAmount, user.getBalance());
                return true;
            } else {
                log.error("회원가입 축하 보너스 지급 실패 - 사용자: {}, 지급금액: {}원",
                        user.getEmail(), welcomeBonusAmount);
                return false;
            }
        } catch (Exception e) {
            log.error("회원가입 축하 보너스 지급 중 예외 발생 - 사용자: {}, 오류: {}",
                    user.getEmail(), e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int getWelcomeBonusAmount() {
        return welcomeBonusAmount;
    }
}