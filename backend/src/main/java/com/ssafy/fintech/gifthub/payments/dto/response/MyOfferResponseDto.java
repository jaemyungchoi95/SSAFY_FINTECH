package com.ssafy.fintech.gifthub.payments.dto.response;

import com.ssafy.fintech.gifthub.forks.entity.Fork;
import com.ssafy.fintech.gifthub.payments.entity.Payment;

import java.time.LocalDateTime;

/**
 * 내 제안 목록 응답 DTO (구매자용)
 */
public record MyOfferResponseDto(
        Long postId,
        Long forkId,
        String postTitle,
        int offerPrice,
        int originalPrice,
        String status,
        LocalDateTime createdAt,
        String brandName,
        String s3ImageUrl
) {
    public static MyOfferResponseDto of(Payment payment, String s3ImageUrl) {
        return new MyOfferResponseDto(
                payment.getPost().getId(),
                payment.getFork() != null ? payment.getFork().getId() : null,
                payment.getPost().getGifticon().getMenu().getTitle(),
                payment.getFinalPrice(),
                payment.getPost().getPrice(),
                payment.getStatus().name(),
                payment.getCreatedAt(),
                payment.getPost().getGifticon().getMenu().getBrand().getName(),
                s3ImageUrl
        );
    }

    public static MyOfferResponseDto fromFork(Fork fork, String s3ImageUrl) {
        return new MyOfferResponseDto(
                fork.getPost().getId(),
                fork.getId(),
                fork.getPost().getGifticon().getMenu().getTitle(),
                fork.getOfferedPrice(),
                fork.getPost().getPrice(),
                fork.getStatus().name(),
                fork.getCreatedAt(),
                fork.getPost().getGifticon().getMenu().getBrand().getName(),
                s3ImageUrl
        );
    }
}