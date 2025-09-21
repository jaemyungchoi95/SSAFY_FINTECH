package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.notification.entity.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Slf4j(topic = "GifticonExpiryService")
@Service
@RequiredArgsConstructor
public class GifticonExpiryService {

    private final GifticonRepository gifticonRepository;
    private final IntegratedNotificationService integratedNotificationService;

    /**
     *  7일전, 1일전 만료 알림만 처리
     */
    @Transactional(readOnly = true)
    public void checkAndNotifyExpiringGifticons() {
        log.info("기프티콘 만료 임박 알림 처리 시작");

        // 7일 후 만료 알림
        sendExpiryNotificationsForDate(7, "7일");

        // 1일 후 만료 알림 (내일 만료)
        sendExpiryNotificationsForDate(1, "1일");

        log.info("기프티콘 만료 임박 알림 처리 완료");
    }

    /**
     *  특정 일수 후 만료되는 기프티콘들에 대해 알림 발송
     */
    private void sendExpiryNotificationsForDate(int daysFromNow, String displayDays) {
        LocalDate targetDate = LocalDate.now().plusDays(daysFromNow);
        List<Gifticon> expiringSoonGifticons = gifticonRepository.findExpiringGifticons(targetDate);

        log.info("{}후 만료 기프티콘 {}개 발견", displayDays, expiringSoonGifticons.size());

        for (Gifticon gifticon : expiringSoonGifticons) {
            try {
                String menuName = gifticon.getMenu().getName();
                String brandName = gifticon.getMenu().getBrand().getName();

                String title = String.format("%s %s", brandName, menuName);
                String body = generateExpiryMessage(daysFromNow);

                integratedNotificationService.sendNotification(
                        gifticon.getUser().getId(),
                        title,
                        body,
                        NotificationType.GIFTICON_EXPIRE_SOON,
                        null, // postId 없음
                        null  // forkId 없음
                );

                log.info("{}후 만료 알림 발송 완료 - gifticonId: {}, userId: {}, menu: {}",
                        displayDays, gifticon.getId(), gifticon.getUser().getId(), menuName);

            } catch (Exception e) {
                log.error("{}후 만료 알림 발송 실패 - gifticonId: {}, error: {}",
                        displayDays, gifticon.getId(), e.getMessage());
            }
        }
    }

    /**
     *  만료 일수에 따른 메시지 생성
     */
    private String generateExpiryMessage(int daysFromNow) {
        return switch (daysFromNow) {
            case 7 -> "기프티콘이 7일 후 만료됩니다. 미리 계획을 세워보세요!";
            case 1 -> "기프티콘이 내일 만료됩니다! 오늘 꼭 사용하세요!";
            default -> String.format("기프티콘이 %d일 후 만료됩니다.", daysFromNow);
        };
    }

    /**
     *  D-Day 계산 (현재는 미사용, 필요시 활용)
     */
    private long getDaysUntilExpiry(LocalDate expiresAt) {
        return Period.between(LocalDate.now(), expiresAt).getDays();
    }

    /**
     *  특정 기간 범위의 만료 기프티콘 조회 (관리용)
     */
    @Transactional(readOnly = true)
    public List<Gifticon> getExpiringGifticonsInRange(int startDays, int endDays) {
        LocalDate startDate = LocalDate.now().plusDays(startDays);
        LocalDate endDate = LocalDate.now().plusDays(endDays);

        return gifticonRepository.findExpiringGifticonsBetween(startDate, endDate);
    }
}