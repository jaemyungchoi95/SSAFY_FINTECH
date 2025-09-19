package com.ssafy.fintech.gifthub.forks.scheduler;

import com.ssafy.fintech.gifthub.forks.service.ForkServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ForkScheduler {

    private final ForkServiceImpl forkService;

    @Scheduled(cron = "0 0 */4 * * *")
    public void processExpiredOffers() {
        log.info("만료된 제안 처리 스케줄러 시작");
        try {
            forkService.processExpiredOffers();
            log.info("만료된 제안 처리 스케줄러 완료");
        } catch (Exception e) {
            log.error("만료된 제안 처리 중 오류 발생", e);
        }
    }
}