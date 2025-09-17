package com.ssafy.fintech.gifthub.menu.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PriceHistoryResponseDto {

    private int todayAveragePrice;

    private int aiRecommendPrice;

    private List<PriceHistoryDto> history;

    public static PriceHistoryResponseDto of(int todayAveragePrice, int aiRecommendPrice, List<PriceHistoryDto> history) {
        return PriceHistoryResponseDto.builder()
            .todayAveragePrice(todayAveragePrice)
            .aiRecommendPrice(aiRecommendPrice)
            .history(history)
            .build();
    }
}
