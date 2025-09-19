package com.ssafy.fintech.gifthub.menu.dto;

import java.util.List;

public record PriceHistoryResponseDto(
        int todayAveragePrice,
         int aiRecommendPrice,
         List<PriceHistoryDto> history
) {
    public static PriceHistoryResponseDto of(
            int todayAveragePrice,
            int aiRecommendPrice,
            List<PriceHistoryDto> history
    ) {
        return new PriceHistoryResponseDto(todayAveragePrice, aiRecommendPrice, history);
    }
}