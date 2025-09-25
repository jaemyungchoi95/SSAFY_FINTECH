package com.ssafy.fintech.gifthub.recommendation.service;

import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.recommendation.dto.MenuRecommendationDto;
import com.ssafy.fintech.gifthub.recommendation.dto.RecommendationRequestDto;

public interface RecommendationService {
    SliceResponseDto<MenuRecommendationDto> getContextualRecommendations(
            RecommendationRequestDto request,
            String cursor,
            int limit
    );
}