package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.forks.entity.Fork;
import com.ssafy.fintech.gifthub.forks.repository.ForkRepository;
import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.notification.dto.response.NotificationListResponseDto;
import com.ssafy.fintech.gifthub.notification.dto.response.NotificationResponseDto;
import com.ssafy.fintech.gifthub.notification.dto.response.UnreadCountResponseDto;
import com.ssafy.fintech.gifthub.notification.entity.Notification;
import com.ssafy.fintech.gifthub.notification.entity.NotificationType;
import com.ssafy.fintech.gifthub.notification.repository.NotificationRepository;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.s3.service.S3Service;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j(topic = "NotificationServiceImpl")
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final ForkRepository forkRepository;
    private final GifticonRepository gifticonRepository;
    private final S3Service s3Service;

    @Transactional
    @Override
    public NotificationResponseDto createNotification(Long recipientUserId, String title, String body,
                                                      NotificationType type, Long postId, Long forkId) {
        return createNotification(recipientUserId, title, body, type, postId, forkId, null);
    }

    @Transactional
    @Override
    public NotificationResponseDto createNotification(Long recipientUserId, String title, String body,
                                                      NotificationType type, Long postId, Long forkId, Long gifticonId) {
        // 수신자 조회 (없으면 예외 발생)
        User recipient = userRepository.findById(recipientUserId)
                .orElseThrow(() -> CustomException.of(ErrorCode.USER_NOT_FOUND));

        // Post 연관관계 처리 (nullable)
        Post post = postId != null ? postRepository.findById(postId).orElse(null) : null;

        // Fork 연관관계 처리 (nullable)
        Fork fork = forkId != null ? forkRepository.findById(forkId).orElse(null) : null;

        // Gifticon 연관관계 처리 (nullable)
        Gifticon gifticon = gifticonId != null ? gifticonRepository.findById(gifticonId).orElse(null) : null;

        // Notification 엔티티 생성
        Notification notification = Notification.of(title, body, type, recipient, post, fork, gifticon);

        // DB에 저장하고 반환된 엔티티를 사용해야 id 값이 세팅됨
        Notification saved = notificationRepository.save(notification);

        log.info("알림 생성 완료 - recipientId: {}, type: {}, title: {}, gifticonId: {}",
                recipientUserId, type, title, gifticonId);

        // 메뉴 이미지 URL 생성
        String menuImageUrl = getMenuImageUrl(saved);

        // 저장된 엔티티 기반으로 DTO 변환 후 반환
        return NotificationResponseDto.from(saved, menuImageUrl);
    }

    @Override
    public NotificationListResponseDto getMyNotifications(Long userId, String cursor, int limit) {
        CursorTokenUtil.Payload payload = CursorTokenUtil.decodeOrNull(cursor);
        Pageable pageable = PageRequest.of(0, limit);

        List<Notification> notifications = notificationRepository.findByRecipientIdWithCursor(
                userId,
                payload != null ? payload.k1AsDateTime() : null, // createdAt
                payload != null ? payload.k2() : null,           // id
                pageable
        );

        String nextCursor = notifications.isEmpty() ? null :
                CursorTokenUtil.encodeLatest(
                        notifications.get(notifications.size() - 1).getCreatedAt(),
                        notifications.get(notifications.size() - 1).getId()
                );

        List<NotificationResponseDto> notificationDtos = notifications.stream()
                .map(notification -> {
                    String menuImageUrl = getMenuImageUrl(notification);
                    return NotificationResponseDto.from(notification, menuImageUrl);
                })
                .toList();

        return NotificationListResponseDto.of(nextCursor, limit, notificationDtos);
    }

    @Override
    public UnreadCountResponseDto getUnreadCount(Long userId) {
        long count = notificationRepository.countUnreadByRecipientId(userId);
        return UnreadCountResponseDto.of(count);
    }

    @Transactional
    @Override
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findByIdAndRecipientId(notificationId, userId)
                .orElseThrow(() -> CustomException.of(ErrorCode.NOTIFICATION_NOT_FOUND));
        notification.markAsRead();
        log.info("알림 읽음 처리 완료 - userId: {}, notificationId: {}", userId, notificationId);
    }

    /**
     * 알림 타입별로 메뉴 이미지 URL을 생성하는 메서드
     * gifticon_id가 null인 기존 데이터도 처리할 수 있도록 개선
     */
    private String getMenuImageUrl(Notification notification) {
        try {
            Menu menu = null;

            log.debug("메뉴 이미지 URL 생성 시도 - notificationId: {}, type: {}, postId: {}, gifticonId: {}",
                    notification.getId(), notification.getType(),
                    notification.getPost() != null ? notification.getPost().getId() : null,
                    notification.getGifticon() != null ? notification.getGifticon().getId() : null);

            // 1순위: Gifticon을 통해 시도 (GIFTICON_EXPIRE_SOON 타입이거나 gifticon이 있는 경우)
            if (notification.getGifticon() != null) {
                try {
                    menu = notification.getGifticon().getMenu();
                    log.debug("Gifticon을 통해 메뉴 정보 조회 성공 - notificationId: {}", notification.getId());
                } catch (Exception e) {
                    log.warn("Gifticon을 통한 메뉴 정보 조회 실패 - notificationId: {}, gifticonId: {}, error: {}",
                            notification.getId(), notification.getGifticon().getId(), e.getMessage());
                }
            }

            // 2순위: Post를 통해 시도 (Gifticon이 null이거나 실패한 경우)
            if (menu == null && notification.getPost() != null) {
                try {
                    Gifticon gifticon = notification.getPost().getGifticon();
                    if (gifticon != null) {
                        menu = gifticon.getMenu();
                        log.debug("Post를 통해 메뉴 정보 조회 성공 - notificationId: {}", notification.getId());
                    } else {
                        log.warn("Post의 Gifticon이 null - notificationId: {}, postId: {}",
                                notification.getId(), notification.getPost().getId());
                    }
                } catch (Exception e) {
                    log.warn("Post를 통한 메뉴 정보 조회 실패 - notificationId: {}, postId: {}, error: {}",
                            notification.getId(), notification.getPost().getId(), e.getMessage());
                }
            }

            // 3순위: Fork를 통해 시도 (Post도 실패한 경우)
            if (menu == null && notification.getFork() != null) {
                try {
                    Fork fork = notification.getFork();
                    if (fork.getPost() != null && fork.getPost().getGifticon() != null) {
                        menu = fork.getPost().getGifticon().getMenu();
                        log.debug("Fork를 통해 메뉴 정보 조회 성공 - notificationId: {}", notification.getId());
                    }
                } catch (Exception e) {
                    log.warn("Fork를 통한 메뉴 정보 조회 실패 - notificationId: {}, forkId: {}, error: {}",
                            notification.getId(), notification.getFork().getId(), e.getMessage());
                }
            }

            if (menu != null) {
                S3Image menuImage = menu.getS3Image();
                if (menuImage != null) {
                    String imageUrl = s3Service.getPresignedUrl(menuImage.getBucket(), menuImage.getS3Key());
                    log.debug("메뉴 이미지 URL 생성 성공 - notificationId: {}", notification.getId());
                    return imageUrl;
                } else {
                    log.warn("Menu의 S3Image가 null - notificationId: {}, menuId: {}",
                            notification.getId(), menu.getId());
                }
            } else {
                log.warn("모든 방법으로 Menu 조회 실패 - notificationId: {}, type: {}",
                        notification.getId(), notification.getType());
            }

            return null;
        } catch (Exception e) {
            log.error("메뉴 이미지 URL 생성 실패 - notificationId: {}, error: {}",
                    notification.getId(), e.getMessage(), e);
            return null;
        }
    }
}