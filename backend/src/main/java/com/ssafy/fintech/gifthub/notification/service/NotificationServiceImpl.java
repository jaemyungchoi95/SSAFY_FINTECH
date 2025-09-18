package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.notification.dto.response.NotificationListResponseDto;
import com.ssafy.fintech.gifthub.notification.dto.response.NotificationResponseDto;
import com.ssafy.fintech.gifthub.notification.dto.response.UnreadCountResponseDto;
import com.ssafy.fintech.gifthub.notification.entity.Notification;
import com.ssafy.fintech.gifthub.notification.entity.NotificationType;
import com.ssafy.fintech.gifthub.notification.repository.NotificationRepository;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j(topic = "NotificationServiceImpl")
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    @Transactional
    @Override
    public NotificationResponseDto createNotification(Long recipientUserId, String title, String body, 
                                                    NotificationType type, Long postId, Long forkId) {
        
        User recipient = userRepository.findById(recipientUserId)
                .orElseThrow(() -> CustomException.of(ErrorCode.USER_NOT_FOUND));

        Notification notification = Notification.of(title, body, type, recipient, postId, forkId);
        notificationRepository.save(notification);

        log.info("알림 생성 완료 - recipientId: {}, type: {}, title: {}", 
                recipientUserId, type, title);

        // Post 정보를 가져와서 DTO 생성 (임시로 기본값 설정)
        return NotificationResponseDto.of(
                notification.getId(),
                notification.getTitle(),
                notification.getType(),
                "0", // 실제 Post 조인 로직 필요
                "0", // 실제 Fork 조인 로직 필요
                notification.isRead(),
                LocalDateTime.now(), // 실제 expires_at 조인 로직 필요
                notification.getCreatedAt(),
                notification.getPostId()
        );
    }

    @Override
    public NotificationListResponseDto getMyNotifications(Long userId, Long cursor, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Notification> notifications;

        if (cursor == null) {
            // 첫 페이지
            notifications = notificationRepository.findByRecipientIdOrderByIdDesc(userId, pageable);
        } else {
            // 커서 이후 페이지
            notifications = notificationRepository.findByRecipientIdAndIdLessThanOrderByIdDesc(userId, cursor, pageable);
        }

        // 다음 커서 계산
        Long nextCursor = notifications.isEmpty() ? null : notifications.get(notifications.size() - 1).getId();

        // DTO 변환 (실제로는 Post/Fork 조인 필요)
        List<NotificationResponseDto> notificationDtos = notifications.stream()
                .map(notification -> NotificationResponseDto.of(
                        notification.getId(),
                        notification.getTitle(),
                        notification.getType(),
                        "0", // 실제 Post 조인 로직 필요
                        "0", // 실제 Fork 조인 로직 필요
                        notification.isRead(),
                        LocalDateTime.now(), // 실제 expires_at 조인 로직 필요
                        notification.getCreatedAt(),
                        notification.getPostId()
                ))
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
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> CustomException.of(ErrorCode.NOTIFICATION_NOT_FOUND));

        // 알림 소유자 확인
        if (!Objects.equals(notification.getRecipient().getId(), userId)) {
            throw CustomException.of(ErrorCode.UNAUTHORIZED);
        }

        notification.markAsRead();
        
        log.info("알림 읽음 처리 완료 - userId: {}, notificationId: {}", userId, notificationId);
    }
}
```

