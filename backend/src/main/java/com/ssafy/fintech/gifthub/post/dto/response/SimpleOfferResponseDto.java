package com.ssafy.fintech.gifthub.post.dto.response;

import java.time.LocalDateTime;

/**
 * 간단한 제안 정보 응답 DTO
 * 판매자가 자신의 게시글에 대한 PENDING 상태 제안들을 확인할 때 사용
 */
public record SimpleOfferResponseDto(
        Long offerId,
        Long buyerUserId,
        String buyerUserName,
        int offeredPrice,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {
}