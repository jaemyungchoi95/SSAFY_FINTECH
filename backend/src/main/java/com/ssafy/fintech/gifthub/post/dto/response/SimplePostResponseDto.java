package com.ssafy.fintech.gifthub.post.dto.response;

import com.ssafy.fintech.gifthub.brand.entity.Brand;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.post.entity.Post;

import java.time.LocalDate;

// 거래소 메인페이지 목록 조회용 responseDto
public record SimplePostResponseDto(
        long postId,
        String menuImageUrl,
        String menuName,
        String brandName,
        int menuPrice,
        int postPrice,
        LocalDate expiresAt,
        long sellerUserId
) {
    public static SimplePostResponseDto of(Post post, String menuImageUrl) {
        Menu menu = post.getGifticon().getMenu();
        Brand brand = menu.getBrand();
        return new SimplePostResponseDto(
                post.getId(),
                menuImageUrl,
                menu.getName(),
                brand.getName(),
                menu.getPrice(),
                post.getPrice(),
                post.getGifticon().getExpiresAt(),
                post.getSeller().getId()
        );
    }
}
