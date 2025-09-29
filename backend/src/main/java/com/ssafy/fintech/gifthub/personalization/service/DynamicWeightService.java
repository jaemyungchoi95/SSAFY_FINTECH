package com.ssafy.fintech.gifthub.personalization.service;

import com.ssafy.fintech.gifthub.personalization.dto.UserRecommendationProfile;
import com.ssafy.fintech.gifthub.recommendation.service.ContextAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DynamicWeightService {

    private final ContextAnalysisService contextAnalysisService;
    private final UserProfileService userProfileService;
    private final RedisTemplate<String, Object> redisTemplate;
    private String context;

    public Map<String, Double> calculatePersonalizedWeights(Long userId, String context) {
        log.info("=== 개인화 가중치 계산 시작 ===");
        log.info("User ID: {}, Context: {}", userId, context);

        Map<String, Double> baseWeights = getBaseContextWeights(context);
        log.info("기본 컨텍스트 가중치 개수: {}", baseWeights.size());

        if (userId == null) {
            log.info("User ID가 null이므로 기본 가중치 반환");
            return baseWeights;
        }

        String cacheKey = "personalized_weights:" + userId + ":" + context;
        Map<String, Double> cachedWeights = null;
        try {
            @SuppressWarnings("unchecked")
            Map<String, Double> cached = (Map<String, Double>) redisTemplate.opsForValue().get(cacheKey);
            cachedWeights = cached;
        } catch (Exception e) {
            log.warn("Failed to retrieve cached weights for user {}: {}", userId, e.getMessage());
        }

        if (cachedWeights != null) {
            log.info("캐시된 개인화 가중치 사용 - User: {}, 가중치 개수: {}", userId, cachedWeights.size());
            return cachedWeights;
        }

        UserRecommendationProfile profile = userProfileService.getUserProfile(userId);
        if (profile == null) {
            log.info("사용자 프로필이 없음 - User: {}, 기본 가중치 반환", userId);
            return baseWeights;
        }

        log.info("사용자 프로필 발견 - User: {}, 개인화 적용 시작", userId);
        Map<String, Double> personalizedWeights = applyPersonalization(baseWeights, profile, context);

        redisTemplate.opsForValue().set(cacheKey, personalizedWeights, Duration.ofMinutes(30));

        log.info("개인화 가중치 생성 완료 - User: {}, 기본: {}개 → 개인화: {}개",
                userId, baseWeights.size(), personalizedWeights.size());
        log.info("=== 개인화 가중치 계산 완료 ===");

        return personalizedWeights;
    }

    private Map<String, Double> applyPersonalization(Map<String, Double> baseWeights,
                                                   UserRecommendationProfile profile, String context) {
        this.context = context;
        Map<String, Double> personalizedWeights = new HashMap<>(baseWeights);

        applyCategoryPersonalization(personalizedWeights, profile.getCategoryPreferences());

        applyTimePersonalization(personalizedWeights, profile.getTimePreferences());

        applyPricePersonalization(personalizedWeights, profile.getPriceSensitivity());

        applyEngagementBoost(personalizedWeights, profile.getOverallEngagement());

        return personalizedWeights;
    }

    private void applyCategoryPersonalization(Map<String, Double> weights,
                                            Map<String, Double> categoryPreferences) {
        if (categoryPreferences == null || categoryPreferences.isEmpty()) {
            return;
        }

        double maxPreference = categoryPreferences.values().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.0);

        for (Map.Entry<String, Double> prefEntry : categoryPreferences.entrySet()) {
            String category = prefEntry.getKey().toLowerCase();
            double preferenceStrength = prefEntry.getValue() / maxPreference;

            for (Map.Entry<String, Double> weightEntry : weights.entrySet()) {
                String keyword = weightEntry.getKey().toLowerCase();
                if (keyword.contains(category) || category.contains(keyword)) {
                    double boost = 1.0 + (preferenceStrength * 0.5);
                    weights.put(weightEntry.getKey(), weightEntry.getValue() * boost);
                }
            }
        }
    }

    private void applyTimePersonalization(Map<String, Double> weights,
                                        Map<Integer, Double> timePreferences) {
        if (timePreferences == null || timePreferences.isEmpty()) {
            return;
        }

        int currentHour = LocalDateTime.now().getHour();
        double currentHourPreference = timePreferences.getOrDefault(currentHour, 0.1);

        double maxTimePreference = timePreferences.values().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.1);

        double timePersonalizationFactor = 1.0 + (currentHourPreference / maxTimePreference * 0.3);

        weights.replaceAll((k, v) -> v * timePersonalizationFactor);
    }

    private void applyPricePersonalization(Map<String, Double> weights,
                                         UserRecommendationProfile.PriceSensitivity priceSensitivity) {
        if (priceSensitivity == null) {
            return;
        }

        double discountBoost = 1.0 + priceSensitivity.getDiscountSensitivity() * 0.4;

        for (String key : weights.keySet()) {
            if (key.toLowerCase().contains("할인") || key.toLowerCase().contains("세일") ||
                key.toLowerCase().contains("저렴")) {
                weights.put(key, weights.get(key) * discountBoost);
            }
        }
    }

    private void applyEngagementBoost(Map<String, Double> weights, Double overallEngagement) {
        if (overallEngagement == null || overallEngagement < 0.1) {
            return;
        }

        double engagementBoost = 1.0 + (overallEngagement * 0.2);
        weights.replaceAll((k, v) -> v * engagementBoost);
    }

    private Map<String, Double> getBaseContextWeights(String context) {
        try {
            int currentHour = LocalDateTime.now().getHour();
            Map<String, Double> timeWeights = contextAnalysisService.getTimeBasedWeights(currentHour);

            Map<String, Double> baseWeights = new HashMap<>(timeWeights);

            if (context != null) {
                String[] contextParts = context.split(",");
                for (String part : contextParts) {
                    String[] keyValue = part.split(":");
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim();
                        if (key.equals("weather")) {
                            Map<String, Double> weatherWeights = contextAnalysisService
                                    .getWeatherBasedWeights(keyValue[1].trim());
                            baseWeights.putAll(weatherWeights);
                        } else if (key.equals("gender")) {
                            Map<String, Double> genderWeights = contextAnalysisService
                                    .getGenderBasedWeights(keyValue[1].trim());
                            baseWeights.putAll(genderWeights);
                        }
                    }
                }
            }

            return baseWeights;
        } catch (Exception e) {
            log.error("Error getting base context weights: {}", e.getMessage());
            return Map.of("기본", 1.0);
        }
    }

    @Scheduled(fixedRate = 300000)
    public void updateGlobalWeights() {
        try {
            log.debug("Updating global recommendation weights...");

            String analyticsKey = "recommendation_analytics:" + LocalDateTime.now().toLocalDate();
            Map<Object, Object> dailyAnalytics = redisTemplate.opsForHash().entries(analyticsKey);

            if (!dailyAnalytics.isEmpty()) {
                analyzeAndUpdateWeights(dailyAnalytics);
            }

            log.info("Global weight update completed");
        } catch (Exception e) {
            log.error("Error updating global weights: {}", e.getMessage(), e);
            // Redis 데이터 문제 시 기본 가중치로 초기화
            initializeDefaultWeights();
        }
    }

    private void analyzeAndUpdateWeights(Map<Object, Object> analytics) {
        log.debug("Analyzing {} analytics entries for weight optimization", analytics.size());

        try {
            // 전역 CTR 분석
            analyzeGlobalCTR();

            // 카테고리별 성과 분석
            analyzeCategoryPerformance();

            // 시간대별 트렌드 분석
            analyzeTimeBasedTrends();

            // 컨텍스트 가중치 최적화
            optimizeContextWeights();

            log.info("Weight optimization completed successfully");
        } catch (Exception e) {
            log.error("Error during weight analysis: {}", e.getMessage(), e);
        }
    }

    private void analyzeGlobalCTR() {
        try {
            String ctrKey = "ctr:" + LocalDateTime.now().toLocalDate();
            Map<Object, Object> ctrData = redisTemplate.opsForHash().entries(ctrKey);

            if (!ctrData.isEmpty()) {
                Object clicksObj = ctrData.get("clicks");
                Object viewsObj = ctrData.get("views");

                if (clicksObj != null && viewsObj != null) {
                    double clicks = Double.parseDouble(clicksObj.toString());
                    double views = Double.parseDouble(viewsObj.toString());
                    double ctr = views > 0 ? clicks / views : 0.0;

                    log.info("Global CTR Analysis - Clicks: {}, Views: {}, CTR: {}%",
                            clicks, views, String.format("%.2f", ctr * 100));

                    // CTR이 낮으면 추천 알고리즘 조정
                    if (ctr < 0.05) { // 5% 미만
                        adjustLowCTRWeights(ctr);
                    } else if (ctr > 0.15) { // 15% 이상
                        reinforceHighCTRWeights(ctr);
                    } else {
                        log.info("CTR is in normal range ({}%), no adjustment needed", String.format("%.2f", ctr * 100));
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Failed to analyze global CTR: {}", e.getMessage());
        }
    }

    private void analyzeCategoryPerformance() {
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
            String analyticsKey = "category_performance:" + cutoffDate.toLocalDate();

            Map<Object, Object> categoryData = redisTemplate.opsForHash().entries(analyticsKey);

            for (Map.Entry<Object, Object> entry : categoryData.entrySet()) {
                try {
                    String category = entry.getKey().toString();
                    double performance = Double.parseDouble(entry.getValue().toString());

                    // 성과가 좋은 카테고리는 가중치 증가
                    if (performance > 0.1) {
                        increaseCategoryWeight(category, 0.1);
                    } else if (performance < 0.02) {
                        decreaseCategoryWeight(category, 0.05);
                    }
                } catch (NumberFormatException e) {
                    log.warn("Invalid category performance data: {} -> {}", entry.getKey(), entry.getValue());
                }
            }
        } catch (Exception e) {
            log.warn("Failed to analyze category performance: {}", e.getMessage());
        }
    }

    private void analyzeTimeBasedTrends() {
        try {
            String timeKey = "time_trends:" + LocalDateTime.now().toLocalDate();
            Map<Object, Object> timeData = redisTemplate.opsForHash().entries(timeKey);

            // 시간대별 참여도 분석 및 가중치 조정
            for (Map.Entry<Object, Object> entry : timeData.entrySet()) {
                try {
                    String keyStr = entry.getKey().toString();
                    // hour_XX 형식에서 XX 추출
                    if (keyStr.startsWith("hour_")) {
                        int hour = Integer.parseInt(keyStr.substring(5)); // "hour_" 이후 숫자 추출
                        double engagement = Double.parseDouble(entry.getValue().toString());
                        adjustTimeBasedWeights(hour, engagement);
                    }
                } catch (NumberFormatException e) {
                    log.warn("Invalid time data format: {} -> {}", entry.getKey(), entry.getValue());
                }
            }
        } catch (Exception e) {
            log.warn("Failed to analyze time-based trends: {}", e.getMessage());
        }
    }

    private void optimizeContextWeights() {
        // 컨텍스트별 성과 데이터 수집
        Map<String, Double> contextPerformance = gatherContextPerformance();

        // 상위 성과 컨텍스트의 가중치 강화
        contextPerformance.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .forEach(entry -> {
                    String context = entry.getKey();
                    double performance = entry.getValue();

                    if (performance > 0.08) { // 8% 이상 성과
                        String weightKey = "optimized_weights:" + context;
                        redisTemplate.opsForHash().increment(weightKey, "boost", 0.1);
                        redisTemplate.expire(weightKey, java.time.Duration.ofDays(7));
                    }
                });
    }

    private void adjustLowCTRWeights(double currentCtr) {
        // 이전 값 조회
        String adjustmentKey = "weight_adjustments:diversity";
        String previousValue = (String) redisTemplate.opsForValue().get(adjustmentKey);
        double previousBoost = previousValue != null ? Double.parseDouble(previousValue) : 1.0;

        // CTR이 낮을 때 추천 다양성 증가
        double newBoost = 1.2;
        redisTemplate.opsForValue().set(adjustmentKey, String.valueOf(newBoost), java.time.Duration.ofHours(6));

        log.info("🔽 Low CTR Adjustment - CTR: {}% → Applied diversity boost: {} → {}",
                String.format("%.2f", currentCtr * 100),
                String.format("%.2f", previousBoost),
                String.format("%.2f", newBoost));
    }

    private void reinforceHighCTRWeights(double currentCtr) {
        // 이전 값 조회
        String adjustmentKey = "weight_adjustments:reinforcement";
        String previousValue = (String) redisTemplate.opsForValue().get(adjustmentKey);
        double previousBoost = previousValue != null ? Double.parseDouble(previousValue) : 1.0;

        // CTR이 높을 때 현재 전략 강화
        double newBoost = 1.1;
        redisTemplate.opsForValue().set(adjustmentKey, String.valueOf(newBoost), java.time.Duration.ofHours(6));

        log.info("🔼 High CTR Reinforcement - CTR: {}% → Applied strategy reinforcement: {} → {}",
                String.format("%.2f", currentCtr * 100),
                String.format("%.2f", previousBoost),
                String.format("%.2f", newBoost));
    }

    private void increaseCategoryWeight(String category, double increment) {
        String weightKey = "category_weights:" + category;
        redisTemplate.opsForHash().increment(weightKey, "weight", increment);
        redisTemplate.expire(weightKey, java.time.Duration.ofDays(7));
    }

    private void decreaseCategoryWeight(String category, double decrement) {
        String weightKey = "category_weights:" + category;
        redisTemplate.opsForHash().increment(weightKey, "weight", -decrement);
        redisTemplate.expire(weightKey, java.time.Duration.ofDays(7));
    }

    private void adjustTimeBasedWeights(int hour, double engagement) {
        String timeWeightKey = "time_weights:" + hour;

        if (engagement > 0.1) {
            redisTemplate.opsForHash().increment(timeWeightKey, "boost", 0.05);
        } else if (engagement < 0.02) {
            redisTemplate.opsForHash().increment(timeWeightKey, "boost", -0.02);
        }

        redisTemplate.expire(timeWeightKey, java.time.Duration.ofDays(7));
    }

    private Map<String, Double> gatherContextPerformance() {
        Map<String, Double> performance = new HashMap<>();

        try {
            // 날씨별 성과
            String[] weathers = {"sunny", "rainy", "cloudy", "snowy"};
            for (String weather : weathers) {
                try {
                    String perfKey = "context_performance:weather:" + weather;
                    Object perfObj = redisTemplate.opsForValue().get(perfKey);
                    if (perfObj != null) {
                        performance.put("weather:" + weather, Double.parseDouble(perfObj.toString()));
                    }
                } catch (Exception e) {
                    log.warn("Failed to get weather performance for {}: {}", weather, e.getMessage());
                }
            }

            // 성별 성과
            String[] genders = {"male", "female"};
            for (String gender : genders) {
                try {
                    String perfKey = "context_performance:gender:" + gender;
                    Object perfObj = redisTemplate.opsForValue().get(perfKey);
                    if (perfObj != null) {
                        performance.put("gender:" + gender, Double.parseDouble(perfObj.toString()));
                    }
                } catch (Exception e) {
                    log.warn("Failed to get gender performance for {}: {}", gender, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.warn("Failed to gather context performance: {}", e.getMessage());
        }

        return performance;
    }

    private void initializeDefaultWeights() {
        try {
            log.info("Initializing default weights due to Redis data issues...");

            // 기본 카테고리 가중치 설정
            Map<String, Double> defaultCategoryWeights = Map.of(
                    "커피", 1.2,
                    "디저트", 1.1,
                    "치킨", 1.3,
                    "피자", 1.2,
                    "한식", 1.1
            );

            for (Map.Entry<String, Double> entry : defaultCategoryWeights.entrySet()) {
                String weightKey = "category_weights:" + entry.getKey();
                redisTemplate.opsForHash().put(weightKey, "weight", entry.getValue().toString());
                redisTemplate.expire(weightKey, java.time.Duration.ofDays(7));
            }

            // 기본 시간대 가중치 설정
            for (int hour = 0; hour < 24; hour++) {
                String timeWeightKey = "time_weights:" + hour;
                double baseBoost = hour >= 6 && hour <= 22 ? 1.0 : 0.8; // 활동 시간대 기본 부스트
                redisTemplate.opsForHash().put(timeWeightKey, "boost", String.valueOf(baseBoost));
                redisTemplate.expire(timeWeightKey, java.time.Duration.ofDays(7));
            }

            // 시간대별 트렌드 기본 데이터 초기화
            String todayTimeTrends = "time_trends:" + LocalDateTime.now().toLocalDate();
            for (int hour = 0; hour < 24; hour++) {
                String hourField = "hour_" + String.format("%02d", hour);
                redisTemplate.opsForHash().put(todayTimeTrends, hourField, "0");
            }
            redisTemplate.expire(todayTimeTrends, java.time.Duration.ofDays(7));

            log.info("Default weights initialization completed");

        } catch (Exception e) {
            log.error("Failed to initialize default weights: {}", e.getMessage(), e);
        }
    }
}