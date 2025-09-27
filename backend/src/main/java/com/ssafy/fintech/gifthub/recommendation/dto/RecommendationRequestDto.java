package com.ssafy.fintech.gifthub.recommendation.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class RecommendationRequestDto {
    private Long userId;
    private String location;
    private Integer hour;
    private String weather;
    private Long brandId;
    private String gender;
    @Builder.Default
    private Integer limit = 20;
}