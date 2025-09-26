package com.ssafy.fintech.gifthub.recommendation.controller;

import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.recommendation.dto.MenuRecommendationDto;
import com.ssafy.fintech.gifthub.recommendation.dto.RecommendationRequestDto;
import com.ssafy.fintech.gifthub.recommendation.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Recommendation", description = "추천 시스템 API")
public class RecommendationController {

    private final RecommendationService recommendationService;

    @Operation(
        summary = "추천 상품 목록 조회",
        description = "컨텍스트(시간, 날씨, 성별, 위치) 기반 추천 상품 목록을 조회합니다. 로그인된 사용자는 개인화된 추천을 받을 수 있습니다."
    )
    @GetMapping
    public ResponseEntity<ApiResponse<SliceResponseDto<MenuRecommendationDto>>> getRecommendations(
            @Parameter(hidden = true) @UserId(required = false) Long userId,
            @Parameter(description = "위치 정보 (선택사항)") @RequestParam(required = false) String location,
            @Parameter(description = "날씨 정보 (선택사항)") @RequestParam(required = false) String weather,
            @Parameter(description = "브랜드 ID (선택사항)") @RequestParam(name = "brandId", required = false) Long brandId,
            @Parameter(description = "성별 (선택사항)") @RequestParam(required = false) String gender,
            @Parameter(description = "페이징을 위한 커서 토큰") @RequestParam(name = "cursor", required = false) String cursor,
            @Parameter(description = "조회할 추천 개수 (기본값: 10)") @RequestParam(name = "limit", defaultValue = "10") int limit
    ) {
        log.info("Recommendation request - userId: {}, location: {}, weather: {}, brandId: {}, gender: {}, cursor: {}, limit: {}",
                userId, location, weather, brandId, gender, cursor, limit);

        // 현재 시간을 자동으로 설정
        int currentHour = java.time.LocalDateTime.now().getHour();

        RecommendationRequestDto request = RecommendationRequestDto.builder()
                .userId(userId)
                .location(location)
                .hour(currentHour)
                .weather(weather)
                .brandId(brandId)
                .gender(gender)
                .limit(limit)
                .build();

        SliceResponseDto<MenuRecommendationDto> slice = recommendationService.getContextualRecommendations(request, cursor, limit);
        return ResponseEntity.ok(ApiResponse.ok(slice));
    }
}