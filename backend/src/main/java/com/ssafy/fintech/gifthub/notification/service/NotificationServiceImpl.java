package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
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

import java.util.List;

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
        Post post = postId != null ? postRepository.findById(postId).orElse(null) : null;
        // Fork 연관관계가 필요하다면 forkRepository도 주입받아 사용

        Notification notification = Notification.of(title, body, type, recipient, post, null); // fork는 null 처리
        notificationRepository.save(notification);

        log.info("알림 생성 완료 - recipientId: {}, type: {}, title: {}", recipientUserId, type, title);

        return NotificationResponseDto.from(notification);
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
                .map(NotificationResponseDto::from)
                .toList();

        return Notificatio
        nListResponseDto.of(nextCursor, limit, notificationDtos);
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
}
