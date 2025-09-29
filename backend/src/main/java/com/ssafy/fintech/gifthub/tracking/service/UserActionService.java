package com.ssafy.fintech.gifthub.tracking.service;

import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.tracking.entity.ActionType;
import com.ssafy.fintech.gifthub.tracking.entity.UserAction;
import com.ssafy.fintech.gifthub.tracking.repository.UserActionRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserActionService {

    private final UserActionRepository userActionRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public void trackRecommendationView(Long userId, String sessionId, Integer count, Map<String, Object> context) {
        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                UserAction action = UserAction.builder()
                        .sessionId(sessionId)
                        .user(user)
                        .actionType(ActionType.RECOMMENDATION_VIEW)
                        .contextData(context)
                        .build();

                userActionRepository.save(action);

                String redisKey = "user_behavior:" + userId;
                Map<String, Object> behaviorData = Map.of(
                        "action", "recommendation_view",
                        "timestamp", LocalDateTime.now().toString(),
                        "count", String.valueOf(count),
                        "sessionId", sessionId
                );

                String timestampKey = redisKey + ":" + System.currentTimeMillis();
                redisTemplate.opsForHash().putAll(timestampKey, behaviorData);
                redisTemplate.expire(timestampKey, 7, TimeUnit.DAYS);

                // 추천 조회 메트릭 업데이트
                updateRecommendationMetrics();

                // CTR 계산을 위한 views 카운트 증가
                updateCTRViews();

                // 일일 분석 데이터 업데이트
                updateDailyAnalytics("recommendation", "view", context);

                // 사용자 참여도 점수 업데이트
                updateEngagementScore(userId, "view");

                log.info("Tracked recommendation view for user: {}, count: {}", userId, count);
            }
        }
    }

    public void trackClick(Long userId, Long postId, Map<String, Object> context) {
        if (userId != null && postId != null) {
            User user = userRepository.findById(userId).orElse(null);
            Post post = postRepository.findById(postId).orElse(null);

            if (user != null && post != null) {
                String sessionId = context.get("sessionId") != null ?
                    context.get("sessionId").toString() : generateSessionId(userId);

                UserAction action = UserAction.builder()
                        .sessionId(sessionId)
                        .user(user)
                        .actionType(ActionType.POST_CLICK)
                        .targetPost(post)
                        .contextData(context)
                        .build();

                userActionRepository.save(action);

                String redisKey = "user_behavior:" + userId;
                Map<String, Object> behaviorData = Map.of(
                        "action", "post_click",
                        "timestamp", LocalDateTime.now().toString(),
                        "postId", String.valueOf(postId),
                        "menuId", String.valueOf(post.getGifticon().getMenu().getId()),
                        "categoryId", String.valueOf(post.getGifticon().getMenu().getBrand().getId()),
                        "sessionId", sessionId
                );

                redisTemplate.opsForHash().putAll(redisKey + ":" + System.currentTimeMillis(), behaviorData);
                redisTemplate.expire(redisKey + ":" + System.currentTimeMillis(), 7, TimeUnit.DAYS);

                updateCTRMetrics(userId, postId);

                // 카테고리별 클릭 분석 데이터 업데이트
                String categoryName = post.getGifticon().getMenu().getBrand().getName();
                updateCategoryPerformance(categoryName, "click");

                // 일일 분석 데이터 업데이트
                updateDailyAnalytics("post", "click", context);

                // 사용자 참여도 점수 업데이트
                updateEngagementScore(userId, "click");

                log.info("Tracked click for user: {}, post: {}", userId, postId);
            }
        }
    }

    public void trackPurchase(Long userId, Long postId, Integer amount) {
        if (userId != null && postId != null) {
            User user = userRepository.findById(userId).orElse(null);
            Post post = postRepository.findById(postId).orElse(null);

            if (user != null && post != null) {
                String sessionId = generateSessionId(userId);

                Map<String, Object> context = Map.of(
                        "amount", amount,
                        "purchaseTime", LocalDateTime.now().toString()
                );

                UserAction action = UserAction.builder()
                        .sessionId(sessionId)
                        .user(user)
                        .actionType(ActionType.PURCHASE)
                        .targetPost(post)
                        .contextData(context)
                        .build();

                userActionRepository.save(action);

                String redisKey = "user_behavior:" + userId;
                Map<String, Object> behaviorData = Map.of(
                        "action", "purchase",
                        "timestamp", LocalDateTime.now().toString(),
                        "postId", String.valueOf(postId),
                        "amount", String.valueOf(amount),
                        "sessionId", sessionId
                );

                redisTemplate.opsForHash().putAll(redisKey + ":" + System.currentTimeMillis(), behaviorData);
                redisTemplate.expire(redisKey + ":" + System.currentTimeMillis(), 7, TimeUnit.DAYS);

                updateConversionMetrics(userId, postId, amount);

                // 카테고리별 구매 분석 데이터 업데이트
                String categoryName = post.getGifticon().getMenu().getBrand().getName();
                updateCategoryPerformance(categoryName, "purchase");

                // 일일 분석 데이터 업데이트
                updateDailyAnalytics("post", "purchase", context);

                // 사용자 참여도 점수 업데이트
                updateEngagementScore(userId, "purchase");

                log.info("Tracked purchase for user: {}, post: {}, amount: {}", userId, postId, amount);
            }
        }
    }

    private void updateCTRMetrics(Long userId, Long postId) {
        String dailyKey = "ctr:" + LocalDateTime.now().toLocalDate();
        safeIncrement(dailyKey, "clicks", 1);
        redisTemplate.expire(dailyKey, 30, TimeUnit.DAYS);

        String userKey = "user_ctr:" + userId;
        safeIncrement(userKey, "clicks", 1);
        redisTemplate.expire(userKey, 30, TimeUnit.DAYS);
    }

    private void updateConversionMetrics(Long userId, Long postId, Integer amount) {
        String dailyKey = "conversion:" + LocalDateTime.now().toLocalDate();
        safeIncrement(dailyKey, "purchases", 1);
        safeIncrement(dailyKey, "revenue", amount);
        redisTemplate.expire(dailyKey, 30, TimeUnit.DAYS);

        String userKey = "user_conversion:" + userId;
        safeIncrement(userKey, "purchases", 1);
        redisTemplate.expire(userKey, 30, TimeUnit.DAYS);
    }

    private String generateSessionId(Long userId) {
        return "session_" + userId + "_" + System.currentTimeMillis();
    }

    private void updateRecommendationMetrics() {
        String dailyKey = "recommendation_metrics:" + LocalDateTime.now().toLocalDate();
        safeIncrement(dailyKey, "views", 1);
        redisTemplate.expire(dailyKey, 30, TimeUnit.DAYS);

        // 전역 추천 조회 수 업데이트
        String globalKey = "global_metrics:recommendations";
        safeIncrement(globalKey, "total_views", 1);
        redisTemplate.expire(globalKey, 90, TimeUnit.DAYS);
    }

    private void updateCTRViews() {
        String dailyKey = "ctr:" + LocalDateTime.now().toLocalDate();
        safeIncrement(dailyKey, "views", 1);
        redisTemplate.expire(dailyKey, 30, TimeUnit.DAYS);
    }

    private void updateCategoryPerformance(String categoryName, String actionType) {
        try {
            // 카테고리 이름을 안전한 영어로 변환
            String safeCategory = convertToSafeKey(categoryName);

            String categoryKey = "category_performance:" + LocalDateTime.now().toLocalDate();
            String fieldName = safeCategory + "_" + actionType;
            safeIncrement(categoryKey, fieldName, 1);
            redisTemplate.expire(categoryKey, 7, TimeUnit.DAYS);

            // 주간 카테고리 성과 추적
            String weeklyKey = "category_performance_weekly:" + getWeekKey();
            safeIncrement(weeklyKey, fieldName, 1);
            redisTemplate.expire(weeklyKey, 14, TimeUnit.DAYS);

            log.debug("Updated category performance: {} -> {} for action: {}", categoryName, safeCategory, actionType);
        } catch (Exception e) {
            log.warn("Failed to update category performance for {}: {}", categoryName, e.getMessage());
        }
    }

    private String convertToSafeKey(String input) {
        if (input == null) return "unknown";

        // 한글 브랜드명을 안전한 영어 키로 변환
        return input.toLowerCase()
                .replace("스타벅스", "starbucks")
                .replace("이디야", "ediya")
                .replace("투썸플레이스", "twosome")
                .replace("커피빈", "coffeebean")
                .replace("맥도날드", "mcdonalds")
                .replace("버거킹", "burgerking")
                .replace("kfc", "kfc")
                .replace("롯데리아", "lotteria")
                .replace("피자헛", "pizzahut")
                .replace("도미노피자", "dominos")
                .replace("파파존스", "papajohns")
                .replaceAll("[^a-zA-Z0-9_]", "_") // 특수문자를 _로 변환
                .replaceAll("_{2,}", "_") // 연속된 _를 하나로
                .replaceAll("^_|_$", ""); // 앞뒤 _제거
    }

    private void updateDailyAnalytics(String type, String action, Map<String, Object> context) {
        String analyticsKey = "recommendation_analytics:" + LocalDateTime.now().toLocalDate();

        // 기본 액션 카운트
        safeIncrement(analyticsKey, type + "_" + action, 1);

        // 시간대별 분석
        int hour = LocalDateTime.now().getHour();
        String timeKey = "time_trends:" + LocalDateTime.now().toLocalDate();
        String hourField = "hour_" + String.format("%02d", hour); // hour_00, hour_01, ... hour_23
        safeIncrement(timeKey, hourField, 1);
        redisTemplate.expire(timeKey, 7, TimeUnit.DAYS);

        // 컨텍스트별 분석 (날씨, 성별 등)
        if (context != null) {
            context.forEach((key, value) -> {
                if (key.equals("context") && value != null) {
                    updateContextMetrics(value.toString(), action);
                }
            });
        }

        redisTemplate.expire(analyticsKey, 7, TimeUnit.DAYS);
    }

    private String getWeekKey() {
        // ISO 주차 계산 (년도-주차 형태로 반환)
        return LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("YYYY-'W'ww")
        );
    }

    private void updateContextMetrics(String context, String actionType) {
        if (context != null && !context.isEmpty()) {
            String contextKey = "context_metrics:" + context + ":" + LocalDateTime.now().toLocalDate();
            safeIncrement(contextKey, actionType, 1);
            redisTemplate.expire(contextKey, 30, TimeUnit.DAYS);
        }
    }

    private void updateEngagementScore(Long userId, String actionType) {
        String userEngagementKey = "user_engagement:" + userId;

        // 액션별 점수 부여
        double score = switch (actionType) {
            case "view" -> 0.1;
            case "click" -> 0.5;
            case "purchase" -> 2.0;
            default -> 0.0;
        };

        safeDoubleIncrement(userEngagementKey, "total_score", score);
        safeIncrement(userEngagementKey, "action_count", 1);
        redisTemplate.expire(userEngagementKey, 30, TimeUnit.DAYS);

        // 사용자 활동도 등급 업데이트
        updateUserActivityLevel(userId);
    }

    private void updateUserActivityLevel(Long userId) {
        String userEngagementKey = "user_engagement:" + userId;

        try {
            Object totalScoreObj = redisTemplate.opsForHash().get(userEngagementKey, "total_score");
            Object actionCountObj = redisTemplate.opsForHash().get(userEngagementKey, "action_count");

            if (totalScoreObj != null && actionCountObj != null) {
                double totalScore = Double.parseDouble(totalScoreObj.toString());
                int actionCount = Integer.parseInt(actionCountObj.toString());

                String activityLevel;
                if (totalScore >= 50 && actionCount >= 20) {
                    activityLevel = "HIGH";
                } else if (totalScore >= 15 && actionCount >= 10) {
                    activityLevel = "MEDIUM";
                } else {
                    activityLevel = "LOW";
                }

                redisTemplate.opsForHash().put(userEngagementKey, "activity_level", activityLevel);
                log.debug("Updated user activity level - User: {}, Level: {}, Score: {}, Count: {}",
                        userId, activityLevel, totalScore, actionCount);
            }
        } catch (Exception e) {
            log.error("Failed to update user activity level for user: {}", userId, e);
            // Redis 데이터 초기화
            resetUserEngagementData(userId);
        }
    }

    private void resetUserEngagementData(Long userId) {
        try {
            String userEngagementKey = "user_engagement:" + userId;
            redisTemplate.opsForHash().put(userEngagementKey, "total_score", "0.0");
            redisTemplate.opsForHash().put(userEngagementKey, "action_count", "0");
            redisTemplate.opsForHash().put(userEngagementKey, "activity_level", "LOW");
            log.info("Reset engagement data for user: {}", userId);
        } catch (Exception e) {
            log.error("Failed to reset engagement data for user: {}", userId, e);
        }
    }

    public void trackRealTimeMetrics(String eventType, Map<String, Object> data) {
        String realtimeKey = "realtime_metrics:" + LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd:HH"));

        safeIncrement(realtimeKey, eventType, 1);
        redisTemplate.expire(realtimeKey, 24, TimeUnit.HOURS);

        // 추가 컨텍스트 데이터가 있으면 저장
        if (data != null && !data.isEmpty()) {
            String contextKey = realtimeKey + ":context";
            redisTemplate.opsForHash().putAll(contextKey, data);
            redisTemplate.expire(contextKey, 24, TimeUnit.HOURS);
        }
    }

    /**
     * 안전한 정수 증가 연산 - 기존 값이 잘못된 형태일 경우 0부터 시작
     */
    private void safeIncrement(String key, String field, long delta) {
        try {
            redisTemplate.opsForHash().increment(key, field, delta);
        } catch (Exception e) {
            log.warn("Failed to increment {}.{}, resetting to 0 and trying again: {}", key, field, e.getMessage());
            try {
                redisTemplate.opsForHash().put(key, field, String.valueOf(delta));
            } catch (Exception e2) {
                log.error("Failed to reset and set {}.{}: {}", key, field, e2.getMessage());
            }
        }
    }

    /**
     * 안전한 실수 증가 연산 - 기존 값이 잘못된 형태일 경우 0부터 시작
     */
    private void safeDoubleIncrement(String key, String field, double delta) {
        try {
            redisTemplate.opsForHash().increment(key, field, delta);
        } catch (Exception e) {
            log.warn("Failed to increment double {}.{}, resetting to 0 and trying again: {}", key, field, e.getMessage());
            try {
                redisTemplate.opsForHash().put(key, field, String.valueOf(delta));
            } catch (Exception e2) {
                log.error("Failed to reset and set double {}.{}: {}", key, field, e2.getMessage());
            }
        }
    }

    // Redis 키 정리를 위한 유틸리티 메서드
    public void cleanupCorruptedTimeData() {
        try {
            String timeKey = "time_trends:" + LocalDateTime.now().toLocalDate();
            Map<Object, Object> timeData = redisTemplate.opsForHash().entries(timeKey);

            // 깨진 키 찾기 및 삭제
            for (Object key : timeData.keySet()) {
                String keyStr = key.toString();
                if (!keyStr.startsWith("hour_") || keyStr.contains("��")) {
                    log.warn("Removing corrupted time data key: {}", keyStr);
                    redisTemplate.opsForHash().delete(timeKey, key);
                }
            }

            // 올바른 형식으로 다시 초기화
            for (int hour = 0; hour < 24; hour++) {
                String hourField = "hour_" + String.format("%02d", hour);
                if (!redisTemplate.opsForHash().hasKey(timeKey, hourField)) {
                    redisTemplate.opsForHash().put(timeKey, hourField, "0");
                }
            }

            redisTemplate.expire(timeKey, 7, TimeUnit.DAYS);
            log.info("Cleaned up corrupted time data for key: {}", timeKey);

        } catch (Exception e) {
            log.error("Failed to cleanup corrupted time data: {}", e.getMessage(), e);
        }
    }
}