package com.ssafy.fintech.gifthub.payments.dto.response;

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
        LocalDateTime createdAt
) {
    public static MyOfferResponseDto of(Payment payment) {
        return new MyOfferResponseDto(
                payment.getPost().getId(),
                payment.getFork() != null ? payment.getFork().getId() : null,
                payment.getPost().getGifticon().getMenu().getTitle(),
                payment.getFinalPrice(),
                payment.getPost().getPrice(),
                payment.getStatus().name(),
                payment.getCreatedAt()
        );
    }

    public static MyOfferResponseDto fromFork(com.ssafy.fintech.gifthub.forks.entity.Fork fork) {
        return new MyOfferResponseDto(
                fork.getPost().getId(),
                fork.getId(),
                fork.getPost().getGifticon().getMenu().getTitle(),
                fork.getOfferedPrice(),
                fork.getPost().getPrice(),
                fork.getStatus().name(),
                fork.getCreatedAt()
        );
    }
}