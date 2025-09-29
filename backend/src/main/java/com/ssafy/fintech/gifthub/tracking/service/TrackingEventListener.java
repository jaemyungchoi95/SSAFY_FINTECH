package com.ssafy.fintech.gifthub.tracking.service;

import com.ssafy.fintech.gifthub.tracking.event.PostClickEvent;
import com.ssafy.fintech.gifthub.tracking.event.RecommendationViewEvent;
import com.ssafy.fintech.gifthub.notification.event.OrderCompletedEvent;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class TrackingEventListener {

    private final UserActionService userActionService;
    private final PostRepository postRepository;

    @EventListener
    @Async
    public void handleRecommendationView(RecommendationViewEvent event) {
        log.debug("Processing RecommendationViewEvent for user: {}", event.getUserId());

        Map<String, Object> contextData = new HashMap<>();
        contextData.put("context", event.getContext());
        contextData.put("timestamp", event.getEventTime().toString());
        contextData.put("count", String.valueOf(event.getCount()));

        if (event.getAdditionalData() != null) {
            // AdditionalData의 모든 값을 String으로 변환하여 추가
            event.getAdditionalData().forEach((key, value) ->
                contextData.put(key, value != null ? String.valueOf(value) : null));
        }

        userActionService.trackRecommendationView(
                event.getUserId(),
                event.getSessionId(),
                event.getCount(),
                contextData
        );
    }

    @EventListener
    @Async
    public void handlePostClick(PostClickEvent event) {
        log.debug("Processing PostClickEvent for user: {}, post: {}", event.getUserId(), event.getPostId());

        Map<String, Object> contextData = new HashMap<>();
        contextData.put("source", event.getSource());
        contextData.put("timestamp", event.getEventTime().toString());
        contextData.put("sessionId", event.getSessionId());

        if (event.getAdditionalData() != null) {
            // AdditionalData의 모든 값을 String으로 변환하여 추가
            event.getAdditionalData().forEach((key, value) ->
                contextData.put(key, value != null ? String.valueOf(value) : null));
        }

        userActionService.trackClick(event.getUserId(), event.getPostId(), contextData);
    }

    @EventListener
    @Async
    public void handleOrderCompleted(OrderCompletedEvent event) {
        log.info("Processing OrderCompletedEvent for buyer: {}, post: {}, order: {}",
                event.getBuyerUserId(), event.getPostId(), event.getOrderId());

        try {
            // Post에서 실제 거래 금액 조회
            Integer amount = postRepository.findById(event.getPostId())
                    .map(com.ssafy.fintech.gifthub.post.entity.Post::getPrice)
                    .orElse(0);

            // 구매 추적
            userActionService.trackPurchase(
                    event.getBuyerUserId(),
                    event.getPostId(),
                    amount
            );

            // 실시간 메트릭 수집
            Map<String, Object> metricsData = new HashMap<>();
            metricsData.put("orderId", String.valueOf(event.getOrderId()));
            metricsData.put("buyerId", String.valueOf(event.getBuyerUserId()));
            metricsData.put("sellerId", String.valueOf(event.getSellerUserId()));
            metricsData.put("postId", String.valueOf(event.getPostId()));
            metricsData.put("forkId", String.valueOf(event.getForkId()));
            metricsData.put("amount", String.valueOf(amount));
            metricsData.put("timestamp", java.time.LocalDateTime.now().toString());

            userActionService.trackRealTimeMetrics("purchase_completed", metricsData);

            log.info("Purchase tracking completed for buyer: {}, amount: {}", event.getBuyerUserId(), amount);

        } catch (Exception e) {
            log.error("Failed to process OrderCompletedEvent for buyer: {}, post: {}",
                    event.getBuyerUserId(), event.getPostId(), e);
        }
    }
}