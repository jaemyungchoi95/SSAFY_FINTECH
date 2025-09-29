package com.ssafy.fintech.gifthub.personalization.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRecommendationProfile {

    private Long userId;

    private Map<String, Double> categoryPreferences;

    private Map<Integer, Double> timePreferences;

    private PriceSensitivity priceSensitivity;

    private Map<String, Double> weatherPreferences;

    private Map<String, Double> behaviorScores;

    private Double overallEngagement;

    private String preferredTimeSlot;

    private String topCategory;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceSensitivity {
        private Double averageDiscountSeekingRate;
        private String priceRange;
        private Double discountSensitivity;
        private Integer averagePurchaseAmount;
    }
}