package com.ssafy.fintech.gifthub.notification.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.notification.dto.response.NotificationListResponseDto;
import com.ssafy.fintech.gifthub.notification.dto.response.UnreadCountResponseDto;
import com.ssafy.fintech.gifthub.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j(topic = "NotificationController")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // 내 알림 조회 (커서 페이징)
    @GetMapping
    public ResponseEntity<ApiResponse<NotificationListResponseDto>> getMyNotifications(
            @UserId Long userId,
            @RequestParam(name = "cursor", required = false) String cursor, // String으로 변경
            @RequestParam(name = "limit", defaultValue = "10") int limit) {

        log.info("알림 목록 조회 요청 - userId: {}, cursor: {}, limit: {}", userId, cursor, limit);

        NotificationListResponseDto notifications = notificationService.getMyNotifications(userId, cursor, limit);

        return ResponseEntity.ok(
                ApiResponse.of(
                        org.springframework.http.HttpStatus.OK,
                        "알림 목록 조회에 성공하였습니다.",
                        notifications
                )
        );
    }

    // 안읽은 알림 개수 조회
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<UnreadCountResponseDto>> getUnreadCount(@UserId Long userId) {
        UnreadCountResponseDto count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(ApiResponse.ok(count));
    }

    // 개별 알림 읽음 처리
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@UserId Long userId,
                                                        @PathVariable Long notificationId) {
        log.info("알림 읽음 처리 요청 - userId: {}, notificationId: {}", userId, notificationId);

        notificationService.markAsRead(userId, notificationId);

        return ResponseEntity.ok(ApiResponse.noContent());
    }
}
