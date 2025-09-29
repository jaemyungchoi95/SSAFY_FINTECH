package com.ssafy.fintech.gifthub.menu.dto;

public record RecommendPriceResponseDto(int recommendPrice) {
    public static RecommendPriceResponseDto of(int recommendPrice) {
        return new RecommendPriceResponseDto(recommendPrice);
    }
}