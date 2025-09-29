package com.ssafy.fintech.gifthub.notification.scheduler;

import com.ssafy.fintech.gifthub.notification.service.GifticonExpiryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j(topic = "GifticonExpiryScheduler")
@Component
@RequiredArgsConstructor
public class GifticonExpiryScheduler {

    private final GifticonExpiryService gifticonExpiryService;

    /**
     *  매일 오전 9시에 기프티콘 만료 알림 체크 (7일전, 1일전)
     * cron: 초 분 시 일 월 요일
     */
    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Seoul")
    public void checkExpiringGifticons() {
        log.info("=== 기프티콘 만료 알림 스케줄러 시작 ===");

        try {
            gifticonExpiryService.checkAndNotifyExpiringGifticons();
            log.info("=== 기프티콘 만료 알림 스케줄러 완료 ===");
        } catch (Exception e) {
            log.error("=== 기프티콘 만료 알림 스케줄러 실패 === error: {}", e.getMessage(), e);
        }
    }

    /**
     *  테스트용 스케줄러 (5분마다 실행) - 개발 환경에서만
     */
    @Scheduled(cron = "0 */5 * * * *") // 5분마다 실행
    public void testCheckExpiringGifticons() {
        if (isTestEnvironment()) {
            log.debug("=== 테스트용 기프티콘 만료 체크 실행 ===");
            try {
                gifticonExpiryService.checkAndNotifyExpiringGifticons();
                log.debug("=== 테스트용 기프티콘 만료 체크 완료 ===");
            } catch (Exception e) {
                log.error("테스트용 기프티콘 만료 체크 실패: {}", e.getMessage());
            }
        }
    }

    /**
     *  개발 환경 판단
     */
    private boolean isTestEnvironment() {
        String activeProfile = System.getProperty("spring.profiles.active");
        return "dev".equals(activeProfile) || "local".equals(activeProfile) || "test".equals(activeProfile);
    }
}