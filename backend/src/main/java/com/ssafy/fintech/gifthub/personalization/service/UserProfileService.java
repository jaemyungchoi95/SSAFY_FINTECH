package com.ssafy.fintech.gifthub.personalization.service;

import com.ssafy.fintech.gifthub.personalization.dto.UserRecommendationProfile;
import com.ssafy.fintech.gifthub.tracking.entity.ActionType;
import com.ssafy.fintech.gifthub.tracking.entity.UserAction;
import com.ssafy.fintech.gifthub.tracking.repository.UserActionRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileService {

    private final UserActionRepository userActionRepository;
    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public UserRecommendationProfile getUserProfile(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return null;
        }

        String cacheKey = "user_profile:" + userId;
        UserRecommendationProfile cached = (UserRecommendationProfile) redisTemplate.opsForValue().get(cacheKey);

        if (cached != null) {
            log.debug("Retrieved cached profile for user: {}", userId);
            return cached;
        }

        UserRecommendationProfile profile = buildUserProfile(user);

        redisTemplate.opsForValue().set(cacheKey, profile);
        redisTemplate.expire(cacheKey, java.time.Duration.ofHours(1));

        log.info("Built new profile for user: {}", userId);
        return profile;
    }

    public Map<String, Double> analyzeCategoryPreferences(Long userId) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        List<UserAction> recentActions = userActionRepository
                .findByUserAndTimestampAfterOrderByTimestampDesc(
                        userRepository.findById(userId).orElse(null), cutoffDate);

        Map<String, Integer> categoryFrequency = new HashMap<>();
        int totalInteractions = 0;

        for (UserAction action : recentActions) {
            if (action.getTargetPost() != null && action.getTargetPost().getGifticon() != null) {
                String brandName = action.getTargetPost().getGifticon().getMenu().getBrand().getName();
                categoryFrequency.put(brandName, categoryFrequency.getOrDefault(brandName, 0) + 1);
                totalInteractions++;
            }
        }

        Map<String, Double> preferences = new HashMap<>();
        for (Map.Entry<String, Integer> entry : categoryFrequency.entrySet()) {
            double preference = (double) entry.getValue() / totalInteractions;
            preferences.put(entry.getKey(), preference);
        }

        return preferences;
    }

    public Map<Integer, Double> analyzeTimePreferences(Long userId) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        List<UserAction> recentActions = userActionRepository
                .findByUserAndTimestampAfterOrderByTimestampDesc(
                        userRepository.findById(userId).orElse(null), cutoffDate);

        Map<Integer, Integer> hourFrequency = new HashMap<>();
        int totalActions = 0;

        for (UserAction action : recentActions) {
            int hour = action.getTimestamp().getHour();
            hourFrequency.put(hour, hourFrequency.getOrDefault(hour, 0) + 1);
            totalActions++;
        }

        Map<Integer, Double> timePreferences = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : hourFrequency.entrySet()) {
            double preference = (double) entry.getValue() / totalActions;
            timePreferences.put(entry.getKey(), preference);
        }

        return timePreferences;
    }

    public UserRecommendationProfile.PriceSensitivity analyzePriceSensitivity(Long userId) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        List<UserAction> purchaseActions = userActionRepository
                .findByUserAndActionTypeAndTimestampAfterOrderByTimestampDesc(
                        userRepository.findById(userId).orElse(null),
                        ActionType.PURCHASE,
                        cutoffDate);

        if (purchaseActions.isEmpty()) {
            return UserRecommendationProfile.PriceSensitivity.builder()
                    .averageDiscountSeekingRate(0.5)
                    .priceRange("MEDIUM")
                    .discountSensitivity(0.5)
                    .averagePurchaseAmount(50000)
                    .build();
        }

        int totalPurchaseAmount = 0;
        int purchaseCount = 0;

        for (UserAction action : purchaseActions) {
            if (action.getContextData() != null && action.getContextData().containsKey("amount")) {
                Object amountObj = action.getContextData().get("amount");
                if (amountObj instanceof Integer) {
                    int amount = (Integer) amountObj;
                    totalPurchaseAmount += amount;
                    purchaseCount++;
                }
            }
        }

        int averagePurchaseAmount = purchaseCount > 0 ? totalPurchaseAmount / purchaseCount : 50000;
        double discountSensitivity = calculateDiscountSensitivity(userId);

        String priceRange = "MEDIUM";
        if (averagePurchaseAmount < 30000) priceRange = "LOW";
        else if (averagePurchaseAmount > 100000) priceRange = "HIGH";

        return UserRecommendationProfile.PriceSensitivity.builder()
                .averageDiscountSeekingRate(discountSensitivity)
                .priceRange(priceRange)
                .discountSensitivity(discountSensitivity)
                .averagePurchaseAmount(averagePurchaseAmount)
                .build();
    }

    private UserRecommendationProfile buildUserProfile(User user) {
        Long userId = user.getId();

        Map<String, Double> categoryPreferences = analyzeCategoryPreferences(userId);
        Map<Integer, Double> timePreferences = analyzeTimePreferences(userId);
        UserRecommendationProfile.PriceSensitivity priceSensitivity = analyzePriceSensitivity(userId);

        Map<String, Double> behaviorScores = calculateBehaviorScores(userId);
        double overallEngagement = calculateOverallEngagement(userId);

        String preferredTimeSlot = findPreferredTimeSlot(timePreferences);
        String topCategory = findTopCategory(categoryPreferences);

        return UserRecommendationProfile.builder()
                .userId(userId)
                .categoryPreferences(categoryPreferences)
                .timePreferences(timePreferences)
                .priceSensitivity(priceSensitivity)
                .behaviorScores(behaviorScores)
                .overallEngagement(overallEngagement)
                .preferredTimeSlot(preferredTimeSlot)
                .topCategory(topCategory)
                .build();
    }

    private double calculateDiscountSensitivity(Long userId) {
        return 0.7;
    }

    private Map<String, Double> calculateBehaviorScores(Long userId) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
        List<UserAction> recentActions = userActionRepository
                .findByUserAndTimestampAfterOrderByTimestampDesc(
                        userRepository.findById(userId).orElse(null), cutoffDate);

        Map<String, Double> scores = new HashMap<>();
        scores.put("clickRate", (double) recentActions.stream()
                .mapToInt(a -> a.getActionType() == ActionType.POST_CLICK ? 1 : 0)
                .sum() / Math.max(1, recentActions.size()));

        scores.put("purchaseRate", (double) recentActions.stream()
                .mapToInt(a -> a.getActionType() == ActionType.PURCHASE ? 1 : 0)
                .sum() / Math.max(1, recentActions.size()));

        return scores;
    }

    private double calculateOverallEngagement(Long userId) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        List<UserAction> actions = userActionRepository
                .findByUserAndTimestampAfterOrderByTimestampDesc(
                        userRepository.findById(userId).orElse(null), cutoffDate);

        return Math.min(1.0, actions.size() / 100.0);
    }

    private String findPreferredTimeSlot(Map<Integer, Double> timePreferences) {
        if (timePreferences.isEmpty()) return "EVENING";

        return timePreferences.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> {
                    int hour = entry.getKey();
                    if (hour >= 6 && hour < 12) return "MORNING";
                    else if (hour >= 12 && hour < 18) return "AFTERNOON";
                    else return "EVENING";
                })
                .orElse("EVENING");
    }

    private String findTopCategory(Map<String, Double> categoryPreferences) {
        return categoryPreferences.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("GENERAL");
    }
}