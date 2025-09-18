package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.notification.event.GifticonExpireSoonEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j(topic = "GifticonExpiryService")
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GifticonExpiryService {

    private final GifticonRepository gifticonRepository;
    private final ApplicationEventPublisher eventPublisher;

    public void checkAndNotifyExpiringGifticons() {
        LocalDate today = LocalDate.now();
        LocalDate sevenDaysLater = today.plusDays(7);
        LocalDate oneDayLater = today.plusDays(1);

        log.info("기프티콘 만료 알림 체크 시작 - 오늘: {}", today);

        // 7일 후 만료되는 기프티콘 체크
        checkExpiringGifticons(sevenDaysLater, 7);
        
        // 1일 후 만료되는 기프티콘 체크
        checkExpiringGifticons(oneDayLater, 1);

        log.info("기프티콘 만료 알림 체크 완료");
    }

    private void checkExpiringGifticons(LocalDate expiryDate, int daysUntilExpiry) {
        int page = 0;
        int size = 100; // 배치 크기
        
        while (true) {
            Pageable pageable = PageRequest.of(page, size);
            List<Gifticon> expiringSoonGifticons = gifticonRepository.findExpiringGifticons(
                    expiryDate, GifticonStatus.AVAILABLE, pageable);

            if (expiringSoonGifticons.isEmpty()) {
                break;
            }

            log.info("{}일 후 만료 기프티콘 {}개 발견", daysUntilExpiry, expiringSoonGifticons.size());

            for (Gifticon gifticon : expiringSoonGifticons) {
                try {
                    publishExpiryEvent(gifticon, daysUntilExpiry);
                } catch (Exception e) {
                    log.error("기프티콘 만료 이벤트 발행 실패 - gifticonId: {}, error: {}", 
                            gifticon.getId(), e.getMessage());
                }
            }

            page++;
        }
    }

    private void publishExpiryEvent(Gifticon gifticon, int daysUntilExpiry) {
        GifticonExpireSoonEvent event = new GifticonExpireSoonEvent(
                gifticon.getId(),
                gifticon.getUser().getId(),
                gifticon.getMenu().getName(),
                gifticon.getExpiresAt(),
                daysUntilExpiry
        );

        eventPublisher.publishEvent(event);
        
        log.debug("기프티콘 만료 이벤트 발행 - gifticonId: {}, userId: {}, daysUntilExpiry: {}", 
                gifticon.getId(), gifticon.getUser().getId(), daysUntilExpiry);
    }
}
