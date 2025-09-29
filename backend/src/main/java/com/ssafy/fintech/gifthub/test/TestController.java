package com.ssafy.fintech.gifthub.test;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.notification.event.ForkCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    private final ApplicationEventPublisher eventPublisher;

    @GetMapping("/jwt")
    public ResponseEntity<?> testJwtAuth(@UserId Long userId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        log.info("JWT Test - UserId: {}, Auth: {}, Principal: {}", 
                userId, auth != null ? auth.getName() : "null", 
                auth != null ? auth.getPrincipal() : "null");
        
        return ResponseEntity.ok(Map.of(
                "message", "JWT Authentication Success",
                "userId", userId,
                "principal", auth != null ? auth.getPrincipal() : "null",
                "authenticated", auth != null ? auth.isAuthenticated() : false
        ));
    }

    @GetMapping("/public")
    public ResponseEntity<?> testPublic() {
        log.info("Public endpoint accessed");
        return ResponseEntity.ok(Map.of("message", "Public endpoint - no auth required"));
    }

    // 테스트용 이벤트 발행
    @PostMapping("/event/fork-created")
    public ResponseEntity<ApiResponse<String>> testForkCreatedEvent(@UserId Long userId,
                                                                    @RequestBody Map<String, Object> request) {
        Long postId = Long.valueOf(request.get("postId").toString());
        Long sellerUserId = Long.valueOf(request.get("sellerUserId").toString());

        // 간단한 이벤트 발행
        ForkCreatedEvent event = new ForkCreatedEvent(
                1L, // forkId
                postId,
                userId, // buyerUserId
                sellerUserId
        );

        eventPublisher.publishEvent(event);
        
        log.info("테스트 이벤트 발행 완료 - ForkCreatedEvent: forkId=1, postId={}, buyerId={}, sellerId={}", 
                postId, userId, sellerUserId);
        
        return ResponseEntity.ok(ApiResponse.ok("찔러보기 생성 이벤트 발행 완료"));
    }
}