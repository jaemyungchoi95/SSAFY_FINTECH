package com.ssafy.fintech.gifthub.post.dto.response;

import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.post.entity.Post;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/*
// 상품 상세 페이지 responseDto
상품이미지, 판매자이름, 브랜드, 제품명, 정가, 가격, 유효기간, 몇명이 보고 있는지
 */
public record PostDetailResponseDto(
        Long postId,
        String sellerName,
        String menuImageUrl,
        String menuName,
        String menuDescription,
        int menuPrice,  // 원가
        int postPrice,  // 판매가
        int peopleCount, // 현재 몇명이 보고 있는지
        boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime modifiedAt,
        LocalDate expiresAt,
        int totalOfferedPrice,
        List<SimpleOfferResponseDto> offers // 가격제안 목록 (PENDING 상태만, 판매자에게만 제공)
) {
    public static PostDetailResponseDto of(Post post, int peopleCount, String menuImageUrl) {
        return of(post, peopleCount, menuImageUrl, null);
    }

    public static PostDetailResponseDto of(Post post, int peopleCount, String menuImageUrl, List<SimpleOfferResponseDto> offers) {
        Menu menu = post.getGifticon().getMenu();
        return new PostDetailResponseDto(
                post.getId(),
                post.getSeller().getName(),
                menuImageUrl,
                menu.getName(),
                menu.getDescription(),
                menu.getPrice(),
                post.getPrice(),
                peopleCount,
                post.isActive(),
                post.getCreatedAt(),
                post.getModifiedAt(),
                post.getGifticon().getExpiresAt(),
                post.getTotalOfferedPrice(),
                offers);
    }
}
