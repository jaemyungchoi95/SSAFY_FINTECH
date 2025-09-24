package com.ssafy.fintech.gifthub.post.dto.response;

import com.ssafy.fintech.gifthub.forks.entity.Fork;

import java.time.LocalDateTime;

// 판매자가 자신의 게시글에 대한 PENDING 상태 제안들을 확인할 때 사용
public record SimpleOfferResponseDto(
        Long offerId,
        Long buyerUserId,
        String buyerUserName,
        int offeredPrice,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {
    public static SimpleOfferResponseDto from(Fork fork) {
        return new SimpleOfferResponseDto(
                fork.getId(),
                fork.getBuyer().getId(),
                fork.getBuyer().getName(),
                fork.getOfferedPrice(),
                fork.getCreatedAt(),
                fork.getOfferExpiresAt()
        );
    }
}