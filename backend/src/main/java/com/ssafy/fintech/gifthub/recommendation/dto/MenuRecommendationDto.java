package com.ssafy.fintech.gifthub.recommendation.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class MenuRecommendationDto {
    private Long menuId;
    private String menuName;
    private String menuDescription;
    private Integer originalPrice;
    private String brandName;
    private String imageUrl;
    private Double score;
    private String reason;

    // 거래글 관련 정보
    private Long postId;
    private Integer actualPrice;
    private Integer discountRate;
    private LocalDate expiresAt;
    private String sellerName;
}