package com.ssafy.fintech.gifthub.recommendation.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class RecommendationResponseDto {
    private List<MenuRecommendationDto> recommendations;
    private String recommendationType;
    private String context;
}